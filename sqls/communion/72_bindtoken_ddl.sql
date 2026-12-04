-- ============================================================
-- 72: 小程序扫码绑定 DDL(bindtoken 表 + 接口登记)
-- ============================================================
-- 用途:
--   扫码绑定方案(2026-12-04): PC 企微扫码登录成功页生成一次性绑定小程序码,
--   员工微信扫码直达小程序 → bindByWeChatCodeToken 校验令牌 → 写 puser 绑定 + 签发 T1- 免登
--
-- 🔴 执行前置条件:
--   1. 执行库 = communion war 实际连接的 RDS 实例(C 节点 /communion/ war → 172.16.2.202,
--      即 rm-2ze6qgdw1vit531v3 的 communion schema; 与 68/69/70 同库)
--   2. 与认证批 jar 同批(先 DDL 后 jar)
--
-- 回滚方式:
--   DELETE FROM communion.operation WHERE operation IN ('createBindToken','bindByWeChatCodeToken');
--   DROP TABLE IF EXISTS communion.bindtoken;  (回退 jar 后)
--
-- 幂等性: FROM DUAL + NOT EXISTS 守卫(MySQL 5.6 兼容), 可重放
-- 验证语句: 见文件尾
-- ============================================================

CREATE TABLE IF NOT EXISTS communion.bindtoken (
  btId BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  token CHAR(64) NOT NULL COMMENT 'SHA-256(bindToken), 服务端不存原文',
  userId VARCHAR(20) NOT NULL COMMENT '授权工号(PC 登录态解析, 客户端不可指定)',
  loginIp VARCHAR(45) DEFAULT '' COMMENT '签发IP',
  createTime BIGINT NOT NULL COMMENT '签发时间(毫秒)',
  expireTime BIGINT NOT NULL COMMENT '过期时间(毫秒, 签发+5分钟)',
  usedFlag TINYINT NOT NULL DEFAULT 0 COMMENT '使用标记 0=未用 1=已用',
  usedTime BIGINT DEFAULT NULL COMMENT '使用时间(毫秒)',
  PRIMARY KEY (btId),
  UNIQUE KEY uk_token (token),
  KEY idx_uid (userId, usedFlag, expireTime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='小程序一次性绑定令牌(扫码绑定方案)';

-- 接口登记(69 号同款写法: FROM DUAL + NOT EXISTS; communion.module 无 name='system' 行, 原 JOIN 写法插入 0 行)
--   createBindToken      : through=2(COMMON, 必须登录态+吊销校验), write=1(签发令牌落库)
--   bindByWeChatCodeToken: through=1(PASS, 匿名免登族), write=0(与 loginByWeChatCode 同口径, 凭一次性绑定码授权)
INSERT INTO communion.operation (operation, name, through, type, status, system, `write`)
SELECT 'createBindToken', 'createBindToken', 2, 0, 0, 1, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'createBindToken');

INSERT INTO communion.operation (operation, name, through, type, status, system, `write`)
SELECT 'bindByWeChatCodeToken', 'bindByWeChatCodeToken', 1, 0, 0, 1, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'bindByWeChatCodeToken');

-- 若此前已按旧版执行过(登记名 bindByToken / through=1), 校正:
DELETE FROM communion.operation WHERE operation = 'bindByToken';
UPDATE communion.operation SET through = 2, `write` = 1 WHERE operation = 'createBindToken';

-- 验证
SELECT operation, through, `write` FROM communion.operation WHERE operation IN ('createBindToken','bindByWeChatCodeToken');
SELECT COUNT(*) AS bindtoken_table FROM information_schema.tables WHERE table_schema='communion' AND table_name='bindtoken';
