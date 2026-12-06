-- 用途: 活动3263(2026工程, company=95)挂集团统一限量物品asid=13066(集团-舒达床垫)
--       对齐asid=13066既有44行口径: type=31限量申领/money=7999000厘(7999.000元)/窗口2026-12-05~2027-01-31/orderLimit=1
--       aiid自增不写; activity快照取activity表真实名'2026工程'
-- 前置: information.activity.aid=3263存在; information.awardstock.asid=13066存在(集团行单一库存池);
--       3263x13066组合不存在(实测count=0, 12-06); NOT EXISTS幂等守卫, 重复执行安全
-- 回滚: DELETE FROM `information`.`activityitem` WHERE `aid`=3263 AND `asid`=13066 AND `name`='集团-舒达床垫';
-- 验证: SELECT * FROM `information`.`activityitem` WHERE `aid`=3263 AND `asid`=13066;  -- 应1行

INSERT INTO `information`.`activityitem`
(`aid`, `asid`, `activity`, `name`, `type`, `money`, `integral`, `level`, `startTime`, `endTime`, `orderLimit`)
SELECT 3263, 13066, '2026工程', '集团-舒达床垫', 31, 7999000, 0, 0, '2026-12-05 00:00:00', '2027-01-31 23:59:59', 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `information`.`activityitem` WHERE `aid` = 3263 AND `asid` = 13066
);
