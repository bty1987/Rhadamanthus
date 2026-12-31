-- 用途: 大连方林(aid=3582)type=1新规则补券终清——12号(23张)后经完整无边界清单复核, 追加42单42张(含2611140011及尾部预签单, 此前拉取截断遗漏)
-- 口径: type=1每满2万+窗内签约赠1+窗内确认净额(status 1,2); 🔴勿重复执行(轨迹重复); 回滚: 按daiId回UPDATE state=0并删轨迹

-- 2603070650 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2603070650', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2603070650' AND type = 20 AND no IS NULL;

-- 2604300220 (type=1, 确认净额47000元, 签单窗外) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2604300220', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额47000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2604300220' AND type = 20 AND no IS NULL;

-- 2605050371 (type=1, 确认净额23000元, 签单窗外) 应得1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2605050371', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额23000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2605050371' AND type = 20 AND no IS NULL;

-- 2605080041 (type=1, 确认净额24600元, 签单窗外) 应得1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2605080041', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额24600元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2605080041' AND type = 20 AND no IS NULL;

-- 2609150299 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2609150299', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609150299' AND type = 20 AND no IS NULL;

-- 2609180304 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2609180304', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609180304' AND type = 20 AND no IS NULL;

-- 2609220234 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2609220234', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609220234' AND type = 20 AND no IS NULL;

-- 2609250019 (type=1, 确认净额20000元, 签单窗外) 应得1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2609250019', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609250019' AND type = 20 AND no IS NULL;

-- 2609290052 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2609290052', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609290052' AND type = 20 AND no IS NULL;

-- 2610010286 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610010286', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610010286' AND type = 20 AND no IS NULL;

-- 2610020101 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610020101', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610020101' AND type = 20 AND no IS NULL;

-- 2610060013 (type=1, 确认净额24985元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610060013', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额24985元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610060013' AND type = 20 AND no IS NULL;

-- 2610100318 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610100318', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610100318' AND type = 20 AND no IS NULL;

-- 2610140160 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610140160', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610140160' AND type = 20 AND no IS NULL;

-- 2610160261 (type=1, 确认净额40500元, 签单窗内) 应得3 已发2 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610160261', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额40500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610160261' AND type = 20 AND no IS NULL;

-- 2610240074 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610240074', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610240074' AND type = 20 AND no IS NULL;

-- 2610240544 (type=1, 确认净额25773元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2610240544', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额25773元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2610240544' AND type = 20 AND no IS NULL;

-- 2611030025 (type=1, 确认净额21000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611030025', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额21000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611030025' AND type = 20 AND no IS NULL;

-- 2611030048 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611030048', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611030048' AND type = 20 AND no IS NULL;

-- 2611070548 (type=1, 确认净额42800元, 签单窗内) 应得3 已发2 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611070548', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额42800元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611070548' AND type = 20 AND no IS NULL;

-- 2611090153 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611090153', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611090153' AND type = 20 AND no IS NULL;

-- 2611120116 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611120116', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611120116' AND type = 20 AND no IS NULL;

-- 2611140011 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611140011', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611140011' AND type = 20 AND no IS NULL;

-- 2611150374 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611150374', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611150374' AND type = 20 AND no IS NULL;

-- 2611160066 (type=1, 确认净额24000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611160066', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额24000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611160066' AND type = 20 AND no IS NULL;

-- 2611220434 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611220434', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611220434' AND type = 20 AND no IS NULL;

-- 2611240007 (type=1, 确认净额40000元, 签单窗内) 应得3 已发2 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611240007', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额40000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611240007' AND type = 20 AND no IS NULL;

-- 2611280583 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611280583', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611280583' AND type = 20 AND no IS NULL;

-- 2611290335 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611290335', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611290335' AND type = 20 AND no IS NULL;

-- 2611290343 (type=1, 确认净额22000元, 签单窗外) 应得1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2611290343', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额22000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2611290343' AND type = 20 AND no IS NULL;

-- 2612050252 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612050252', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612050252' AND type = 20 AND no IS NULL;

-- 2612060288 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612060288', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612060288' AND type = 20 AND no IS NULL;

-- 2612110140 (type=1, 确认净额22000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612110140', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额22000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612110140' AND type = 20 AND no IS NULL;

-- 2612110171 (type=1, 确认净额41000元, 签单窗内) 应得3 已发2 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612110171', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额41000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612110171' AND type = 20 AND no IS NULL;

-- 2612180292 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612180292', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612180292' AND type = 20 AND no IS NULL;

-- 2612190176 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612190176', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612190176' AND type = 20 AND no IS NULL;

-- 2612240080 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612240080', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612240080' AND type = 20 AND no IS NULL;

-- 2612250304 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612250304', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612250304' AND type = 20 AND no IS NULL;

-- 2612280045 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612280045', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612280045' AND type = 20 AND no IS NULL;

-- 2612290031 (type=1, 确认净额25000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612290031', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额25000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612290031' AND type = 20 AND no IS NULL;

-- 2612310241 (type=1, 确认净额20000元, 签单窗内) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612310241', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612310241' AND type = 20 AND no IS NULL;

-- 2612310300 (type=1, 确认净额41000元, 签单窗外) 应得2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2612310300', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额41000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2612310300' AND type = 20 AND no IS NULL;