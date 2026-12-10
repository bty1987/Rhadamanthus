-- =====================================================================
-- 13: 全角色集团权限补全 (roleoperation 分公司 -> company=0 单向补齐)
-- =====================================================================
-- 用途:
--   分公司(company != 0)已配置而集团(company = 0)缺失的 (rid, oid) 权限组合,
--   逐组合补一条 company=0 记录, 使集团侧同名角色获得同等权限,
--   让缺少分公司权限的用户可借集团配置使用该操作。
--   2026-12-04 生产实测: 涉及 194 个角色 / 约 29969 行; 集团现状 9617 行, 分公司 564156 行。
-- 执行前置条件:
--   1) 本脚本幂等, 可重复执行(补齐后再跑为 0 行插入);
--   2) 建议低峰执行(约 3 万行 INSERT, 走 idx_rid_oid_company 索引, 预计秒级);
--   3) 执行前先记录回滚锚点:
--        SELECT MAX(roid) FROM communion.roleoperation;
--   4) 并发注意: 执行期间避免同时在权限管理页面保存角色授权(理论上有撞重复插入可能)。
-- 回滚方式:
--   DELETE FROM communion.roleoperation WHERE roid > <步骤3记录的锚点值>;
--   (本脚本只新增行、不改既有行, 按 roid 锚点删除即完全回滚)
-- 风险提示(已确认为业务预期):
--   单向扩权: 补齐后集团权限集 = 全部分公司权限集的并集,
--   所有公司挂相关角色者均将新增这些操作(含个别分公司特有操作)。
--   分公司侧存在 9 个 oid 在 communion.operation 无主(孤儿), 本脚本经 JOIN 自动排除。
-- =====================================================================

-- 预览(执行前跑, 核对待补行数: 总数应为 29969 左右; 按角色分布):
-- SELECT COUNT(*) FROM (SELECT rid, oid FROM communion.roleoperation WHERE company != 0 GROUP BY rid, oid) ro2
--   LEFT JOIN communion.roleoperation ro1 ON ro1.rid = ro2.rid AND ro1.oid = ro2.oid AND ro1.company = 0
--   WHERE ro1.roid IS NULL;
-- SELECT ro2.rid, COUNT(*) AS c FROM (SELECT rid, oid FROM communion.roleoperation WHERE company != 0 GROUP BY rid, oid) ro2
--   LEFT JOIN communion.roleoperation ro1 ON ro1.rid = ro2.rid AND ro1.oid = ro2.oid AND ro1.company = 0
--   WHERE ro1.roid IS NULL GROUP BY ro2.rid ORDER BY c DESC LIMIT 25;

insert into communion.roleoperation (rid, oid, cuid, createTime, company)
select ro2.rid, ro2.oid, ro2.cuid, now(), 0
from (
    select ro.rid, ro.oid, min(ro.cuid) as cuid
    from communion.roleoperation ro
    join communion.operation op on op.oid = ro.oid
    where ro.company != 0
    group by ro.rid, ro.oid
) ro2
left join communion.roleoperation ro1
    on ro1.rid = ro2.rid and ro1.oid = ro2.oid and ro1.company = 0
where ro1.roid is null;

-- 验证(执行后跑, 应返回 0):
-- SELECT COUNT(*) FROM (SELECT rid, oid FROM communion.roleoperation WHERE company != 0 GROUP BY rid, oid) ro2
--   LEFT JOIN communion.roleoperation ro1 ON ro1.rid = ro2.rid AND ro1.oid = ro2.oid AND ro1.company = 0
--   WHERE ro1.roid IS NULL;
