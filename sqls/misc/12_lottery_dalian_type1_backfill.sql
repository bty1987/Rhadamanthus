-- 用途: 大连方林(aid=3582)新规则补券——decoration.type=1 的单按每满2万发券(其余3万), 23单23张
-- 🔴注意: 线上引擎仍按3万计, 这23张content锚为2万段, 若这些单后续有新收款/提现触发引擎, 引擎会按3万口径将其判孤儿回收——开奖后须落码引擎type分档或与业务确认口径
-- 回滚: 按daiId回UPDATE state=0并删对应轨迹

-- 2312270108 (type=1, 确认净额46000元, 签单窗外) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2312270108', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额46000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2312270108' AND type = 20 AND no IS NULL;

-- 2603150242 (type=1, 确认净额61700元, 签单窗外) 应得(2万档)3 已发2 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2603150242', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额61700元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2603150242' AND type = 20 AND no IS NULL;

-- 2603180046 (type=1, 确认净额22000元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2603180046', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额22000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2603180046' AND type = 20 AND no IS NULL;

-- 2605240097 (type=1, 确认净额22812元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2605240097', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额22812元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2605240097' AND type = 20 AND no IS NULL;

-- 2605260115 (type=1, 确认净额25500元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2605260115', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额25500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2605260115' AND type = 20 AND no IS NULL;

-- 2605310694 (type=1, 确认净额20000元, 签单窗内) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2605310694', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2605310694' AND type = 20 AND no IS NULL;

-- 2606050131 (type=1, 确认净额56500元, 签单窗外) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606050131', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额56500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606050131' AND type = 20 AND no IS NULL;

-- 2606070661 (type=1, 确认净额20000元, 签单窗内) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606070661', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606070661' AND type = 20 AND no IS NULL;

-- 2606110274 (type=1, 确认净额24640元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606110274', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额24640元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606110274' AND type = 20 AND no IS NULL;

-- 2606130678 (type=1, 确认净额20000元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606130678', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606130678' AND type = 20 AND no IS NULL;

-- 2606150116 (type=1, 确认净额22365元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606150116', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额22365元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606150116' AND type = 20 AND no IS NULL;

-- 2606180379 (type=1, 确认净额24667元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606180379', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额24667元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606180379' AND type = 20 AND no IS NULL;

-- 2606180380 (type=1, 确认净额20950元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606180380', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额20950元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606180380' AND type = 20 AND no IS NULL;

-- 2606200479 (type=1, 确认净额29000元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606200479', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额29000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606200479' AND type = 20 AND no IS NULL;

-- 2606210105 (type=1, 确认净额26000元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2606210105', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额26000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606210105' AND type = 20 AND no IS NULL;

-- 2607020149 (type=1, 确认净额20000元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2607020149', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2607020149' AND type = 20 AND no IS NULL;

-- 2607240135 (type=1, 确认净额45000元, 签单窗外) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2607240135', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额45000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2607240135' AND type = 20 AND no IS NULL;

-- 2607240173 (type=1, 确认净额28800元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2607240173', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额28800元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2607240173' AND type = 20 AND no IS NULL;

-- 2607270050 (type=1, 确认净额20000元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2607270050', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2607270050' AND type = 20 AND no IS NULL;

-- 2607300201 (type=1, 确认净额20000元, 签单窗外) 应得(2万档)1 已发0 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2607300201', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2607300201' AND type = 20 AND no IS NULL;

-- 2608250103 (type=1, 确认净额24000元, 签单窗内) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2608250103', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额24000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2608250103' AND type = 20 AND no IS NULL;

-- 2609020161 (type=1, 确认净额23500元, 签单窗内) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2609020161', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额23500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609020161' AND type = 20 AND no IS NULL;

-- 2609060499 (type=1, 确认净额50000元, 签单窗外) 应得(2万档)2 已发1 补1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3582, '2609060499', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3582, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609060499' AND type = 20 AND no IS NULL;