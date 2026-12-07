-- ============================================================================
-- 94_serviceapp_supplier_uid_fl00479.sql
-- ============================================================================
-- 用途: supplier 应用绑定账号修正——svcsupplier 账号在 user 表不存在(2026-12-07 生产排查实锤,
--       issueUserToken/issueServiceToken 均 110041), 临时指向 FL-00479(白添宇, 在职, role168,
--       company=1)打通 issueUserToken 冒烟。
--
-- ⚠️ 临时性质: FL-00479 为个人账号, 仅作冒烟; 正式接入应建专用服务账号(注意 user 表双字段:
--    userId=工号 FL-xxxxx 形态 / loginId=登录名——issueUser 按 userId 工号字段查绑定,
--    建号后必须以 user.userId 的值回填 serviceapp.uid, 不能用登录名), 届时:
--    UPDATE communion.serviceapp SET uid='<服务账号工号>', updateTime=NOW() WHERE appId='supplier';
--
-- 前置条件: serviceapp 表存在 supplier 行(89 号已执行, 2026-12-07 查实)
-- 幂等性:   值级守卫(仅现值=svcsupplier 才改), 可重跑
-- 回滚方式: 段3(uid 改回 svcsupplier; 或建好正式服务账号后按上文替换)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 修正绑定 + 放开出票范围(不限制 userId, 任意在职用户可出票) ----------
UPDATE communion.serviceapp
SET uid = 'FL-00479', updateTime = NOW()
WHERE appId = 'supplier'
  AND uid = 'svcsupplier';

-- userScope=ALL: 出票不再限公司(绑定账号 company 基准失效), userId 只要在职即可出票;
-- 恒拒保护仍在: authcodeDenyUsers 名单 + root + 超级角色
UPDATE communion.serviceapp
SET userScope = 'ALL', updateTime = NOW()
WHERE appId = 'supplier'
  AND userScope = 'COMPANY';

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.serviceapp SET uid = 'svcsupplier', updateTime = NOW() WHERE appId = 'supplier';

-- ---------- 段4: 验证 ----------
-- SELECT appId, uid, userScope, status FROM communion.serviceapp WHERE appId = 'supplier';
-- 期望: uid='FL-00479', userScope='ALL';
-- 冒烟(任意在职 userId 均可, 例):
-- curl -X POST https://platform-erp.fanglin.vip/issueUserToken.do \
--      -d "appId=supplier&appSecret=<secret>&userId=FL-00479"
-- 期望: {"token":"T1-...","expiresIn":"7200"}
