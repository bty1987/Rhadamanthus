-- 用途: 工程单结算状态(construction.construction.balance) key=2 的字典文案由"不结算"改为"结算驳回", 配合 BALANCE_STATUS_REJECT_INT=2 / rejectConstructionForBalance 驳回置2
-- 修正: 原版插入行缺 type='balance', 前端按 (clazz,type) 归类取不到; 且 key=2 已存在 BALANCE_NONE_INT(不结算), 并存会文案冲突。本版未执行过/已执行过原版均可直接执行, 可重复执行
-- 执行前置: 先确认无历史"不结算"工程单(有数据则先确认其归属, 否则会显示为结算驳回):
--           SELECT cid, orderId, buid, balanceTime FROM construction.construction WHERE balanceStatus = 2;
-- 回滚方式: UPDATE communion.constant SET field='BALANCE_NONE_INT', name='不结算', `value`='不结算' WHERE module='construction' AND clazz='construction' AND type='balance' AND `key`='2';
-- 验证语句: SELECT * FROM communion.constant WHERE module='construction' AND clazz='construction' AND (type='balance' OR field='BALANCE_REJECT_INT'); -- type='balance' 应为 0/1/2 三行, 无 type 为空的行

-- 1. 清理原版插入的无 type 行
DELETE FROM communion.constant
WHERE module = 'construction' AND clazz = 'construction' AND field = 'BALANCE_REJECT_INT' AND (type IS NULL OR type <> 'balance');

-- 2. 既有 key=2 行改为结算驳回
UPDATE communion.constant SET field = 'BALANCE_REJECT_INT', name = '结算驳回', `value` = '结算驳回'
WHERE module = 'construction' AND clazz = 'construction' AND type = 'balance' AND `key` = '2';

-- 3. key=2 行不存在时补插
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, `value`, status)
SELECT '结算驳回', 'construction', 'construction', 'balance', 'BALANCE_REJECT_INT', '2', '结算驳回', 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT cid FROM communion.constant WHERE module = 'construction' AND clazz = 'construction' AND type = 'balance' AND `key` = '2') t);
