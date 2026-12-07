-- ============================================================================
-- 102_operation_forsf_family_through2.sql
-- ============================================================================
-- 用途: ForSF 接口家族(6个)through 0→2——crm 集成联调实测 queryCompanyForSF.do 白名单已过但
--       -2 无操作权限(through=0 强校验, 票身份无 roleoperation 授权行), 照 84 号表驱动模式降档:
--       through=2 = 有效登录即可用, 不依赖 roleoperation(员工/服务账号零配套)。
--
-- 家族清单(源码 @Action 全量盘点, 2026-12-07):
--   queryCompanyForSF / queryCustomerDeptRuleByDbidForSF / queryDepartmentByNameForSF /
--   queryUserByPinyinForSF / updateCustomerChanceForSF / updateDecorationForSF
--
-- 🔴 边界说明: through=2 后这些接口对"任何有效登录身份"可用(不限 crm 票)——其中
--   updateCustomerChanceForSF / updateDecorationForSF 为写接口; 既有防线仍在:
--   业务层归属/状态校验 + 敏感数据加密展示 + 操作日志; 如需再收紧, 可通过 roleoperation 精配后回 0。
--
-- 前置条件: operation 表中 6 个接口均已登记(影子收集已注册, SLS 流量实证); 幂等: through 值守卫可重跑
-- 回滚方式: 段3(全部回 through=0)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 原值备份 ----------
CREATE TABLE IF NOT EXISTS bak_operation_forsf_20261207_102 AS
SELECT oid, operation, name, type, through, status, system, `write`, logFlag
FROM communion.operation
WHERE operation IN ('queryCompanyForSF','queryCustomerDeptRuleByDbidForSF','queryDepartmentByNameForSF','queryUserByPinyinForSF','updateCustomerChanceForSF','updateDecorationForSF');

-- ---------- 段2: 降档 through 0→2 ----------
UPDATE communion.operation
SET through = 2
WHERE operation IN ('queryCompanyForSF','queryCustomerDeptRuleByDbidForSF','queryDepartmentByNameForSF','queryUserByPinyinForSF','updateCustomerChanceForSF','updateDecorationForSF')
  AND through = 0;

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.operation o JOIN bak_operation_forsf_20261207_102 b ON b.oid = o.oid
-- SET o.through = b.through;

-- ---------- 段4: 验证 ----------
-- SELECT operation, through FROM communion.operation
-- WHERE operation IN ('queryCompanyForSF','queryCustomerDeptRuleByDbidForSF','queryDepartmentByNameForSF','queryUserByPinyinForSF','updateCustomerChanceForSF','updateDecorationForSF');
-- 期望: 6 行全部 through=2;
-- 冒烟: crm 固定票重放 queryCompanyForSF.do → 期望返回数据或业务参数错误, 不再 -2
