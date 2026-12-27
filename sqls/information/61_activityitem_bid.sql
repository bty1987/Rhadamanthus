-- 用途: 活动物品(information.activityitem)增加关联品牌, 限量券(type=30)配置后, 销售收款用券时校验销售单品牌一致
-- 前置: 无(只加列, 存量NULL=不限品牌, 零行为变化); 须先于jar执行, 否则活动物品查询报错
-- 回滚: ALTER TABLE information.activityitem DROP COLUMN bid;
-- 验证: SHOW COLUMNS FROM information.activityitem LIKE 'bid';  期望 bid int NULL
ALTER TABLE information.activityitem ADD COLUMN bid int(11) NULL DEFAULT NULL COMMENT '关联品牌(communion.brand.bid, 限量券type=30用): 空=不限品牌, 有值=销售收款用券时销售单品牌必须一致';
