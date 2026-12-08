-- =====================================================================
-- 96号: 外网账号(en extranet>0)isLogin 登录授权批量补齐——设计师/业务员系角色除外
-- =====================================================================
-- 用途:
--   口径(用户给定, 生产实测 2026-12-08): status=0 在职 + extranet>0 外网账号 + type=0 自然人
--   + password != '35FD596186101F2733C1DD2DD6FBFC6C'(排除特定历史口令)
--   + 排除设计师/业务员系 19 个角色(rid: 14,60,62,64,96,144,145,159,162,167,188,193,225,375,390,423,425,430,431
--     = 业务员/设计师/设计经理/设计总监全族含通用/分公司/分配客源变体, 业务系仅业务员一个角色);
--   - 命中 977 账号, 其中 976 个 isLogin=0 待授权, 1 个已 isLogin=1(段2 守卫跳过);
--   - 仅改 isLogin, 不动密码(与94/95号一号一密批正交, 不冲突);
--   - 清单: exports/extranet_islogin_96/list96.tsv(977行, loginId|uid|userId|姓名|roleId|isLogin)。
--
-- 角色分布概要: rid=104 主导(498), 其余散布 110+ 角色(明细见清单)。
--
-- 前置条件: 无(纯 UPDATE 即时生效无需重启)。
-- 幂等性: bak 表 IF NOT EXISTS 守卫; UPDATE 带 isLogin=0 守卫可重跑。
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_islogin_extranet_20261208_96 b
--   SET u.isLogin=b.isLogin
--   WHERE u.uid=b.uid;
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE status=0 AND extranet>0 AND type=0
--     AND password != '35FD596186101F2733C1DD2DD6FBFC6C'
--     AND roleId NOT IN (14,60,62,64,96,144,145,159,162,167,188,193,225,375,390,423,425,430,431)
--     AND isLogin=1;  -- 应=977
-- =====================================================================

-- ---------- 段1: 原值备份(同口径全量快照) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_islogin_extranet_20261208_96 AS
SELECT uid, userId, loginId, isLogin
FROM communion.user
WHERE status = 0 AND extranet > 0 AND type = 0
  AND password != '35FD596186101F2733C1DD2DD6FBFC6C'
  AND roleId NOT IN (14,60,62,64,96,144,145,159,162,167,188,193,225,375,390,423,425,430,431);

-- ---------- 段2: isLogin 0→1(同口径守卫, 已授权行零变化) ----------
UPDATE communion.user
SET isLogin = 1
WHERE status = 0 AND extranet > 0 AND type = 0
  AND password != '35FD596186101F2733C1DD2DD6FBFC6C'
  AND roleId NOT IN (14,60,62,64,96,144,145,159,162,167,188,193,225,375,390,423,425,430,431)
  AND isLogin = 0;

-- ---------- 段3: 验证 ----------
-- SELECT COUNT(*) FROM communion.bak_user_islogin_extranet_20261208_96;  -- 应=977
-- SELECT COUNT(*) FROM communion.user WHERE status=0 AND extranet>0 AND type=0
--   AND password != '35FD596186101F2733C1DD2DD6FBFC6C'
--   AND roleId NOT IN (14,60,62,64,96,144,145,159,162,167,188,193,225,375,390,423,425,430,431)
--   AND isLogin=1;  -- 应=977
