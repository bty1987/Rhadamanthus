-- =====================================================================
-- 用途: information.activityitem 增加"每单上限"列(限量物品 type=31 用)
--       口径: 同一装修单对同一奖品(asid)累计持有件数(非失效行 num 合计) ≤ orderLimit;
--       一次申领可多件, 审批通过按件数扣 awardstock 数量。其余类型不读该列(30 限量券仍每单一张)。
-- 前置: 无依赖; 与 information + approval 两 jar 同批上线(老 jar 读到新列无感知, 新 jar 需列存在)
-- 幂等: 只加列不删改; 重复执行报 Duplicate column, 以验证语句为准
-- 回滚: ALTER TABLE information.activityitem DROP COLUMN orderLimit;
--       (回滚须同时回退 jar; 存量行 DEFAULT 1 = 与改造前"每单一件"口径一致)
-- 验证: SELECT COLUMN_NAME, COLUMN_DEFAULT FROM information_schema.COLUMNS
--       WHERE TABLE_SCHEMA='information' AND TABLE_NAME='activityitem' AND COLUMN_NAME='orderLimit';
--       -- 期望 1 行, 默认值 1
-- =====================================================================

ALTER TABLE information.activityitem ADD COLUMN orderLimit INT(11) NOT NULL DEFAULT 1 COMMENT '每单上限(件, 限量物品type=31: 同单同奖品累计持有件数上限)';
