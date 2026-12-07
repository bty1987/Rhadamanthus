-- ============================================================================
-- 85_bare_credential_switch_keys.sql
-- ============================================================================
-- 用途: 裸串收口双开关入 communion.systemconfig 表(改库即生效免重启)
--       背景: AccessInterceptor 裸串通道两开关原设计走 sysconfig.properties 文件(SystemConfig.getBoolean,
--       改文件+重启), 现代码改为表驱动(loginSmsVerify 同款), 表键缺省回退读文件键
--
-- 开关语义:
--   authBareCredentialReject = true: 裸串(AES(userId))全拒 — 会炸 seiya/NERP 集成, 集成方迁
--                                    issueServiceToken(HMAC)之前不要开
--   authBareType2Only        = true: 裸串仅限集成接口(operation.type=2)使用, type≠2 的 through=2
--                                    业务接口一律拒 — 84号SQL降档后的推荐加固, 不影响 type=2 集成
--   两开关并列生效, 任一命中即拒; value 仅支持 true/false(其他值按 false 处理)
--
-- 启用方式: UPDATE communion.systemconfig SET value='true' WHERE `key`='authBareType2Only';
--           (下一个请求即生效, 无需重启)
-- 前置条件: 无(开关缺省 false=现网行为不变, 仅 auditBareCredential 观察日志)
-- 幂等性:   NOT EXISTS 防重, 重复执行零影响
-- 回滚方式: UPDATE communion.systemconfig SET value='false' WHERE `key` IN (两键);
-- 验证语句: SELECT `key`, value, `comment` FROM communion.systemconfig
--           WHERE `key` IN ('authBareCredentialReject', 'authBareType2Only');
-- ============================================================================

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'auth', 'authBareCredentialReject', 'false', 34, '裸串凭证全拒开关: true=AES(userId)裸串一律拒(集成方须先迁issueServiceToken)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'authBareCredentialReject');

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'auth', 'authBareType2Only', 'false', 34, '裸串仅限集成接口开关: true=裸串仅operation.type=2可用, type≠2的through=2业务接口拒', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'authBareType2Only');
