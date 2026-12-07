-- ============================================================================
-- 97_serviceapp_bind_service_accounts.sql
-- ============================================================================
-- 用途: 五应用绑定专用服务账号, 替代 FL-00479 临时绑定(用户拍板: 个人账号不得承担服务身份)——
--   uid 取 user.userId(工号): 按 loginId='svc*' 定位页面所建服务账号, 自动回填工号, 避免手抄出错。
--
-- 🔴 前置(页面建号, 缺一不可):
--   登录名=svcplatform/svcsupplier/svcconstruction/svccrm/svcfinance, 姓名=XX服务账号,
--   角色=任意基础角色(签发校验要求 roleId 非空), 状态=在职, 允许登录=否(isLogin=0),
--   密码随机不发放。某账号未建 → 对应 UPDATE 静默 0 行(EXISTS 守卫), 该应用维持现状。
--
-- 机制说明: userScope=ALL 模式下绑定账号不参与出票校验(只属 issueServiceToken 固定票身份),
--   固定票此后以低权服务账号身份运行(替代此前 FL-00479 个人身份), isLogin=0 保证不可人工登录。
--
-- 幂等性: 可重跑(EXISTS 守卫, 同值重写无害)
-- 回滚方式: 无"回滚到 svc*原值"态(原值账号不存在); 回滚=改绑其他在职账号, 模板见段3
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 五应用绑定(按 loginId 定位工号) ----------
UPDATE communion.serviceapp sa
SET sa.uid = (SELECT u.userId FROM communion.user u WHERE u.loginId = 'svcplatform' LIMIT 1), sa.updateTime = NOW()
WHERE sa.appId = 'platform' AND EXISTS (SELECT 1 FROM communion.user u WHERE u.loginId = 'svcplatform' AND u.status = 0);

UPDATE communion.serviceapp sa
SET sa.uid = (SELECT u.userId FROM communion.user u WHERE u.loginId = 'svcsupplier' LIMIT 1), sa.updateTime = NOW()
WHERE sa.appId = 'supplier' AND EXISTS (SELECT 1 FROM communion.user u WHERE u.loginId = 'svcsupplier' AND u.status = 0);

UPDATE communion.serviceapp sa
SET sa.uid = (SELECT u.userId FROM communion.user u WHERE u.loginId = 'svcconstruction' LIMIT 1), sa.updateTime = NOW()
WHERE sa.appId = 'construction' AND EXISTS (SELECT 1 FROM communion.user u WHERE u.loginId = 'svcconstruction' AND u.status = 0);

UPDATE communion.serviceapp sa
SET sa.uid = (SELECT u.userId FROM communion.user u WHERE u.loginId = 'svccrm' LIMIT 1), sa.updateTime = NOW()
WHERE sa.appId = 'crm' AND EXISTS (SELECT 1 FROM communion.user u WHERE u.loginId = 'svccrm' AND u.status = 0);

UPDATE communion.serviceapp sa
SET sa.uid = (SELECT u.userId FROM communion.user u WHERE u.loginId = 'svcfinance' LIMIT 1), sa.updateTime = NOW()
WHERE sa.appId = 'finance' AND EXISTS (SELECT 1 FROM communion.user u WHERE u.loginId = 'svcfinance' AND u.status = 0);

-- ---------- 段3: 改绑模板(仅需要时执行; 换任一在职账号即可) ----------
-- UPDATE communion.serviceapp SET uid = '<在职账号工号>', updateTime = NOW() WHERE appId = '<appId>';

-- ---------- 段4: 验证 ----------
-- SELECT sa.appId, sa.uid, u.loginId, u.currentName, u.status, u.isLogin, u.roleId
-- FROM communion.serviceapp sa LEFT JOIN communion.user u ON u.userId = sa.uid
-- ORDER BY sa.appId;
-- 期望: 五行 uid=各服务账号工号, loginId=svc*, status=0(在职), isLogin=0, roleId 非空;
-- 冒烟: crm issueServiceToken 重出固定票 → 身份应为 svccrm 服务账号(非 FL-00479)
