-- 用途: 双人海外玩翻天补发03号遗漏的6个aid(3598未央方林/3602成都爱林/3604青岛方林/3605青岛爱林/3608安庆方林整装/3613北京方林)——03生成时批次漏拉, 113单207张
-- 口径: 与03/05完全一致(应然规则+收款即计+外销落款), 基于生成时点生产数据; 每券=2条INSERT
-- 前置: 02已执行; 回滚: 按daiId回退或UPDATE state=1

-- ===== 未央方林装饰 (aid=3598, 每满30000元赠1张) =====

-- 2510060180 应得1 已发0 欠1 (主材净额59892元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2510060180', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额59892元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2512240167 应得2 已发1 欠1 (主材净额69000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2512240167', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额69000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2512270081 应得4 已发2 欠2 (主材净额121808元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2512270081', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额121808元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2512270081', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额121808元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2601150025 应得2 已发1 欠1 (主材净额82600元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2601150025', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额82600元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2603020169 应得1 已发0 欠1 (主材净额34530元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2603020169', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额34530元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2603220199 应得4 已发2 欠2 (主材净额139718元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2603220199', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额139718元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2603220199', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额139718元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2603280365 应得1 已发0 欠1 (主材净额48962元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2603280365', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额48962元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2603280472 应得1 已发0 欠1 (主材净额31762元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2603280472', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额31762元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2604130138 应得1 已发0 欠1 (主材净额33000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2604130138', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额33000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2604190070 应得1 已发0 欠1 (主材净额43470元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2604190070', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额43470元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605070092 应得1 已发0 欠1 (主材净额48270元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2605070092', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额48270元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605160639 应得1 已发0 欠1 (主材净额34185元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2605160639', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额34185元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605210093 应得1 已发0 欠1 (主材净额47062元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2605210093', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额47062元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605220263 应得2 已发0 欠2 (主材净额64431元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2605220263', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额64431元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2605220263', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额64431元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605280043 应得3 已发2 欠1 (主材净额118426元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2605280043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额118426元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606020040 应得6 已发3 欠3 (主材净额187148元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606020040', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额187148元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606020040', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额187148元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606020040', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额187148元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606060640 应得1 已发0 欠1 (主材净额41140元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606060640', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额41140元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606190071 应得1 已发0 欠1 (主材净额39104元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606190071', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额39104元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606210221 应得7 已发3 欠4 (主材净额228910元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606210221', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额228910元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606210221', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额228910元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606210221', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额228910元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606210221', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额228910元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606210466 应得1 已发0 欠1 (主材净额57606元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606210466', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额57606元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606280681 应得1 已发0 欠1 (主材净额50000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2606280681', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2607290130 应得1 已发0 欠1 (主材净额40000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2607290130', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额40000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608070062 应得3 已发0 欠3 (主材净额105000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608070062', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额105000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608070062', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额105000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608070062', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额105000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608080343 应得4 已发2 欠2 (主材净额135000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608080343', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额135000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608080343', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额135000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608130139 应得1 已发0 欠1 (主材净额50000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608130139', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608200117 应得1 已发0 欠1 (主材净额57000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608200117', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额57000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608220508 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2608220508', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609120654 应得9 已发5 欠4 (主材净额282000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2609120654', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额282000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2609120654', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额282000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2609120654', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额282000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2609120654', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额282000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609220162 应得5 已发3 欠2 (主材净额148600元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2609220162', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额148600元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2609220162', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额148600元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610020131 应得5 已发2 欠3 (主材净额155000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610020131', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额155000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610020131', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额155000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610020131', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额155000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610050404 应得1 已发0 欠1 (主材净额45342元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610050404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额45342元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610090253 应得5 已发0 欠5 (主材净额130000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610090253', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额130000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610090253', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额130000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610090253', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额130000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610090253', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额130000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610090253', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额130000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610110668 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610110668', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610240537 应得2 已发1 欠1 (主材净额85918元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610240537', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额85918元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610310345 应得1 已发0 欠1 (主材净额50000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2610310345', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611010096 应得7 已发4 欠3 (主材净额208300元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611010096', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额208300元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611010096', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额208300元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611010096', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额208300元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611080214 应得6 已发4 欠2 (主材净额171000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611080214', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额171000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611080214', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额171000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611110053 应得9 已发5 欠4 (主材净额250000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611110053', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额250000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611110053', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额250000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611110053', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额250000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611110053', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额250000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611110305 应得5 已发2 欠3 (主材净额120250元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611110305', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额120250元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611110305', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额120250元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611110305', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额120250元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611180185 应得3 已发1 欠2 (主材净额77500元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180185', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额77500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180185', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额77500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611180404 应得12 已发4 欠8 (主材净额330000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2611180404', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额330000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2612050703 应得7 已发6 欠1 (主材净额200000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612050703', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额200000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2612150014 应得13 已发6 欠7 (主材净额380000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612150014', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额380000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612150014', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额380000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612150014', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额380000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612150014', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额380000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612150014', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额380000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612150014', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额380000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3598, '2612150014', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额380000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3598, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- ===== 成都爱林装饰 (aid=3602, 每满20000元赠1张) =====

-- 2604030151 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2604030151', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2604290127 应得3 已发1 欠2 (主材净额68000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2604290127', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额68000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2604290127', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额68000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605190130 应得3 已发2 欠1 (主材净额78960元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2605190130', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额78960元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2607150046 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2607150046', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2607190399 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2607190399', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608120027 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2608120027', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608140028 应得1 已发0 欠1 (主材净额21200元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2608140028', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额21200元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608160552 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2608160552', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608180191 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2608180191', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608270193 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2608270193', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608290214 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2608290214', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609100322 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2609100322', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609130572 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2609130572', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609170334 应得2 已发1 欠1 (主材净额27264元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2609170334', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额27264元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609190314 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2609190314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610030099 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2610030099', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611030126 应得2 已发1 欠1 (主材净额20000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2611030126', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611080454 应得2 已发1 欠1 (主材净额20000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2611080454', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额20000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611100146 应得3 已发2 欠1 (主材净额40000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3602, '2611100146', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额40000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3602, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- ===== 青岛方林装饰 (aid=3604, 每满30000元赠1张) =====

-- 2603280478 应得10 已发7 欠3 (主材净额310050元 外销48500元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2603280478', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额310050元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2603280478', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额310050元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2603280478', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额310050元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2604050071 应得2 已发1 欠1 (主材净额82800元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2604050071', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额82800元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2604110177 应得5 已发3 欠2 (主材净额169324元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2604110177', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额169324元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2604110177', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额169324元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605220256 应得3 已发2 欠1 (主材净额107400元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2605220256', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额107400元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609070043 应得11 已发4 欠7 (主材净额354396元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609070043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额354396元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609070043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额354396元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609070043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额354396元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609070043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额354396元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609070043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额354396元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609070043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额354396元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609070043', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额354396元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609120100 应得3 已发2 欠1 (主材净额119500元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609120100', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额119500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609160221 应得4 已发3 欠1 (主材净额145000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2609160221', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额145000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610140195 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2610140195', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611150135 应得2 已发1 欠1 (主材净额30000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2611150135', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额30000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2612180236 应得4 已发2 欠2 (主材净额100000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2612180236', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额100000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2612180236', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额100000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2612190385 应得4 已发3 欠1 (主材净额90000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3604, '2612190385', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额90000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3604, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- ===== 青岛爱林装饰 (aid=3605, 每满20000元赠1张) =====

-- 2603280094 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2603280094', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2604230272 应得1 已发0 欠1 (主材净额27000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2604230272', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额27000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606280124 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2606280124', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2607310121 应得2 已发1 欠1 (主材净额28760元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2607310121', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额28760元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609110282 应得3 已发1 欠2 (主材净额40000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2609110282', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额40000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2609110282', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额40000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609280044 应得6 已发2 欠4 (主材净额120000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2609280044', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2609280044', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2609280044', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2609280044', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610070516 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2610070516', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2612100337 应得3 已发2 欠1 (主材净额45500元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3605, '2612100337', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额45500元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3605, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- ===== 安庆方林整装 (aid=3608, 每满20000元赠1张) =====

-- 2604300389 应得1 已发0 欠1 (主材净额0元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2604300389', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；活动期内主材预存净额0元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2605220248 应得2 已发1 欠1 (主材净额50000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2605220248', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606100179 应得1 已发0 欠1 (主材净额21570元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2606100179', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额21570元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606250239 应得2 已发1 欠1 (主材净额44736元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2606250239', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额44736元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2606250268 应得5 已发3 欠2 (主材净额108800元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2606250268', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额108800元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2606250268', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满20000元赠1张；活动期内主材预存净额108800元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609260288 应得3 已发2 欠1 (主材净额40000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2609260288', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额40000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611070178 应得3 已发2 欠1 (主材净额50000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2611070178', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611130229 应得3 已发2 欠1 (主材净额50000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2611130229', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611220193 应得3 已发2 欠1 (主材净额50000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2611220193', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2612050466 应得3 已发2 欠1 (主材净额50000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2612050466', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额50000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2612120348 应得4 已发2 欠2 (主材净额60000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2612120348', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额60000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3608, '2612120348', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满20000元赠1张；活动期内主材预存净额60000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3608, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- ===== 北京方林装饰 (aid=3613, 每满30000元赠1张) =====

-- 2608040060 应得4 已发1 欠3 (主材净额127921元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608040060', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额127921元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608040060', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额127921元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608040060', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额127921元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608050012 应得6 已发2 欠4 (主材净额190766元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608050012', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额190766元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608050012', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额190766元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608050012', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额190766元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608050012', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额190766元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608060148 应得3 已发2 欠1 (主材净额92000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608060148', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额92000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608130011 应得3 已发1 欠2 (主材净额100000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608130011', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额100000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608130011', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额100000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608130128 应得4 已发2 欠2 (主材净额133823元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608130128', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额133823元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608130128', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额133823元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608200220 应得2 已发0 欠2 (主材净额66254元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608200220', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额66254元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608200220', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额66254元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608230165 应得2 已发0 欠2 (主材净额80774元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608230165', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额80774元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608230165', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额80774元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608230458 应得11 已发6 欠5 (主材净额342000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608230458', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额342000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608230458', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额342000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608230458', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额342000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608230458', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额342000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608230458', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额342000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2608280280 应得4 已发2 欠2 (主材净额131348元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608280280', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额131348元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2608280280', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额131348元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609190618 应得7 已发3 欠4 (主材净额219489元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2609190618', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额219489元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2609190618', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额219489元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2609190618', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额219489元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2609190618', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额219489元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609200046 应得1 已发0 欠1 (主材净额54784元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2609200046', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额54784元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2609270275 应得2 已发0 欠2 (主材净额80000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2609270275', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额80000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2609270275', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额80000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610050433 应得2 已发1 欠1 (主材净额75319元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610050433', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额75319元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610070433 应得4 已发2 欠2 (主材净额126000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610070433', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额126000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610070433', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额126000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610090145 应得2 已发1 欠1 (主材净额74000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610090145', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额74000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610170080 应得3 已发2 欠1 (主材净额116700元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610170080', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额116700元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610260156 应得2 已发1 欠1 (主材净额36000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610260156', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额36000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610300314 应得14 已发7 欠7 (主材净额400000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610300314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610300314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610300314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610300314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610300314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610300314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610300314', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610310155 应得11 已发7 欠4 (主材净额300000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310155', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额300000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310155', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额300000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310155', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额300000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310155', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额300000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2610310567 应得9 已发3 欠6 (主材净额245200元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310567', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额245200元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310567', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额245200元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310567', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额245200元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310567', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额245200元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310567', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额245200元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2610310567', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额245200元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 2611030108 应得4 已发2 欠2 (主材净额100700元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2611030108', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额100700元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3613, '2611030108', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额100700元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3613, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');

-- 券号回填(05号3张遗漏+本文件全部)
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE type = 20 AND no IS NULL AND cuid = 34 AND createTime >= '2026-12-30';

-- ===== 西安方林装饰 (aid=3589) 白天新收款漂移增补 =====
-- 2612280097 应得5 已发1 欠4 (主材净额120000元 外销0元 签单是)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3589, '2612280097', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3589, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3589, '2612280097', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3589, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3589, '2612280097', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3589, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3589, '2612280097', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：签约赠1张；预存主材款每满30000元赠1张；活动期内主材预存净额120000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3589, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
