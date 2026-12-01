-- ============================================================================ 
-- 文件: 40_limit_thing_type31_dict.sql
-- 库表: communion.constant
-- 用途: 限量物品 type=31 类型字典(5行, 对齐30限量券既有字典结构, NOT EXISTS 幂等):
--       activityItem(type+typeCommon) / decorationActivityItem(type+typeCommon) / awardStock;
--       value=限量物品(30=限量券, 31=限量物品, 31发放/操作链与type=1物品相同, 限量=活动窗+awardstock数量)
-- 执行前置条件: 无(字典先行安全, 引擎分支随 decoration/approval jar 同批部署)
-- 回滚方式: DELETE FROM communion.constant WHERE field = 'TYPE_LIMIT_THING_INT';
-- 幂等性: NOT EXISTS 按 clazz+type+field 守卫, 可重复执行
-- ============================================================================

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'information', 'activityItem', 'type', 'TYPE_LIMIT_THING_INT', '31', '限量物品', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE clazz='activityItem' AND type='type' AND field='TYPE_LIMIT_THING_INT');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'information', 'activityItem', 'typeCommon', 'TYPE_LIMIT_THING_INT', '31', '限量物品', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE clazz='activityItem' AND type='typeCommon' AND field='TYPE_LIMIT_THING_INT');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'decoration', 'decorationActivityItem', 'type', 'TYPE_LIMIT_THING_INT', '31', '限量物品', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE clazz='decorationActivityItem' AND type='type' AND field='TYPE_LIMIT_THING_INT');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'decoration', 'decorationActivityItem', 'typeCommon', 'TYPE_LIMIT_THING_INT', '31', '限量物品', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE clazz='decorationActivityItem' AND type='typeCommon' AND field='TYPE_LIMIT_THING_INT');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '奖品类型', 'information', 'awardStock', 'type', 'TYPE_LIMIT_THING_INT', '31', '限量物品', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE clazz='awardStock' AND type='type' AND field='TYPE_LIMIT_THING_INT');

-- ============ 验证: 期望5行 ============
SELECT clazz, type, field, `key`, value FROM communion.constant WHERE field = 'TYPE_LIMIT_THING_INT';
