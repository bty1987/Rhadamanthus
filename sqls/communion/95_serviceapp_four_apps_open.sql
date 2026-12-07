-- ============================================================================
-- 95_serviceapp_four_apps_open.sql
-- ============================================================================
-- 用途: platform/construction/crm/finance 四应用出票范围放开 userScope=ALL——
--   issueUserToken(appId+appSecret+任意在职工号)→ 该用户本人短时 T1- 票, 不限制 userId。
--
-- 🔴 代码语义修正后本文件只做范围配置, 不再需要动 uid/建 svc 账号!
--   (issueUser 已改为: ALL 模式不依赖绑定账号——绑定账号 uid 语义只属 issueServiceToken 固定身份票;
--    2026-12-07 修正前 ALL 也强制校验绑定账号存在, 逼出"全指向 FL-00479"的坏补丁, 已废弃该思路。
--    supplier 行 uid 现值=FL-00479 系 94 号临时补丁产物, 对 ALL 模式无影响, 可留可回滚。)
--
-- 🔴 凭证等级提醒: userScope=ALL 后每套 appId+appSecret = "全公司在职用户免登钥匙",
--   须按密钥级保管; 泄露急停 = UPDATE serviceapp SET status=1 WHERE appId='<appId>'; (≤60s 全失效)
--   恒拒保护仍在: authcodeDenyUsers 名单 + root + 超级角色。
--
-- 🔴 部署序: 本 UPDATE 即时生效(改库免重启); 但配套 factory jar 必须是 8.3.032 57,779B
--   (含 issueUser 范围语义修正版)——旧 jar 下 ALL 模式仍校验绑定账号, svc 账号未建则依旧 110041。
--
-- 前置条件: 89 号已执行(四应用行存在); 93 号已执行(userScope 列存在)
-- 幂等性:   userScope 值级守卫, 可重跑
-- 回滚方式: 段3(回 COMPANY; 注意回滚后 COMPANY 模式要求绑定账号在职可用)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 四应用范围放开 ----------
UPDATE communion.serviceapp
SET userScope = 'ALL', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND userScope = 'COMPANY';

-- ---------- 段3: 回滚(仅需要时执行; 回滚后 COMPANY 模式需绑定账号在职可用) ----------
-- UPDATE communion.serviceapp SET userScope = 'COMPANY', updateTime = NOW()
-- WHERE appId IN ('platform','construction','crm','finance');

-- ---------- 段4: 验证 ----------
-- SELECT appId, uid, userScope, status FROM communion.serviceapp ORDER BY appId;
-- 期望: 五行 userScope='ALL', status=0;
-- 冒烟(以 crm 为例, 任意在职工号):
--   curl -X POST https://platform-erp.fanglin.vip/issueUserToken.do \
--        -d "appId=crm&appSecret=<secret>&userId=FL-xxxxx"
--   期望: {"token":"T1-...","expiresIn":"7200"}
