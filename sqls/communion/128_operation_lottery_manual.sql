-- ============================================================================
-- 128_operation_lottery_manual.sql
-- ============================================================================
-- 用途: 登记手动添加抽奖券接口 addDecorationActivityItemForLottery, through=0(须按角色授权)
-- 🔴 必须先于 decoration jar 执行: 接口未登记时, 任何登录用户都可以调用
-- 执行后默认没有角色可用(super 除外), 在角色权限里把"手动添加抽奖券"分配给允许发券的角色
-- 幂等: 重复执行 0 行; 权限实时查库, 无需重启
-- 回滚: DELETE FROM communion.roleoperation WHERE oid = (SELECT oid FROM communion.operation WHERE operation = 'addDecorationActivityItemForLottery');
--       DELETE FROM communion.operation WHERE operation = 'addDecorationActivityItemForLottery';
-- ============================================================================
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addDecorationActivityItemForLottery', '手动添加抽奖券', 1, 0, 0, 0, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addDecorationActivityItemForLottery');

-- 验证: 应 1 行, through=0
SELECT oid, operation, name, through, status FROM communion.operation WHERE operation = 'addDecorationActivityItemForLottery';
