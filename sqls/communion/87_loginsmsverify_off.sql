-- ============================================================================
-- 87_loginsmsverify_off.sql
-- ============================================================================
-- 用途: 关闭办公小程序登录短信二验, 直接用户名密码登录
--       现值 loginSmsVerify='office'(UA含MicroMessenger=小程序固定二验, 78号段4所插) → 'off'
--
-- 代码依据: LoginAction.requireSmsVerify (src/com/fanglin/common/action/LoginAction.java:448)
--       每次doLogin实时查 communion.systemconfig(company=0), 改库即时生效无需重启;
--       Office小程序前端(v1/v2 index.js)按doLogin响应的smsVerify标志驱动跳验证码页,
--       off后smsVerify=false直接进首页 → 零前端改动、零发版。
--
-- 影响面: 仅小程序端(office档只命中MicroMessenger UA); PC端office档本就不二验, off后无变化;
--       mobile档亦被关闭(当前未启用, 无实际影响); 未绑定手机号的账号本来就被跳过(warn日志)。
--
-- 🔴 安全代价(拍板知悉): 回退12-06上线的防撞库二验, 小程序端登录防线剩=密码+图形验证码+IP失败限速
--       (110001-110003计数锁定); 12-06/12-07结算账号哈希重放撞库活跃, 关闭后撞库所得密码可直接登小程序。
--
-- 前置条件: 78号段4已执行(键存在, 现值office)
-- 幂等性:   值级守卫(仅现值=office才改), 重复执行第二遍0行
-- 回滚方式: 段3(UPDATE回'office', 同样即时生效无需重启)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 备份(值级快照) ----------
CREATE TABLE IF NOT EXISTS bak_systemconfig_loginsmsverify_20261207_87 AS
SELECT *
FROM communion.systemconfig
WHERE `key` = 'loginSmsVerify';

-- ---------- 段2: 关闭二验(office → off) ----------
UPDATE communion.systemconfig
SET value = 'off',
    `comment` = '登录短信二验策略: off/mobile/all/office(小程序端固定二验); 2026-12-07 用户拍板关闭小程序二验(原office, 恢复=回写office)'
WHERE `key` = 'loginSmsVerify'
  AND company = 0
  AND value = 'office';

-- ---------- 段3: 回滚(重新开启小程序二验, 仅需要时执行) ----------
-- UPDATE communion.systemconfig
-- SET value = 'office'
-- WHERE `key` = 'loginSmsVerify'
--   AND company = 0;

-- ---------- 段4: 验证 ----------
-- SELECT `key`, value, company, `comment` FROM communion.systemconfig WHERE `key` = 'loginSmsVerify';
-- 期望: value='off'; 小程序实测密码登录不弹验证码页直接进首页
