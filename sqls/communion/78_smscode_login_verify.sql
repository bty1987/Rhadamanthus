-- =====================================================================
-- 78号: 登录短信二验——smscode 表 + operation 登记 + 阿里云短信 sysconfig 占位
-- =====================================================================
-- 用途:
--   Office 办公小程序密码登录后短信二验(替代平台 queryVode 密文回执旧链——平台 queryVode 已不再下发短信):
--   ① communion.smscode 表: 码只存 SHA-256(不可逆), 手机号 AES 加密存储, 单次使用 5min TTL;
--   ② operation 登记 sendSmsCode/verifySmsCode(through=2 仅验登录, 须 T1- 会话);
--   ③ sysconfig 占位 4 键(company=0): 阿里云短信凭据/签名/模板——值待签名模板审批后在生产 sysconfig 填写。
--
-- ⚠️ 阿里云短信开通前置(账号 1545849196553175, 实测 2026-12-05 签名/模板均为空):
--   ① 控制台开通短信服务(国内短信);
--   ② 申请签名(如"方林装饰", 需企业资质, 审核 1~2 工作日);
--   ③ 申请验证码模板(含 ${code} 变量, 如"您正在登录方林办公,验证码${code},5分钟内有效");
--   ④ RAM 用户建独立子账号 AK(仅授 AliyunDysmsFullAccess), 或沿用现有 RAM 用户授权;
--   ⑤ 审批通过后生产 sysconfig 填: sms.accessKeyId / sms.accessKeySecret / sms.signName / sms.templateCode。
--
-- 前置条件:
--   - 后端 jar: common-8.3.032(SmsCodeAction/Service/DAO) —— 先 DDL 后 jar;
--   - 小程序 phone 页已切换新接口(同批发版)。
--
-- 幂等性: 建表 1050/列 1060 重复执行跳过; operation/sysconfig NOT EXISTS 守卫可重跑(FROM DUAL, 沿71号教训)。
--
-- 回滚方式:
--   DROP TABLE communion.smscode;
--   DELETE FROM communion.operation WHERE oid IN (2318, 2319);
--   DELETE FROM communion.systemconfig WHERE `key` LIKE 'sms.%';
--
-- 验证语句:
--   SHOW COLUMNS FROM communion.smscode;
--   SELECT oid, operation, through, status FROM communion.operation WHERE oid IN (2318, 2319);
--   SELECT `key`, `value`, company FROM communion.systemconfig WHERE `key` LIKE 'sms.%';
-- =====================================================================

-- ---------- 段1: smscode 表 ----------
CREATE TABLE communion.smscode (
    scid BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    phone VARCHAR(128) NOT NULL COMMENT '手机号(AES加密)',
    codeHash VARCHAR(64) NOT NULL COMMENT 'SHA-256(验证码)',
    expireTime TIMESTAMP NOT NULL COMMENT '过期时间(5min)',
    usedFlag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '0=未用, 1=已用, 2=错误次数超限作废',
    failCount INT(11) NOT NULL DEFAULT 0 COMMENT '校验失败次数(5次作废)',
    createTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    PRIMARY KEY (scid),
    KEY idx_phone (phone),
    KEY idx_createTime (createTime)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT = '登录短信验证码';

-- ---------- 段2: operation 登记(through=2 仅验登录) ----------
INSERT INTO communion.operation (oid, moduleId, name, operation, through, type, status, system)
SELECT 2318, NULL, '登录短信验证码发送', 'sendSmsCode', 2, 0, 0, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'sendSmsCode');

INSERT INTO communion.operation (oid, moduleId, name, operation, through, type, status, system)
SELECT 2319, NULL, '登录短信验证码校验', 'verifySmsCode', 2, 0, 0, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'verifySmsCode');

-- ---------- 段3: 阿里云短信 sysconfig 占位(company=0, 值待审批后填) ----------
INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.accessKeyId', '', 34, '阿里云短信AccessKey(独立RAM子账号, 仅授Dysms)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.accessKeyId');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.accessKeySecret', '', 34, '阿里云短信AccessSecret', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.accessKeySecret');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.signName', '', 34, '短信签名(如: 方林装饰, 待审批)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.signName');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.templateCode', '', 34, '验证码模板Code(含${code}变量, 待审批)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.templateCode');

-- ---------- 验证 ----------
SHOW COLUMNS FROM communion.smscode;
SELECT oid, operation, through, status FROM communion.operation WHERE oid IN (2318, 2319);
SELECT `key`, `value`, company FROM communion.systemconfig WHERE `key` LIKE 'sms.%';
