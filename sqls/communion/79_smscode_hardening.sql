-- =====================================================================
-- 79号: 登录短信二验加固(78号已执行环境补齐; 78号未执行的环境其建表已含本列, 本脚本可照跑, 守卫跳过)
-- =====================================================================
-- 用途:
--   ① smscode 加 failCount(单码错 5 次作废, 防 6 位码暴力枚举) + createTime 索引(24h 日上限统计/清理);
--   ② 阿里云短信 4 键 group 由 'payment' 改 'sms'(与支付配置分开; 查询接口对 secret 类 key 已统一回掩码)。
--
-- 应用配置(sysconfig.properties, 非本表):
--   loginSmsVerify = off | mobile | all   登录短信二验策略, 缺省 off(不验);
--       mobile 按 UA 判定可被伪造绕过, 仅灰度用; 小程序/PC 前端均适配"短信待验令牌"后切 all
--   sms.dailyLimit = 10                    同手机号近 24h 发送上限(缺省 10)
--
-- 前置: 78号已执行(或同批先执行 78号)。jar=common+core+factory+system 同批。
--
-- 幂等性: information_schema 守卫, 可重跑。
--
-- 回滚:
--   ALTER TABLE communion.smscode DROP COLUMN failCount, DROP INDEX idx_createTime;
--   UPDATE communion.systemconfig SET `group` = 'payment' WHERE `key` LIKE 'sms.%';
-- =====================================================================

-- ---------- 段1: failCount 列 ----------
SET @ddl = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE communion.smscode ADD COLUMN failCount INT(11) NOT NULL DEFAULT 0 COMMENT ''校验失败次数(5次作废)'' AFTER usedFlag',
    'SELECT ''failCount exists'' AS skip')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'communion' AND TABLE_NAME = 'smscode' AND COLUMN_NAME = 'failCount');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 段2: createTime 索引 ----------
SET @ddl = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE communion.smscode ADD INDEX idx_createTime (createTime)',
    'SELECT ''idx_createTime exists'' AS skip')
  FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA = 'communion' AND TABLE_NAME = 'smscode' AND INDEX_NAME = 'idx_createTime');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 段3: 短信配置分组 ----------
UPDATE communion.systemconfig SET `group` = 'sms' WHERE `key` LIKE 'sms.%' AND `group` <> 'sms';

-- ---------- 验证 ----------
SHOW COLUMNS FROM communion.smscode LIKE 'failCount';
SELECT `group`, `key`, company FROM communion.systemconfig WHERE `key` LIKE 'sms.%';
