-- ============================================================
-- 68: authentication 安全升级 DDL(会话令牌/吊销清单/验证码消费/写操作标记)
-- ============================================================
-- 用途:
--   authentication 升级方案(security-audits/AUTH_SECURITY_UPGRADE_PLAN.md, commit 09978991a+5a2409fd0)
--   对应后端改造: P1b 验证码一次性消费 + P1c 改密全踢 + P2a write 守卫 + P2b T1- 会话双轨
--
-- 🔴 执行前置条件:
--   1. 必须先于新 jar 部署执行(OperationPO 已映射 write 列, 列不存在时所有 operation 查询直接 SQL 报错)
--   2. 在主库执行(生产 nginx 读写分离但同物理库, 无需区分)
--   3. 需 communion 库 CREATE/ALTER 权限
--
-- 回滚方式:
--   ALTER TABLE communion.operation DROP COLUMN `write`;  (需先回退新 jar, PO 映射了该列, 回退 jar 后才能删列)
--   DROP TABLE IF EXISTS communion.authtoken / authrevoke / usedsecuritycode;  (新表无存量业务数据, 可直接删)
--
-- 验证语句: 见文件尾
-- 幂等性: CREATE TABLE IF NOT EXISTS / ADD COLUMN 需先判存在(MySQL 5.6 无 IF NOT EXISTS for ADD COLUMN, 用 information_schema 守卫)
-- ============================================================

-- 1. T1- 会话令牌表(P2b, communion.authtoken)
CREATE TABLE IF NOT EXISTS communion.authtoken (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  tokenHash CHAR(64) NOT NULL COMMENT 'SHA-256(token) 十六进制, 服务端不存令牌原文',
  uid VARCHAR(20) NOT NULL COMMENT '用户工号',
  companyId INT NOT NULL DEFAULT 0 COMMENT '登录时公司',
  clientType TINYINT NOT NULL DEFAULT 0 COMMENT '0=PC 1=H5/钉钉 2=小程序 4=服务代理',
  loginIp VARCHAR(45) DEFAULT '' COMMENT '登录IP',
  uaFp VARCHAR(64) DEFAULT '' COMMENT 'UA指纹(截断64)',
  createTime BIGINT NOT NULL COMMENT '签发时间(毫秒)',
  lastActive BIGINT NOT NULL COMMENT '最近活跃(毫秒, ≥60s节流续期)',
  expireTime BIGINT NOT NULL COMMENT '硬顶过期(毫秒, PC=签发+12h 移动=签发+30d)',
  revokeFlag TINYINT NOT NULL DEFAULT 0 COMMENT '吊销标记 0=有效 1=吊销',
  revokeReason VARCHAR(64) DEFAULT NULL COMMENT '吊销原因',
  PRIMARY KEY (id),
  UNIQUE KEY uk_token (tokenHash),
  KEY idx_uid (uid, revokeFlag, expireTime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='T1- 会话令牌(authentication 升级方案 §3.1)';

-- 2. 老格式会话吊销清单(P1c, communion.authrevoke)
CREATE TABLE IF NOT EXISTS communion.authrevoke (
  uid VARCHAR(20) NOT NULL COMMENT '用户工号',
  revokeTime BIGINT NOT NULL COMMENT '吊销时间点(毫秒), 拦截器比对 老串签发时间<该值 即拒',
  reason VARCHAR(64) DEFAULT NULL COMMENT '吊销原因(password_change/password_reset/password_admin_reset)',
  createTime BIGINT NOT NULL COMMENT '记录创建时间(毫秒)',
  PRIMARY KEY (uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='老格式会话吊销清单(改密全踢, P1c)';

-- 3. 验证码一次性消费表(P1b, communion.usedsecuritycode)
CREATE TABLE IF NOT EXISTS communion.usedsecuritycode (
  id INT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  codeHash CHAR(64) NOT NULL COMMENT 'SHA-256(securityCode密文), 同密文二次提交即拒',
  createTime BIGINT NOT NULL COMMENT '消费时间(毫秒)',
  PRIMARY KEY (id),
  KEY idx_codehash (codeHash),
  KEY idx_createtime (createTime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='验证码一次性消费(P1b, 2h窗口顺带清理)';

-- 4. operation 写操作标记列(P2a, write 守卫数据面)
--    MySQL 5.6 无 ADD COLUMN IF NOT EXISTS, 用 information_schema 判存(重复执行安全)
SET @has_write_col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='communion' AND TABLE_NAME='operation' AND COLUMN_NAME='write');
SET @ddl := IF(@has_write_col = 0,
  'ALTER TABLE communion.operation ADD COLUMN `write` TINYINT NOT NULL DEFAULT 1 COMMENT ''写操作标记: 1=写(默认,宁严勿松) 0=只读; authWriteGuard 开启后免检写接口强制要求凭证''',
  'SELECT ''column write already exists''');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4.1 🔴 只读接口显式标 0(初始化建议值, 按 query/get/page/count/amount 前缀; 人工核对后执行)
--     🔴 注意: 本条为注释状态, 拦截器守卫由 sysconfig authWriteGuard 控制(默认关),
--        开启守卫前必须先执行本条把只读接口标 0, 否则全站免检查询被 110005 拒绝
-- UPDATE communion.operation SET `write` = 0
--  WHERE operation LIKE 'query%' OR operation LIKE 'get%' OR operation LIKE 'page%'
--     OR operation LIKE 'count%' OR operation LIKE 'amount%' OR operation LIKE 'fetch%'
--     OR operation IN ('queryVode','verifyCode','requestLoginChallenge','current','ping');

-- 5. 验证
SELECT 'authtoken' AS tbl, COUNT(*) AS cnt FROM communion.authtoken
UNION ALL SELECT 'authrevoke', COUNT(*) FROM communion.authrevoke
UNION ALL SELECT 'usedsecuritycode', COUNT(*) FROM communion.usedsecuritycode;
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_DEFAULT FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA='communion' AND TABLE_NAME='operation' AND COLUMN_NAME='write';
