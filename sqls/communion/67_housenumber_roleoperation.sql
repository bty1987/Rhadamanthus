-- =====================================================================
-- 67号: queryHouseForNumber(oid=2311 楼号明文查询) roleoperation 授权
-- =====================================================================
-- 用途:
--   楼号脱敏收口后(HousePO.ptv maskFully, decoration链列表/详情楼号变****),
--   前端触点通过 queryHouseForNumber(oid=2311, through=0强权限)获取明文:
--     - decoration.js 楼号字段 click(装修单管理列表)
--     - 8个打印页豁免接入(balanceSales×3/balanceSelection/constructionNode/
--       constructionPlan/workerSalary/decorationSales/accessories/occessories)
--   本脚本按触点消费角色授予(生产role表干跑实测存在3个): 工程部监理(rid66,
--   77口同款先例)/预算管理员(rid10)/系统管理员(rid86), company=0全局哨兵
--   (沿77口家法: 单行company=0 = 角色全公司生效); 其余候选名(项目经理/工程经理/
--   质检员/监理)生产role表不存在已剔除, 后续如需扩圈按name补行即可。
--
-- 前置条件:
--   - operation oid=2311 已存在(66号段2已执行, 生产实测2026-12-02已补);
--   - 角色rid经生产干跑实测(66/10/86三个存在); WHERE按name匹配自适配rid。
--
-- 幂等性: NOT EXISTS(rid,oid,company) 守卫, 可重跑。
--
-- 回滚方式:
--   DELETE FROM communion.roleoperation WHERE oid = 2311;
--
-- 验证语句:
--   SELECT ro.rid, r.name, ro.company FROM communion.roleoperation ro
--   LEFT JOIN communion.role r ON ro.rid = r.rid WHERE ro.oid = 2311;
-- =====================================================================

-- ---------- 授权: 工程链 + 预算 + 管理(company=0 全局哨兵) ----------
INSERT INTO communion.roleoperation (rid, oid, cuid, company)
SELECT r.rid, 2311, 34, 0
FROM communion.role r
WHERE r.name IN ('工程部监理', '预算管理员', '系统管理员')
  AND NOT EXISTS (
    SELECT 1 FROM communion.roleoperation x
    WHERE x.rid = r.rid AND x.oid = 2311 AND x.company = 0
);

-- ---------- 验证 ----------
SELECT ro.rid, r.name AS role_name, ro.company FROM communion.roleoperation ro
LEFT JOIN communion.role r ON ro.rid = r.rid WHERE ro.oid = 2311;
