-- ============================================================
-- 70: 登录族接口 `write`=0 (authWriteGuard 开启前置)
-- ============================================================
-- 背景:
--   68 号 DDL 新增 communion.operation.`write` 列, 缺省 1(宁严勿松); authWriteGuard 开启后,
--   PASS(免检) 且 `write`=1 的接口必须携带有效凭证。68 号 4.1 的只读标 0 按 query/get 等前缀匹配,
--   未覆盖"会写库、但天然无凭证"的登录族入口 → 守卫一开, 登录/免登/退出全部 110005。
--
-- 范围(登录族: 调用时尚无有效凭证, 自身负责鉴权):
--   doLogin / phoneAuthCode / requestAuthCode    账号密码/手机验证码/兼容期换票
--   requestLoginChallenge / queryVode / verifyCode  登录挑战与验证码(68 号 4.1 已列, 此处重复幂等)
--   requestDDConfig / queryDDUserInfo / queryWecomUserInfo  钉钉/企微免登
--   makeWeChatAppSession / loginByWeChatCode    微信小程序免登
--   logout                                       令牌过期后仍需能退出清 Cookie
--   不含 changeAuthCode/updateAuthCode: 二者本身要求有效凭证, 守卫不改变其结果
--
-- 执行前置条件:
--   1. 68 号 DDL 已执行(`write` 列存在); 69 号已执行(loginByWeChatCode 已登记)
--   2. 必须在开启 authWriteGuard 之前执行; 守卫关闭时本脚本无任何行为影响
--   3. 幂等, 可重复执行
--
-- 回滚方式:
--   UPDATE communion.operation SET `write` = 1 WHERE operation IN (...同下...);
-- ============================================================

UPDATE communion.operation SET `write` = 0
 WHERE operation IN (
   'doLogin', 'phoneAuthCode', 'requestAuthCode',
   'requestLoginChallenge', 'queryVode', 'verifyCode',
   'requestDDConfig', 'queryDDUserInfo', 'queryWecomUserInfo',
   'makeWeChatAppSession', 'loginByWeChatCode',
   'logout'
 );

-- 验证: 期望以上已登记接口全部 write=0; 未出现的接口说明尚未登记(PASS 判定不到, 守卫不涉及)
SELECT operation, through, `write`
  FROM communion.operation
 WHERE operation IN (
   'doLogin', 'phoneAuthCode', 'requestAuthCode',
   'requestLoginChallenge', 'queryVode', 'verifyCode',
   'requestDDConfig', 'queryDDUserInfo', 'queryWecomUserInfo',
   'makeWeChatAppSession', 'loginByWeChatCode',
   'logout'
 )
 ORDER BY operation;
