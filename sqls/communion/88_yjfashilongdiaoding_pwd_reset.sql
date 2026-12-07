-- ============================================================================
-- 88_yjfashilongdiaoding_pwd_reset.sql
-- ============================================================================
-- 用途: 结算账号 yjfashilongdiaoding 单账号重置密码 + isLogin 登录授权(用户 2026-12-07 拍板)
--       照 77/80/82/83 号家法: 独立 14 位密码 + 独立 16 字节盐, pwdalgo=1,
--       存储 = PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64大写
--
-- 哈希验证: 本组哈希已过独立 Java 复核(exports/yj_reset_pwd/VerifyPwd.java, 与线上 PasswordHasher 同算法):
--       verify(明文)=true / verify(前端MD5形态)=true / verify(错误密码)=false / checkStrength=true
--
-- 🔴 与 83 号批次覆盖关系: 该账号前缀 yj* 在 83 号第四批 208 账号名单范围内(83 号待执行),
--       83 号段2 UPDATE 为无条件覆盖(静态名单无 algo 守卫)——
--       ① 若 83 号后执行: 会把本账号密码再覆盖为 83 清单值, 本批交付密码失效!
--          → 请确保本 88 号在 83 号之后执行, 或执行 83 号前将 yjfashilongdiaoding 从其清单剔除;
--       ② 若 88 号后执行: 以本批密码为准, 无冲突(两次 bak 独立可回滚)。
--
-- 明文密码: 仅线下交付管理员(见会话汇报), 不落仓库明文。
--
-- 前置条件: 73号DDL + 密码加固 jar(common/personel)已部署(旧 jar 不识别 algo=1 行)
-- 账号实勘: ⚠️ 落盘时本机 DNS 断(q.py 只读副本不可达), 账号现值(uid/isLogin/pwdalgo)未实勘;
--           若段2 执行报 0 行受影响 = loginId 库中不存在, 请核对拼写后回报重出。
-- 幂等性:   bak 表 IF NOT EXISTS; UPDATE 为值幂等可重跑
-- 回滚方式: 段3(按 bak 恢复五列原值)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_yjfashilongdiaoding_20261207_88 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId = 'yjfashilongdiaoding';

-- ---------- 段2: 重置密码 + isLogin 授权 ----------
UPDATE communion.user
SET password = 'B37D3396B515355ABE38FE7F73F03BCD5956D735A00BBDBF47FD71CFFD4FA441',
    pwdsalt  = '570D7D09D834525B216C67A30506B361',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjfashilongdiaoding';

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user u, communion.bak_user_pwd_yjfashilongdiaoding_20261207_88 b
-- SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo,
--     u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
-- WHERE u.uid=b.uid;

-- ---------- 段4: 验证 ----------
-- SELECT uid, userId, loginId, pwdalgo, pwdreset, pwdexpire, isLogin
-- FROM communion.user WHERE loginId = 'yjfashilongdiaoding';
-- 期望: pwdalgo=1 / pwdreset=0 / pwdexpire=NULL / isLogin=1;
-- 登录实测: 该密码明文登录(PC结算入口或小程序), 前端提交MD5形态可过 PasswordHasher.verify
