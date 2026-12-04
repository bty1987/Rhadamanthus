-- ============================================================
-- 71: loginByWeChatCode 微信小程序配置补齐(communion war 库)
-- ============================================================
-- 用途:
--   Office 小程序一步免登 loginByWeChatCode.do 依赖 company=2 的微信三键配置;
--   communion war(ROOD, 承载 /communion/) 连接库 = rm-2zex3w4837e422i8x(主库) 的 communion.systemconfig,
--   该库此前无任何微信配置行 → 免登报"小程序配置缺失"。
--   Office 小程序 appid = wx9471dad38eb2e886 (project.config.json), secret 对应主库 WECHAT_SECRET_1_2。
--
-- ✅ 执行状态: 已于 2026-12-04 17:05 在 rm-2zex3w4837e422i8x 直接执行完成并验证
--    (company=2 三行齐全: WECHAT_WXAPI_PATH_STR / WECHAT_APPID_1 / WECHAT_SECRET_1)。
--    下述语句为幂等重放版(重复执行自动跳过), 可安全重放。
-- ⚠️ MySQL 5.6 兼容: 幂等守卫必须写 `... FROM DUAL WHERE NOT EXISTS(...)`,
--    不带 FROM 的 `SELECT ... WHERE` 在 5.6 是语法错误(5030)。
--
-- 执行库: rm-2zex3w4837e422i8x.mysql.rds.aliyuncs.com (communion schema)
-- 回滚方式:
--   DELETE FROM communion.systemconfig WHERE company=2 AND `key` IN ('WECHAT_WXAPI_PATH_STR','WECHAT_APPID_1','WECHAT_SECRET_1');
--   (communion war 原本不依赖这三个键, 回滚仅影响 loginByWeChatCode 一步免登)
--
-- 验证语句: 文件尾。
-- ============================================================

INSERT INTO communion.systemconfig (company, `key`, value, createTime)
SELECT 2, 'WECHAT_WXAPI_PATH_STR', 'https://api.weixin.qq.com/', NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE company=2 AND `key`='WECHAT_WXAPI_PATH_STR');

INSERT INTO communion.systemconfig (company, `key`, value, createTime)
SELECT 2, 'WECHAT_APPID_1', 'wx9471dad38eb2e886', NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE company=2 AND `key`='WECHAT_APPID_1');

INSERT INTO communion.systemconfig (company, `key`, value, createTime)
SELECT 2, 'WECHAT_SECRET_1', '5ac2250513680f74bc56f83c1ee27d04', NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE company=2 AND `key`='WECHAT_SECRET_1');

-- 验证(预期 3 行, APPID=wx9471dad38eb2e886):
SELECT company, `key`, LEFT(value,32) AS v, createTime
  FROM communion.systemconfig
 WHERE company=2 AND `key` IN ('WECHAT_WXAPI_PATH_STR','WECHAT_APPID_1','WECHAT_SECRET_1');
