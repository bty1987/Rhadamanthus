-- ============================================================================
-- 130_operation_normtion_make_split.sql
-- ============================================================================
-- 用途: 登记整单更新定额拆出的三个接口及创建定额单接口, 权限档位与角色授权照搬 makeNormtion(原来能整单生成的角色可直接使用)
--       makeNormtionForNormrice  整单只更新工费定额
--       makeNormtionForNormood   整单只更新材料定额
--       makeNormtionForNormtime  整单只更新工时定额
--       另登记 createNormtion   手动补建定额单
-- 前置: 先于 quotation jar 执行; 未登记时任何登录用户都可以调用
-- 注意: 段1 若查不到 makeNormtion, 说明它本身未登记, 段2/段3 均为 0 行, 四个新接口与它一样不受角色控制
-- 幂等: 重复执行段2/段3 均为 0 行
-- 回滚: DELETE FROM communion.roleoperation WHERE oid IN (SELECT oid FROM communion.operation WHERE operation IN ('makeNormtionForNormrice', 'makeNormtionForNormood', 'makeNormtionForNormtime', 'createNormtion'));
--       DELETE FROM communion.operation WHERE operation IN ('makeNormtionForNormrice', 'makeNormtionForNormood', 'makeNormtionForNormtime', 'createNormtion');
-- ============================================================================

-- ---------- 段1: 执行前查看 makeNormtion 现状 ----------
SELECT oid, operation, name, system, status, through, type, `write`, logFlag
FROM communion.operation WHERE operation = 'makeNormtion';

-- ---------- 段2: 登记 ----------
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT n.operation, n.name, o.system, o.status, o.through, o.type, o.`write`, o.logFlag
FROM communion.operation o
JOIN (SELECT 'makeNormtionForNormrice' AS operation, '更新工费定额' AS name
      UNION ALL SELECT 'makeNormtionForNormood', '更新材料定额'
      UNION ALL SELECT 'makeNormtionForNormtime', '更新工时定额'
      UNION ALL SELECT 'createNormtion', '创建定额单') n
LEFT JOIN communion.operation e ON e.operation = n.operation
WHERE o.operation = 'makeNormtion' AND e.oid IS NULL;

-- ---------- 段3: 授权照搬 makeNormtion ----------
INSERT INTO communion.roleoperation (rid, oid, cuid, company, createTime)
SELECT ro.rid, n.oid, ro.cuid, ro.company, NOW()
FROM communion.roleoperation ro
JOIN communion.operation o ON o.oid = ro.oid AND o.operation = 'makeNormtion'
JOIN communion.operation n ON n.operation IN ('makeNormtionForNormrice', 'makeNormtionForNormood', 'makeNormtionForNormtime', 'createNormtion')
LEFT JOIN communion.roleoperation e ON e.rid = ro.rid AND e.oid = n.oid AND e.company = ro.company
WHERE e.oid IS NULL;

-- ---------- 段4: 验证(makeNormtion 已登记时应 5 行, through 与 roles 一致) ----------
SELECT o.oid, o.operation, o.name, o.through, o.status,
       (SELECT COUNT(*) FROM communion.roleoperation ro WHERE ro.oid = o.oid) AS roles
FROM communion.operation o
WHERE o.operation IN ('makeNormtion', 'makeNormtionForNormrice', 'makeNormtionForNormood', 'makeNormtionForNormtime', 'createNormtion');
