-- ============================================================================
-- 101_serviceapp_crm_scope_all.sql
-- ============================================================================
-- 用途: crm 应用完全放开总开关——userScope 'COMPANY'→'ALL'(与 supplier 94 号同款, 一条 UPDATE)
--
-- 🔴 配套 jar: factory 8.3.032 57,856B(含"ALL 模式固定票免白名单"适配)——
--   语义: userScope='ALL' = 该应用完全放开
--     · 代用户票(issueUserToken): 任意在职工号出票 + 免白名单(此前已生效)
--     · 固定票(issueServiceToken): 免 operations 白名单(本批新增, 位4 标记与代用户票同语义)
--   关闭/收紧: UPDATE userScope='COMPANY'(即时生效)→ 代用户票限绑定账号同公司 + 固定票恢复白名单约束;
--   急停: status=1 → 已出票 ≤60s 全失效。operations 白名单列对 ALL 应用不再参与判定。
--
-- 部署序: ① 换 factory 57,856B jar(M 节点 tomcat-3/4 BOOT 重启) → ② 执行本 UPDATE
--   (顺序换一下也能用, 但旧 jar 下 ALL 不对固定票生效, crm 固定票调新接口仍 110043)
--
-- 前置条件: crm 行存在(89 号); 幂等性: userScope 值级守卫, 可重跑
-- 回滚方式: 段3(回 COMPANY 即收紧; 注: 收紧后 crm 固定票仅剩白名单内接口)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: crm 总开关置 ALL ----------
UPDATE communion.serviceapp
SET userScope = 'ALL', updateTime = NOW()
WHERE appId = 'crm' AND userScope <> 'ALL';

-- ---------- 段3: 回滚/收紧(仅需要时执行) ----------
-- UPDATE communion.serviceapp SET userScope = 'COMPANY', updateTime = NOW() WHERE appId = 'crm';

-- ---------- 段4: 验证 ----------
-- SELECT appId, uid, userScope, status FROM communion.serviceapp WHERE appId IN ('supplier','crm');
-- 期望: 两行 userScope 均为 'ALL';
-- 冒烟(换新 jar 后): crm 固定票重放 queryCompanyForSF.do / addCustomerLead.do → 期望不再 110043
