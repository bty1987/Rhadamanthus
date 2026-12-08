-- ============================================================================
-- 107_fl00145_pwd_reset.sql
-- ============================================================================
-- 用途: FL-00145 单账号重置密码 + isLogin 登录授权(2026-12-08 用户点名, 照 88/106 号家法)——
--       独立 14 位密码 + 独立 16 字节盐, pwdalgo=1 =
--       PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64大写。
--
-- 哈希验证: 本组哈希已过独立复核(exports/pwd_reset_106 生成脚本自验 verify=True, 同算法口径)。
--
-- 明文密码: 仅线下交付(桌面: FL-00145密码20261208.txt), 不落仓库。
--
-- ⚠️ 存在性未实勘(本机 DNS 断): FL-00479 同族工号形态, 但该账号现值(uid/在职/角色)未核;
--   执行后看段4: 查无此行 = 工号不在库, 回报核拼写; UPDATE 影响 0 行同理。
--
-- 幂等性: 可重跑(同值覆盖); 回滚方式: 段3(按 bak 恢复五列原值)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_fl00145_20261208_107 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE userId = 'FL-00145';

-- ---------- 段2: 重置密码 + isLogin 授权 ----------
UPDATE communion.user
SET password = 'C8F154BF95D8DC8631126A35778DEDDC37DC48D1A0C3167904F54493AB0B1E18',
    pwdsalt  = 'C59E261FCCD03F555B3209F646FD9C59',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE userId = 'FL-00145';

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user u, communion.bak_user_pwd_fl00145_20261208_107 b
-- SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo,
--     u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
-- WHERE u.uid=b.uid;

-- ---------- 段4: 验证 ----------
-- SELECT uid, userId, loginId, currentName, pwdalgo, pwdreset, pwdexpire, isLogin, status
-- FROM communion.user WHERE userId = 'FL-00145';
-- 期望: pwdalgo=1 / pwdreset=0 / isLogin=1 / status=在职;
-- 登录实测: 新密码明文登录成功即闭环
