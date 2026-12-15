-- =====================================================================
-- 用途: 定额明细"项目确认"机制——normooditem/normtimeitem 增加 confirmer/confirmTime 列
--       (normriceitem 已有 confirmer/confirmTime 不动), 支持来源项目级确认(确认后才计入工费/辅料)。
-- 背景: 现状工费/辅料汇总 SQL 按来源项目 type=0/1/2 的 status=INIT 计入(默认全生效), 需求翻转为
--       确认(CONFIRMED)后才生效; 工费 type=3 附加项既有确认流不变。
-- 前置: 无依赖; 先于 quotation jar 执行(新 jar 映射该两列, 列不存在会报错; 老 jar 读到新列无感知)
-- 分表: normooditem 按 normtion.index 分表(index=0 原表 + normooditem1), 两张都要加;
--       normtimeitem 单表; normriceitem 不涉及。
-- 🔴存量口径(用户拍板 2026-12-15): 存量不做迁移——已拆单存量单据的 INIT 明细在 jar 发版后不再计入
--   工费/辅料, 需在页面逐一确认; 上线前请评估在施单影响面
--       (预查: SELECT status, COUNT(*) FROM quotation.normooditem GROUP BY status;)
-- 幂等: 只加列不删改; 重复执行报 Duplicate column, 以验证语句为准
-- 回滚: ALTER TABLE quotation.normooditem DROP COLUMN confirmer, DROP COLUMN confirmTime;
--       ALTER TABLE quotation.normooditem1 DROP COLUMN confirmer, DROP COLUMN confirmTime;
--       ALTER TABLE quotation.normtimeitem DROP COLUMN confirmer, DROP COLUMN confirmTime; (须同时回退 jar)
-- 验证: SELECT TABLE_NAME, COLUMN_NAME FROM information_schema.COLUMNS
--        WHERE TABLE_SCHEMA='quotation' AND COLUMN_NAME IN ('confirmer','confirmTime')
--          AND TABLE_NAME IN ('normooditem','normooditem1','normtimeitem');  -- 应6行
-- =====================================================================

ALTER TABLE quotation.normooditem
    ADD COLUMN confirmer varchar(20) NULL DEFAULT NULL COMMENT '确认人(userId, 项目确认)',
    ADD COLUMN confirmTime datetime NULL DEFAULT NULL COMMENT '确认时间(项目确认)';

ALTER TABLE quotation.normooditem1
    ADD COLUMN confirmer varchar(20) NULL DEFAULT NULL COMMENT '确认人(userId, 项目确认)',
    ADD COLUMN confirmTime datetime NULL DEFAULT NULL COMMENT '确认时间(项目确认)';

ALTER TABLE quotation.normtimeitem
    ADD COLUMN confirmer varchar(20) NULL DEFAULT NULL COMMENT '确认人(userId, 项目确认)',
    ADD COLUMN confirmTime datetime NULL DEFAULT NULL COMMENT '确认时间(项目确认)';
