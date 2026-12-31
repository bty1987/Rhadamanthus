-- ============================================================================
-- 129_operation_normtion_lock_copy_activity.sql
-- ============================================================================
-- 用途: 登记以下三个接口, through=0(须按角色授权)
--       lockNormtion    锁定定额单(定额单列表页/拆单页)
--       unlockNormtion  解锁定额单(定额单列表页/拆单页)
--       copyActivity    复制活动到其他公司(活动页)
--       未登记时任何登录用户都可以调用
-- 🔴 执行后立即生效(权限实时查库, 无需重启): 除 super 外所有角色都不能再用, 直到完成授权; 请执行后马上分配角色
-- 授权: 在角色权限里分配, 或用段4 模板
-- 不受影响: 查看锁定状态(queryNormtionLockStatus)不在本批, 没有锁定权限的人照常能看
-- 幂等: 重复执行段2/段3 均为 0 行
-- 回滚: DELETE FROM communion.roleoperation WHERE oid IN (SELECT oid FROM communion.operation WHERE operation IN ('lockNormtion', 'unlockNormtion', 'copyActivity'));
--       DELETE FROM communion.operation WHERE operation IN ('lockNormtion', 'unlockNormtion', 'copyActivity');
--       (段1 若查到已有记录, 不要删除, 按段1 结果改回原值)
-- ============================================================================

-- ---------- 段1: 执行前查看(正常 0 行; 有记录请先保存结果, 供回滚) ----------
SELECT oid, operation, name, system, status, through, type, `write`, logFlag
FROM communion.operation
WHERE operation IN ('lockNormtion', 'unlockNormtion', 'copyActivity');

-- ---------- 段2: 已有记录统一为启用 + 按角色授权 ----------
UPDATE communion.operation
SET through = 0, status = 0
WHERE operation IN ('lockNormtion', 'unlockNormtion', 'copyActivity')
  AND (through IS NULL OR through <> 0 OR status IS NULL OR status <> 0);

-- ---------- 段3: 登记 ----------
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'lockNormtion', '锁定定额单', 1, 0, 0, 0, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'lockNormtion');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'unlockNormtion', '解锁定额单', 1, 0, 0, 0, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'unlockNormtion');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'copyActivity', '复制活动到其他公司', 1, 0, 0, 0, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'copyActivity');

-- ---------- 段4: 授权模板(可选, 默认不执行) ----------
-- 替换 <角色rid>、<公司>(0=所有公司)、<操作人uid>; 按需增减接口名
-- INSERT INTO communion.roleoperation (rid, oid, cuid, company, createTime)
-- SELECT <角色rid>, o.oid, <操作人uid>, <公司>, NOW()
-- FROM communion.operation o
-- WHERE o.operation IN ('lockNormtion', 'unlockNormtion')
--   AND NOT EXISTS (SELECT 1 FROM communion.roleoperation ro WHERE ro.rid = <角色rid> AND ro.oid = o.oid AND ro.company = <公司>);

-- ---------- 段5: 验证(应 3 行, through=0, status=0; roles=已授权条数) ----------
SELECT o.oid, o.operation, o.name, o.through, o.status,
       (SELECT COUNT(*) FROM communion.roleoperation ro WHERE ro.oid = o.oid) AS roles
FROM communion.operation o
WHERE o.operation IN ('lockNormtion', 'unlockNormtion', 'copyActivity');
