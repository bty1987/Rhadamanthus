-- =====================================================================
-- 用途: information.activityitem 增加"价格""运费"两列(厘口径, ×1000; 维护展示用, 不参与申领计算)
-- 前置: 无依赖; 先于 information jar 执行(新 jar 映射该两列, 列不存在会报错; 老 jar 读到新列无感知)
-- 幂等: 只加列不删改; 重复执行报 Duplicate column, 以验证语句为准
-- 回滚: ALTER TABLE information.activityitem DROP COLUMN price, DROP COLUMN freight; (须同时回退 jar)
-- 验证: SELECT COLUMN_NAME, COLUMN_DEFAULT FROM information_schema.COLUMNS
--       WHERE TABLE_SCHEMA='information' AND TABLE_NAME='activityitem' AND COLUMN_NAME IN ('price','freight');
--       -- 期望 2 行, 默认值 0
-- =====================================================================

ALTER TABLE information.activityitem
    ADD COLUMN price INT(11) NOT NULL DEFAULT 0 COMMENT '价格(厘, 维护展示用)',
    ADD COLUMN freight INT(11) NOT NULL DEFAULT 0 COMMENT '运费(厘, 维护展示用)';
