-- ============================================================
-- 71: loginByWeChatCode 微信小程序配置补齐(communion 专用库)
-- ============================================================
-- 用途:
--   loginByWeChatCode.do 一步免登(makeSession)按 `WECHAT_APPID_1`/`WECHAT_SECRET_1`(company=2,
--   即 Office 小程序 company=54429131 经 decodeCompany 得 cid=2)查询微信配置;
--   该查询落在 communion war 连接的 communion 专用库(rm-2ze6qgdw1vit531v3 / 172.16.2.212),
--   该库 systemconfig 无任何微信配置行 → 免登报"小程序配置缺失"。
--   Office 小程序 appid=wx9471dad38eb2e886 = 主库 WECHAT_APPID_1_2(WECHAT_SECRET_1_2 为其密钥)。
--
-- 🔴 执行前置条件:
--   1. 两段式执行: 步骤① 在【主库 rm-2zex3w4837e422i8x】执行生成 INSERT 语句;
--      步骤② 把生成的语句拿到【communion 专用库 rm-2ze6qgdw1vit531v3(172.16.2.212)】执行。
--      🔴 两步的库不可搞反(密钥从主库搬运到 communion 库)。
--   2. 秘钥值不出现在本文件(步骤①动态生成), 避免密钥落盘扩散。
--   3. 需 communion 库 INSERT 权限。
--
-- 回滚方式:
--   DELETE FROM communion.systemconfig WHERE company=2 AND `key` IN ('WECHAT_WXAPI_PATH_STR','WECHAT_APPID_1','WECHAT_SECRET_1')
--   AND scid IN (<步骤②插入的 scid>);  (communion war 对这三个键原本无依赖, 回滚仅影响 loginByWeChatCode)
--
-- 幂等性: 步骤②含 NOT EXISTS 守卫, 重复执行自动跳过; 若行已存在且需更新值, 用 ON DUPLICATE 写法(文件尾备注)。
--
-- 验证语句: 见文件尾; 应用侧验证 = Office 小程序点登录 → loginByWeChatCode.do 返回 authentication(T1-)。
-- ============================================================

-- ------------------------------------------------------------
-- 步骤①【主库 rm-2zex3w4837e422i8x】生成待执行语句(secret 完整值由主库带出, 不经手工抄写)
-- ------------------------------------------------------------
SELECT CONCAT(
  'INSERT INTO communion.systemconfig (company, `key`, value, createTime) VALUES (2, ''', `key`, ''', ''', value, ''', NOW()); -- 幂等守卫见步骤②'
) AS exec_on_communion_rds
FROM communion.systemconfig
WHERE company = 0 AND `key` IN ('WECHAT_WXAPI_PATH_STR', 'WECHAT_APPID_1_2', 'WECHAT_SECRET_1_2')
ORDER BY `key`;

-- 预期生成 3 行:
--   WECHAT_WXAPI_PATH_STR = https://api.weixin.qq.com/
--   WECHAT_APPID_1  = wx9471dad38eb2e886   (Office 小程序)
--   WECHAT_SECRET_1 = <WECHAT_SECRET_1_2 完整值>
-- 🔴 把生成的 INSERT 中键名改为不带后缀: WECHAT_APPID_1_2 → WECHAT_APPID_1, WECHAT_SECRET_1_2 → WECHAT_SECRET_1
--    (代码按 company=2 + 精确键查询; 只插入这 3 行, 其余 _1_1/_1_3.. 为其他小程序勿搬)

-- ------------------------------------------------------------
-- 步骤②【communion 专用库 172.16.2.212】执行(把步骤①生成语句按此幂等形态执行, 示例为结构模板)
-- ------------------------------------------------------------
-- INSERT INTO communion.systemconfig (company, `key`, value, createTime)
-- SELECT 2, 'WECHAT_WXAPI_PATH_STR', 'https://api.weixin.qq.com/', NOW()
-- WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE company=2 AND `key`='WECHAT_WXAPI_PATH_STR');
--
-- INSERT INTO communion.systemconfig (company, `key`, value, createTime)
-- SELECT 2, 'WECHAT_APPID_1', 'wx9471dad38eb2e886', NOW()
-- WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE company=2 AND `key`='WECHAT_APPID_1');
--
-- INSERT INTO communion.systemconfig (company, `key`, value, createTime)
-- SELECT 2, 'WECHAT_SECRET_1', '<步骤①带出的完整secret>', NOW()
-- WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE company=2 AND `key`='WECHAT_SECRET_1');
--
-- 如行已存在需覆盖值:
-- UPDATE communion.systemconfig SET value='<新值>' WHERE company=2 AND `key`='<对应键>';

-- ------------------------------------------------------------
-- 验证
-- ------------------------------------------------------------
-- 【communion 专用库】执行:
-- SELECT company, `key`, LEFT(value,24) FROM communion.systemconfig
--  WHERE company=2 AND `key` IN ('WECHAT_WXAPI_PATH_STR','WECHAT_APPID_1','WECHAT_SECRET_1');
-- 预期 3 行; WECHAT_APPID_1 值=wx9471dad38eb2e886。
--
-- 应用侧: Office 小程序点登录 → https://service-erp.fanglin.vip/communion/loginByWeChatCode.do
-- 预期返回 {"errorCode":0, "authentication":"T1-..."}; 未绑定新用户返回 910140 引导首页绑定。
