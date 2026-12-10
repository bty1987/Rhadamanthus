-- ==========================================================================================
-- 12号: 工程部监理角色分配「查询客户电话」权限 (oid=77 queryCustomerForPhone)
-- ==========================================================================================
-- 用途:
--   业务需求: role.name=监理 的角色分配 operation=querycustomerforphone 权限。
--   实测: communion.role 中无精确 name='监理' 的角色; 含"监理"的共 3 个:
--     rid=66  工程部监理       company=0  (集团通用, 455 用户, 跨 18 公司) ← 本脚本主案
--     rid=372 方林整装主材监理  company=1  (0 用户, 空壳, 可选段默认注释)
--     rid=449 北京工程部监理    company=73 (0 用户, 空壳, 可选段默认注释)
--   目标操作: oid=77 name='查询客户电话(有记录)' operation='queryCustomerForPhone'
--     through=0 强权限(角色×oid×company 三键), 查询自动留痕(customerrecord)
--
-- 🔴 影响面(必须知悉):
--   - oid=77 当前全库 roleoperation 零授权(59号治理后收窄到零), 本脚本从零开放
--   - rid=66 现有 455 个用户(userrole)跨 18 个公司, 配权后全部获得客户电话查询能力
--   - 兜底: 77 为"有记录"版(每次查询写 customerrecord 留痕可审计)+ 34/77 实名认证闸
--     (未实名客户查询受限)—— 34(无记录版)/280(签约版)本次不配, 保持最小授权
--
-- 字段说明:
--   roleoperation.company=0 → 全公司通用(权限判定 company IN (用户公司, 0));
--   cuid=34(操作人白添宇); roid 自增不写
--
-- 执行前置条件: 无(即插即用, 权限判定实时查库, 无需重启)
-- 回滚方式: 文末回滚段(按 rid+oid 精确 DELETE)
-- 验证语句: 文末验证段
-- ==========================================================================================

-- 0. 备份(当前 oid=77 零授权, 备份为空表, 防执行期间有人新增)
DROP TABLE IF EXISTS communion.bak_20261129_roleoperation_oid77;
CREATE TABLE communion.bak_20261129_roleoperation_oid77
  AS SELECT * FROM communion.roleoperation WHERE oid = 77;

-- 1. 主事务: 工程部监理(rid=66) 配 queryCustomerForPhone(oid=77)
START TRANSACTION;

INSERT INTO communion.roleoperation (rid, oid, cuid, company, createTime)
SELECT 66, 77, 34, 0, NOW() FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM communion.roleoperation WHERE rid = 66 AND oid = 77
);

COMMIT;

-- 1.1 可选段: 另两个监理空壳角色(当前 0 用户, 配权后未来挂入即生效, 需要时启用)
-- START TRANSACTION;
-- INSERT INTO communion.roleoperation (rid, oid, cuid, company, createTime)
-- SELECT 372, 77, 34, 0, NOW() FROM DUAL
-- WHERE NOT EXISTS (SELECT 1 FROM communion.roleoperation WHERE rid = 372 AND oid = 77);
-- INSERT INTO communion.roleoperation (rid, oid, cuid, company, createTime)
-- SELECT 449, 77, 34, 0, NOW() FROM DUAL
-- WHERE NOT EXISTS (SELECT 1 FROM communion.roleoperation WHERE rid = 449 AND oid = 77);
-- COMMIT;

-- 2. 验证
-- 2.1 配权行存在(预期 1 行: rid=66, oid=77, company=0)
SELECT roid, rid, oid, cuid, company, createTime FROM communion.roleoperation
WHERE rid = 66 AND oid = 77;

-- 2.2 生效人数(预期 455)
SELECT COUNT(DISTINCT ur.uid) AS effected_users
FROM communion.userrole ur WHERE ur.rid = 66;

-- 2.3 全库 oid=77 授权面(预期仅 1 行 rid=66)
SELECT rid, oid, company FROM communion.roleoperation WHERE oid = 77;

-- ==========================================================================================
-- 回滚(撤销 66 的 77 号授权, 恢复 59 号治理后的零授权态)
-- DELETE FROM communion.roleoperation WHERE rid = 66 AND oid = 77;
-- ==========================================================================================
