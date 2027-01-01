-- ============================================================================
-- 132_operation_approval_belong_compare.sql
-- ============================================================================
-- 用途: 登记归属变更对比查询接口 queryApprovalDecorationBelongByAId(审批列表"详情"按钮使用)
--       权限档位照搬 pageApprovalForReceive; 授权给能打开任一审批列表的角色
--       (pageApprovalForSend / pageApprovalForReceive / pageApprovalForReceiveDept / pageApproval)
-- 前置: 先于 approval jar 执行; 未登记时任何登录用户都可以调用
-- 注意: 段1 若四个列表接口的 through 不一致, 先确认再执行段2;
--       段1 若查不到 pageApprovalForReceive, 段2/段3 均为 0 行, 新接口与它一样不受角色控制
-- 幂等: 重复执行段2/段3 均为 0 行
-- 回滚: DELETE FROM communion.roleoperation WHERE oid IN (SELECT oid FROM communion.operation WHERE operation = 'queryApprovalDecorationBelongByAId');
--       DELETE FROM communion.operation WHERE operation = 'queryApprovalDecorationBelongByAId';
-- ============================================================================

-- ---------- 段1: 执行前查看审批列表接口现状 ----------
SELECT oid, operation, name, system, status, through, type, `write`, logFlag
FROM communion.operation
WHERE operation IN ('pageApprovalForSend', 'pageApprovalForReceive', 'pageApprovalForReceiveDept', 'pageApproval');

-- ---------- 段2: 登记 ----------
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryApprovalDecorationBelongByAId', '查询归属变更对比', o.system, o.status, o.through, o.type, o.`write`, o.logFlag
FROM communion.operation o
LEFT JOIN communion.operation e ON e.operation = 'queryApprovalDecorationBelongByAId'
WHERE o.operation = 'pageApprovalForReceive' AND e.oid IS NULL;

-- ---------- 段3: 授权 ----------
INSERT INTO communion.roleoperation (rid, oid, cuid, company, createTime)
SELECT ro.rid, n.oid, MIN(ro.cuid), ro.company, NOW()
FROM communion.roleoperation ro
JOIN communion.operation o ON o.oid = ro.oid AND o.operation IN ('pageApprovalForSend', 'pageApprovalForReceive', 'pageApprovalForReceiveDept', 'pageApproval')
JOIN communion.operation n ON n.operation = 'queryApprovalDecorationBelongByAId'
LEFT JOIN communion.roleoperation e ON e.rid = ro.rid AND e.oid = n.oid AND e.company = ro.company
WHERE e.oid IS NULL
GROUP BY ro.rid, n.oid, ro.company;

-- ---------- 段4: 验证(新接口应 1 行, through 与 pageApprovalForReceive 一致) ----------
SELECT o.oid, o.operation, o.name, o.through, o.status,
       (SELECT COUNT(*) FROM communion.roleoperation ro WHERE ro.oid = o.oid) AS roles
FROM communion.operation o
WHERE o.operation IN ('pageApprovalForReceive', 'queryApprovalDecorationBelongByAId');
