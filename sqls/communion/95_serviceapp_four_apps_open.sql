-- ============================================================================
-- 95_serviceapp_four_apps_open.sql
-- ============================================================================
-- 用途: platform/construction/crm/finance 四应用照 supplier 已验证模式放开——
--   uid 临时指向 FL-00479(过凭证联检; svcsupplier 等登录名形态账号在 user 表不存在,
--   issueUser 按 user.userId 工号字段查绑定 → 登录名绑一律 110041, 2026-12-07 实锤)
--   + userScope=ALL(不限制出票 userId, 任意在职用户; root/authcodeDenyUsers 恒拒)
--
-- supplier 已按同款执行(uid=FL-00479 + userScope=ALL, 94号), 生产实测出票/任意userId/票可用全通。
--
-- 🔴 凭证等级提醒: userScope=ALL 后每套 appId+appSecret = "全公司在职用户免登钥匙",
--   须按密钥级保管; 泄露急停 = UPDATE serviceapp SET status=1 WHERE appId='<appId>'; (≤60s 全失效)
-- 正式接入后应建专用服务账号(userId 工号形态)替换 uid, 模板:
--   UPDATE communion.serviceapp SET uid='<服务账号工号>', updateTime=NOW() WHERE appId='<appId>';
--
-- 前置条件: 89 号已执行(四应用行存在, supplier 已验证); 幂等性: uid/userScope 值级守卫, 可重跑
-- 回滚方式: 段3(uid 改回 svc* 原值 + userScope 回 COMPANY)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 四应用绑定修正 + 范围放开 ----------
UPDATE communion.serviceapp
SET uid = 'FL-00479', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND uid = 'svcsupplier';

UPDATE communion.serviceapp
SET uid = 'FL-00479', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND uid = 'svcplatform';

UPDATE communion.serviceapp
SET uid = 'FL-00479', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND uid = 'svcconstruction';

UPDATE communion.serviceapp
SET uid = 'FL-00479', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND uid = 'svccrm';

UPDATE communion.serviceapp
SET uid = 'FL-00479', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND uid = 'svcfinance';

UPDATE communion.serviceapp
SET userScope = 'ALL', updateTime = NOW()
WHERE appId IN ('platform','construction','crm','finance') AND userScope = 'COMPANY';

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.serviceapp SET uid = 'svcplatform',   updateTime = NOW() WHERE appId = 'platform';
-- UPDATE communion.serviceapp SET uid = 'svcconstruction', updateTime = NOW() WHERE appId = 'construction';
-- UPDATE communion.serviceapp SET uid = 'svccrm',        updateTime = NOW() WHERE appId = 'crm';
-- UPDATE communion.serviceapp SET uid = 'svcfinance',    updateTime = NOW() WHERE appId = 'finance';
-- UPDATE communion.serviceapp SET userScope = 'COMPANY', updateTime = NOW() WHERE appId IN ('platform','construction','crm','finance');

-- ---------- 段4: 验证 ----------
-- SELECT appId, uid, userScope, status FROM communion.serviceapp ORDER BY appId;
-- 期望: 五行全部 uid='FL-00479', userScope='ALL', status=0;
-- 冒烟(以 crm 为例):
--   curl -X POST https://platform-erp.fanglin.vip/issueUserToken.do \
--        -d "appId=crm&appSecret=<secret>&userId=FL-xxxxx"
--   期望: {"token":"T1-...","expiresIn":"7200"}
