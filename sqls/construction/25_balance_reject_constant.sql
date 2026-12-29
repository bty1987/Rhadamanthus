-- 用途: 工程单结算状态新增"结算驳回"枚举(字典), 配合 BALANCE_STATUS_REJECT_INT=2 / rejectConstructionForBalance 驳回置2
-- 执行前置: 无依赖, 任意时间可执行(前端缓存过期或刷新后生效)
-- 回滚方式: DELETE FROM communion.constant WHERE module='construction' AND clazz='construction' AND field='BALANCE_REJECT_INT';
-- 验证语句: SELECT * FROM communion.constant WHERE module='construction' AND clazz='construction' AND field='BALANCE_REJECT_INT';

INSERT INTO communion.constant (module, clazz, field, `key`, `value`, status)
SELECT 'construction', 'construction', 'BALANCE_REJECT_INT', '2', '结算驳回', 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='construction' AND clazz='construction' AND field='BALANCE_REJECT_INT');
