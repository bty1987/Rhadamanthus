-- 用途: 手动补券三单(业务确认发放): 2609270319×8 / 2606220146×7 / 2509270143×1, 合计16张, 均为沈阳方林(aid=3582)
-- 性质: 业务裁量手动发放(机械口径应得0/1), content不带规则段(引擎回收判定中为孤儿优先级, 未来引擎触发有被回收风险, 知悉)
-- 🔴勿重复执行; 回滚: 按daiId回UPDATE state=0并删对应轨迹

-- 2609270319 手动补发8张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2609270319', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2609270319' AND type = 20 AND no IS NULL;

-- 2606220146 手动补发7张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2606220146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2606220146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2606220146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2606220146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2606220146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2606220146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2606220146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2606220146' AND type = 20 AND no IS NULL;

-- 2509270143 手动补发1张
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3552, '2509270143', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：手动补发', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3552, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券手动发放');
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE orderId = '2509270143' AND type = 20 AND no IS NULL;