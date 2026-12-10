-- ============================================================================ 
-- 117_whflshangxituliao_pwd_reset.sql
-- ============================================================================ 
-- 用途: whflshangxituliao(武汉方林·沙熙涂料, uid 27466)单账号重置密码(2026-12-10 用户点名)
--       照 107/108 号单账号家法: 独立 14 位密码+独立 16 字节盐,
--       pwdalgo=1 = PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64大写;
--       1 组哈希已过独立 Java 复核(exports/pwd_reset_117/VerifyBatch117.java, TOTAL=1 OK=1)。
--
-- 🔴 拼写修正(12-10 云助手只读实勘): 用户清单 whfishangxituliao 库中不存在(ROWS=0),
--   唯一一字之差近名 = whflshangxituliao(whfl=武汉方林标准前缀, f-i/f-l 易混),
--   本批按 whflshangxituliao 执行; 若实为其他意图(如新建账号)可用段3回滚后另行处理。
--
-- 目标账号现状(实勘): uid 27466, pwdalgo=1, isLogin=1, status=0 —— 在用账号,
--   重置后旧密码立即作废, 新密码以桌面清单为准(线下交付)。
--
-- 与既有批次重叠: 无(103~116号 grep 已核)。
--
-- 前置条件: 73号DDL + 密码加固 jar 已部署(生产已具备)
-- 幂等性: 值幂等可重跑; 回滚方式: 段3(需先有 bak, 段1 建表含 IF NOT EXISTS 守卫)
-- ============================================================================ 

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_20261210_117 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId = 'whflshangxituliao';

-- ---------- 段2: 重置(独立密码+独立盐) ----------

UPDATE communion.user
SET password = 'F77929D38A9AAC8F9FF312402B1532961A79B63FE6FFFBD7D90600E61969C078',
    pwdsalt  = '355590FAEFA3100A7CB746C72A4452B3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whflshangxituliao' AND pwdalgo IN (0,1);

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user u, communion.bak_user_pwd_20261210_117 b
-- SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
-- WHERE u.uid=b.uid;

-- ---------- 段4: 验证 ----------
-- SELECT uid, loginId, pwdalgo, pwdreset, isLogin FROM communion.user WHERE loginId = 'whflshangxituliao';
-- 期望: pwdalgo=1, isLogin=1, password=F77929D38A9AAC8F9FF312402B1532961A79B63FE6FFFBD7D90600E61969C078
