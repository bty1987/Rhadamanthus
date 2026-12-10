-- ============================================================================
-- 113_lnflmakeboluo_fanglin_pwd.sql
-- ============================================================================
-- 用途: lnflmakeboluo 账号配置临时密码 fanglin(与 FL-02570 同款三件套) + isLogin 启用
--       + pwdreset=1 强制改密——登录后走改密链设置自己的密码(2026-12-09 用户需求)。
--
-- 原理: FL-02570 当前可用 fanglin 登录 = 其 (password, pwdsalt, pwdalgo) 三件套配套
--       且 password = PBKDF2(MD5('fanglin'), pwdsalt)。密码哈希必须与盐配套验证,
--       只复制 password 不复制 pwdsalt/pwdalgo 会导致 verify 永远失败
--       (OC-00004/OC-02204 的 pwdsalt=NULL 孤儿哈希即前车之鉴)。
--       本文件用子查询从 FL-02570 行取三件套原值, 避免手抄误差。
--
-- ⚠️ 执行前预检(段0): 确认 FL-02570 三件套在位(尤其 pwdsalt 非空)且目标账号存在。
--
-- 前置条件: FL-02570 存在且 pwdsalt 非空
-- 幂等性: 可重跑(值固定, 重复执行结果一致)
-- 回滚方式: 段3(按 bak 恢复 password/pwdsalt/pwdalgo/islogin/pwdreset 五字段原值)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段0: 预检(必跑, 人工确认) ----------
-- ① 源账号三件套在位(pwdsalt 必须非空; password 应为 64 位 hex):
-- SELECT uid, userId, loginId, pwdalgo, password, pwdsalt, islogin, pwdreset
-- FROM communion.user WHERE userId = 'FL-02570';
-- ② 目标账号现状(应存在且 roleid=16, status=0):
-- SELECT uid, userId, loginId, roleid, status, pwdalgo, password, pwdsalt, islogin, pwdreset
-- FROM communion.user WHERE loginId = 'lnflmakeboluo';

-- ---------- 段1: 原值备份 ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_lnflmakeboluo_20261209_113 AS
SELECT *
FROM communion.user
WHERE loginId = 'lnflmakeboluo';

-- ---------- 段2: 三件套复制 + 启用 + 强制改密 ----------
UPDATE communion.user target,
       (
         SELECT password, pwdsalt, pwdalgo
         FROM communion.user
         WHERE userId = 'FL-02570'
       ) src
SET target.islogin  = 1,
    target.pwdreset = 1,
    target.password = src.password,
    target.pwdsalt  = src.pwdsalt,
    target.pwdalgo  = src.pwdalgo
WHERE target.loginId = 'lnflmakeboluo'
  AND target.roleid  = 16
  AND target.status  = 0;

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user t, communion.bak_user_lnflmakeboluo_20261209_113 b
-- SET t.password = b.password, t.pwdsalt = b.pwdsalt, t.pwdalgo = b.pwdalgo,
--     t.islogin = b.islogin, t.pwdreset = b.pwdreset
-- WHERE t.uid = b.uid;

-- ---------- 段4: 验证 ----------
-- 三件套应与 FL-02570 完全一致, islogin=1, pwdreset=1:
-- SELECT t.loginId, t.password = src.password AS pwd_ok,
--        t.pwdsalt  = src.pwdsalt  AS salt_ok,
--        t.pwdalgo  = src.pwdalgo  AS algo_ok,
--        t.islogin, t.pwdreset
-- FROM communion.user t
-- JOIN (SELECT password, pwdsalt, pwdalgo FROM communion.user WHERE userId = 'FL-02570') src
-- WHERE t.loginId = 'lnflmakeboluo';
-- 期望: pwd_ok/salt_ok/algo_ok 均=1, islogin=1, pwdreset=1
-- ============================================================================
-- 行为说明: 执行后 lnflmakeboluo 用 fanglin 登录 → 受限令牌(pwdreset=1, 仅放行改密
-- 白名单) → 界面引导修改密码 → 改密成功服务端全踢令牌 → 新密码重登(受限解除)。
-- 注意: password 与 FL-02570 相同意味着两账号临时同密, 属用户预期(都要强制改密,
-- 改完即各自独立); FL-02570 自身不受影响。
-- ============================================================================
