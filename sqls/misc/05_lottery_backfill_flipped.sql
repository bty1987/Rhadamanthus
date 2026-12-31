-- 用途: 双人海外玩翻天白天新收款后由超发翻转为欠发的单, 增量补券(03号未含, 03基于早间快照)
-- 口径: 与03完全一致(应然规则+收款即计+外销落款); 每券=2条INSERT
-- 前置: 02号已执行; 回滚: 按daiId区间回退或UPDATE state=1

-- ===== 武汉方林装饰 (aid=3556) =====

-- 2610060135 应得13 已发10 欠3 (主材净额400000元 外销0元 签单否)
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3556, '2610060135', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3556, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3556, '2610060135', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3556, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
INSERT INTO decoration.decorationactivityitem (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime) VALUES (3556, '2610060135', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额400000元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`) VALUES (3556, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
