-- ============================================================
-- 76: 集成方服务令牌(serviceapp 表 + authtoken.appId + issueServiceToken 登记)
-- ============================================================
-- 用途:
--   集成方不再长期持有固定 authentication(AES(userId) 裸串/老加密串: 永不过期、无法单独吊销、可调全部 through=2 接口),
--   改为 appId + appSecret 调 issueServiceToken.do 换短时 T1- 令牌(默认 2h, 硬顶不续期), 令牌放回原 authentication 参数使用;
--   令牌绑定集成方专用账号, 只能调 serviceapp.operations 内的接口(110043), 来源 IP 受 ipWhitelist 约束(110042);
--   serviceapp.status=1 停用 → 已签发令牌 ≤60s 内全部失效。
--
-- 🔴 执行前置条件:
--   1. 执行库 = communion schema(与 68/72/73 同库); 先 DDL 后 jar(factory/core/log 同批)
--   2. 集成方 secret 生成与登记(secret 只出现在本次交付渠道, 库里只存 SHA-256):
--        本机生成: openssl rand -hex 32            → 交付集成方(走约定安全渠道, 不进群聊/工单)
--        登记:     INSERT ... secretHash = SHA2('<secret>', 256)  (见第 4 段模板; 执行后清理 SQL 历史)
--   3. 上线后观察 WARN 日志 "bare credential used uid=... action=..." 盘点仍用裸串的集成方,
--      全部切换后在 sysconfig 设 authBareCredentialReject=true 关闭裸串通道
--
-- 回滚方式:
--   DELETE FROM communion.operation WHERE operation = 'issueServiceToken';
--   ALTER TABLE communion.authtoken DROP COLUMN appId;     (回退 jar 后)
--   DROP TABLE IF EXISTS communion.serviceapp;             (回退 jar 后)
--
-- 幂等性: CREATE TABLE IF NOT EXISTS / NOT EXISTS 守卫可重放; ALTER 重复执行报 1060(列已存在)可跳过
-- ============================================================

-- ---------- 1. 集成方配置表 ----------
CREATE TABLE IF NOT EXISTS communion.serviceapp (
  appId VARCHAR(32) NOT NULL COMMENT '集成方标识',
  name VARCHAR(64) NOT NULL COMMENT '集成方名称',
  secretHash CHAR(64) NOT NULL COMMENT 'SHA-256(appSecret) 小写hex, 不存原文',
  uid VARCHAR(20) NOT NULL COMMENT '绑定的集成方专用账号(user.userId)',
  operations VARCHAR(2000) NOT NULL COMMENT '允许调用的 action 名, 逗号分隔, 不支持通配',
  ipWhitelist VARCHAR(500) NOT NULL DEFAULT '' COMMENT '允许来源IP, 逗号分隔; 空=不限(不推荐)',
  tokenTtl INT NOT NULL DEFAULT 7200 COMMENT '令牌有效期(秒), 代码护栏 300~43200',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0=启用 1=停用(已签发令牌≤60s失效)',
  createTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updateTime TIMESTAMP NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (appId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='集成方服务令牌配置(appId+appSecret 换短时 T1- 令牌)';

-- ---------- 2. authtoken 标记签发集成方 ----------
ALTER TABLE communion.authtoken ADD COLUMN appId VARCHAR(32) NULL DEFAULT NULL COMMENT '集成方服务令牌的 serviceapp.appId(普通会话为空)';

-- ---------- 3. 登记换令牌接口(through=1 免检, write=0: 凭证签发口与 doLogin 同族, 不受 authWriteGuard 约束) ----------
INSERT INTO communion.operation (operation, name, through, type, status, system, `write`)
SELECT 'issueServiceToken', '集成方服务令牌签发', 1, 0, 0, 1, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'issueServiceToken');

-- ---------- 4. 集成方登记模板(按实际填写后执行, 不随本文件直接执行) ----------
-- INSERT INTO communion.serviceapp (appId, name, secretHash, uid, operations, ipWhitelist, tokenTtl, status)
-- VALUES ('member', '会员系统', SHA2('<openssl rand -hex 32 生成的 secret>', 256), '<集成方专用账号 userId>',
--         'queryMemberByPhone,queryMemberForInfo', '<集成方出口IP, 逗号分隔>', 7200, 0);
--
-- 停用(已签发令牌 ≤60s 失效): UPDATE communion.serviceapp SET status = 1, updateTime = NOW() WHERE appId = 'member';
-- 轮换 secret: UPDATE communion.serviceapp SET secretHash = SHA2('<新secret>', 256), updateTime = NOW() WHERE appId = 'member';
--             (老令牌到期自然失效; 需立即作废则同时: UPDATE communion.authtoken SET revokeFlag = 1, revokeReason = 'service_rotate' WHERE appId = 'member' AND revokeFlag = 0;)

-- ---------- 验证 ----------
SHOW COLUMNS FROM communion.authtoken LIKE 'appId';
SELECT appId, name, uid, operations, ipWhitelist, tokenTtl, status FROM communion.serviceapp;
SELECT oid, operation, through, `write`, status FROM communion.operation WHERE operation = 'issueServiceToken';
