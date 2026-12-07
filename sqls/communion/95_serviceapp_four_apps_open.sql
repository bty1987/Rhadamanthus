-- ============================================================================
-- 95_serviceapp_four_apps_open.sql(最终版)
-- ============================================================================
-- 用途: platform/construction/crm/finance 四应用启用——
--   ① uid 指向 FL-00479(过凭证联检; 原 svc* 登录名形态账号在 user 表不存在, 按 userId 工号查必 110041)
--   ② userScope=ALL(不限制出票 userId, 任意在职用户; root/authcodeDenyUsers 恒拒)
--
-- 配套 jar: factory 8.3.032 57,813B(位4 代用户票适配版)——🔴必须先换 jar 再执行本 SQL 亦可,
--   顺序无强约束, 但两端点全功能可用需 jar+SQL 都到位:
--   - issueUserToken(对外推荐契约): ALL 模式出票, 票权限=目标用户本人完整权限(restricted 位4,
--     resolve 不挂 operations/ip 白名单), 调用方拿到票即等同本人登录态, 零额外配置
--   - issueServiceToken(固定身份票): uid=FL-00479 后可出固定身份票, operations 白名单照常生效
--
-- supplier(94号)已先行同款验证: 出票/任意userId/T1-票验身份全通。
--
-- 🔴 凭证等级提醒: userScope=ALL + 代用户票不受白名单限 → 每套 appId+appSecret = "全公司免登钥匙",
--   按密钥级保管; 泄露急停 = UPDATE serviceapp SET status=1 WHERE appId='<appId>'; (≤60s 已出票全失效)
--   恒拒保护仍在: authcodeDenyUsers 名单 + root + 超级角色(改库即时生效)。
--
-- 前置条件: 89 号已执行(四应用行存在); 93 号已执行(userScope 列存在)
-- 幂等性:   uid LIKE 'svc%' 与 userScope 值级守卫, 可重跑
-- 回滚方式: 段3(按原 uid 值恢复 + userScope 回 COMPANY; 回滚后 COMPANY 模式需绑定账号在职可用)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 四应用启用 ----------
UPDATE communion.serviceapp
SET uid = 'FL-00479', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND uid LIKE 'svc%';

UPDATE communion.serviceapp
SET userScope = 'ALL', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND userScope = 'COMPANY';

-- ---------- 段3: 回滚(仅需要时执行; 回滚后 COMPANY 模式需绑定账号在职可用) ----------
-- UPDATE communion.serviceapp SET uid = 'svcplatform',     updateTime = NOW() WHERE appId = 'platform';
-- UPDATE communion.serviceapp SET uid = 'svcconstruction', updateTime = NOW() WHERE appId = 'construction';
-- UPDATE communion.serviceapp SET uid = 'svccrm',          updateTime = NOW() WHERE appId = 'crm';
-- UPDATE communion.serviceapp SET uid = 'svcfinance',      updateTime = NOW() WHERE appId = 'finance';
-- UPDATE communion.serviceapp SET userScope = 'COMPANY',   updateTime = NOW()
--  WHERE appId IN ('platform','construction','crm','finance');

-- ---------- 段4: 验证 ----------
-- SELECT appId, uid, userScope, status FROM communion.serviceapp ORDER BY appId;
-- 期望: 五行 uid='FL-00479'(supplier 由 94 号先行), userScope='ALL', status=0;
-- 冒烟(以 crm 为例, 任意在职工号):
--   curl -X POST https://platform-erp.fanglin.vip/issueUserToken.do \
--        -d "appId=crm&appSecret=<secret>&userId=FL-xxxxx"
--   期望: {"token":"T1-...","expiresIn":"7200"}
