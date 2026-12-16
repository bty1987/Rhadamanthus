-- 用途: 活动物品(information.activityitem)增加启用状态, 禁用后业务侧选品不可见/申领发放拒绝/抽奖不参与(管理侧全量可见可操作)
-- 前置: 无(只加列; 存量行默认0启用, 上线零行为变化)
-- 回滚: ALTER TABLE information.activityitem DROP COLUMN status;
-- 验证: SHOW COLUMNS FROM information.activityitem LIKE 'status';  期望 status smallint NOT NULL DEFAULT 0
ALTER TABLE information.activityitem ADD COLUMN status smallint NOT NULL DEFAULT 0 COMMENT '启用状态: 0启用/1禁用(禁用=使用侧不可见不可用, 管理侧可见可恢复; 只挡新选品/申领/发放, 不影响已发放记录)';
