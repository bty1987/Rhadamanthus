-- =====================================================================
-- 78号: 登录短信二验——smscode 表 + operation 登记 + 智讯云短信 sysconfig 占位
-- =====================================================================
-- 用途:
--   Office 办公小程序密码登录后短信二验(替代平台 queryVode 密文回执旧链——平台 queryVode 已不再下发短信):
--   ① communion.smscode 表: 码只存 SHA-256(不可逆), 手机号 AES 加密存储, 单次使用 5min TTL;
--   ② operation 登记 sendSmsCode/verifySmsCode(through=2 仅验登录, 须 T1- 会话);
--   ③ sysconfig 6 键(company=0): 智讯云短信接口地址/密钥/签名/模板——账号/密钥只在生产库 systemconfig 直接填写, 不入仓库(本脚本为空占位)。
--
-- ⚠️ 短信通道 = 智讯云 V2.5(2026-12-06 调整, 取代原阿里云 Dysmsapi 方案——省签名/模板审批周期):
--   文档: https://wodoc.lk2005.com/web/#/15/72 (Send) / #/15/219 (附录-鉴权规则); 正式版接口地址=api.028lk.com;
--   鉴权 = MD5 密文(应用侧实现, SecretKey 明文仅存 sysconfig 不出网);
--   模板模式: templateId=96438(已报备验证码模板), SignName=【方林家居】; 出口 IP 无需加白(厂商确认)。
--
-- 前置条件:
--   - 后端 jar: information-8.3.032(SmsCode 七件套随 message 模块整体并入 com.fanglin.information, 2026-12-06, message 包已终结) —— 先 DDL 后 jar;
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

-- ---------- 段3: 智讯云短信 sysconfig(company=0; sms.secretName/sms.secretKey 留空占位, 上线后在生产库直接填值, 严禁写入本文件) ----------
INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.apiUrl', 'https://api.028lk.com/Sms/Api/Send', 34, '智讯云接口地址', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.apiUrl');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.secretName', '', 34, '智讯云API密钥账号(SecretName)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.secretName');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.secretKey', '', 34, '智讯云API密钥明文(SecretKey, 应用侧MD5密文鉴权)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.secretKey');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.signName', '【方林家居】', 34, '短信签名(含【】, 空=自动绑定首签名)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.signName');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.templateId', '50589', 34, '验证码模板ID(50589=您的验证码是{s6},请勿转发。行业短信, 2026-05-22 审核通过)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.templateId');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'sms', 'sms.content', '', 34, '验证码内容模板(含{code}占位; templateId非空时不使用)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'sms.content');

-- ---------- 段4: 登录短信二验策略键(走本表而非sysconfig.properties, 改库即生效无需重启) ----------
-- 值语义: off=不验(缺省) / mobile=移动UA / all=全部 / office=微信小程序端(UA含MicroMessenger)固定二验
-- 当前值=office: 仅Office小程序办公登录走手机验证(2026-12-06 用户拍板), PC端登录页未适配二验分流故暂不能配all
INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'login', 'loginSmsVerify', 'office', 34, '登录短信二验策略: off/mobile/all/office(小程序端固定二验)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'loginSmsVerify');

-- ---------- 验证 ----------
SHOW COLUMNS FROM communion.smscode;
SELECT oid, operation, through, status FROM communion.operation WHERE oid IN (2318, 2319);
SELECT `key`, `value`, company FROM communion.systemconfig WHERE `key` LIKE 'sms.%';
