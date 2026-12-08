-- ============================================================================
-- 108_fl44414_pwd_reset.sql
-- ============================================================================
-- 用途: FL-44414 单账号重置密码 + isLogin 登录授权(2026-12-08 用户点名, 照 88/106/107 号家法)——
--       独立 14 位密码 + 独立 16 字节盐, pwdalgo=1 =
--       PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64大写。
--
-- 哈希验证: 生成脚本自验 verify=True(同算法口径)。
--
-- 明文密码: 仅线下交付(桌面: FL-44414密码20261208.txt), 不落仓库。
--
-- ⚠️ 存在性未实勘(本机 DNS 断): 执行后看段4: 查无此行 = 工号不在库, 回报核拼写。
--
-- 幂等性: 可重跑(同值覆盖); 回滚方式: 段3(按 bak 恢复五列原值)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_fl44414_20261208_108 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE userId = 'FL-44414';

-- ---------- 段2: 重置密码 + isLogin 授权 ----------
UPDATE communion.user
SET password = '5424F9195A406BA942D2AEBB692A2314094108A3BC214A8C26821B7803F3F397',
    pwdsalt  = 'E2A259AD9A8E5293FA16855B8575E424',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE userId = 'FL-44414';

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user u, communion.bak_user_pwd_fl44414_20261208_108 b
-- SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo,
--     u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
-- WHERE u.uid=b.uid;

-- ---------- 段4: 验证 ----------
-- SELECT uid, userId, loginId, currentName, pwdalgo, pwdreset, pwdexpire, isLogin, status
-- FROM communion.user WHERE userId = 'FL-44414';
-- 期望: pwdalgo=1 / pwdreset=0 / isLogin=1 / status=在职;
-- 登录实测: 新密码明文登录成功即闭环
