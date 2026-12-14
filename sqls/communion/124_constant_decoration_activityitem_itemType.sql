-- 用途: 常量表新增 decoration/decorationActivityItem/itemType 组(活动物品类型下拉, 供 decoration4activity
--       页面 itemType 下拉经 constant.decoration().decorationActivityItem.itemType.datas 赋值)
--       0券/1物品/2红包/10额度券(与原页面写死option一致, 30/31限量奖品走申领审批链不在直接添加范围)
-- 前置: communion.constant 表; queryConstant 无公司过滤(全局共享), 一份即可; 幂等(NOT EXISTS), 可重跑
-- 回滚: DELETE FROM communion.constant WHERE module='decoration' AND clazz='decorationActivityItem' AND type='itemType';
-- 验证: SELECT `key`, value, field FROM communion.constant
--        WHERE module='decoration' AND clazz='decorationActivityItem' AND type='itemType' AND status=0;  -- 应4行

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'decoration', 'decorationActivityItem', 'itemType', 'itemType', '0', '券', 0
  FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant
   WHERE module='decoration' AND clazz='decorationActivityItem' AND type='itemType' AND `key`='0');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'decoration', 'decorationActivityItem', 'itemType', 'itemType', '1', '物品', 0
  FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant
   WHERE module='decoration' AND clazz='decorationActivityItem' AND type='itemType' AND `key`='1');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'decoration', 'decorationActivityItem', 'itemType', 'itemType', '2', '红包', 0
  FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant
   WHERE module='decoration' AND clazz='decorationActivityItem' AND type='itemType' AND `key`='2');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '活动物品类型', 'decoration', 'decorationActivityItem', 'itemType', 'itemType', '10', '额度券', 0
  FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant
   WHERE module='decoration' AND clazz='decorationActivityItem' AND type='itemType' AND `key`='10');
