-- ============================================================
-- 用途: 驻店人员池分离——职务92(驻店导购)人员 user.type 统一置 4(驻店人员)
--       配套 b36287219: brand4right 品牌权限人员列表改走 pageInstorer(按 type=4 驻店池过滤), 不执行则这些人员从品牌权限页消失
-- 执行前置条件: 与本次 war(brand4right.js) 同窗上线
-- 回滚方式: 执行前先记录原值 —— SELECT uid, type FROM communion.user WHERE did = 92;  按记录逐条恢复 type
-- 验证语句: SELECT COUNT(*) FROM communion.user WHERE did = 92 AND type <> 4;  -- 应为 0
-- ============================================================

-- 0. 执行前核对: 职务92是否为驻店导购、涉及人数(提交说明称15人); 并留存原值供回滚
SELECT d.did, d.name, COUNT(*) AS cnt FROM communion.user u JOIN communion.duty d ON d.did = u.did WHERE u.did = 92 GROUP BY d.did, d.name;
SELECT uid, userId, currentName, type FROM communion.user WHERE did = 92;

-- 1. 驻店人员类型置 4
UPDATE communion.user SET type = 4 WHERE did = 92;
