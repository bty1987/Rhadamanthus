-- =====================================================================
-- 44号: decorationactivityitem 加 aiid 列, 关联 information.activityitem.aiid
-- =====================================================================
-- 用途: 装修活动物品记录来源的活动物品配置(原仅有 aid 活动 + asid 奖品, 无法定位到配置行)
-- 前置: 🔴 先执行本 SQL 再部署 jar(decoration/approval/customer), 否则查询报 Unknown column
-- 口径: 可空。存量数据、本活动下无对应配置(部分抽奖券/积分商城)为 NULL;
--       不建外键: 活动物品配置可物理删除, 不影响已发放记录
-- 幂等: MySQL5.6 无 IF NOT EXISTS, 重复执行报 1060=列已存在, 跳过即可
-- 回滚(先回退 jar): ALTER TABLE decoration.decorationactivityitem DROP COLUMN aiid;
-- =====================================================================

ALTER TABLE decoration.decorationactivityitem
  ADD COLUMN aiid INT(11) NULL COMMENT '活动物品配置ID(information.activityitem.aiid)' AFTER aId,
  ADD INDEX idx_aiid (aiid);

-- ---------- 验证 ----------
SHOW COLUMNS FROM decoration.decorationactivityitem LIKE 'aiid';
