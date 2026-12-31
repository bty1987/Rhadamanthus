-- 用途: 双人海外玩翻天每满门槛按品牌拍板修正(方林/屿林3万, 恩林/爱林2万, 1918别墅6万), 只动ruleType=2启用行, 仅16家真实错配
-- 前置: 无; 回滚: 按行尾注释原值回UPDATE; 验证: SELECT aid,perAmount FROM information.activityrule WHERE ruleType=2 AND status=0
UPDATE information.activityrule SET perAmount = 60000000 WHERE aid = 3553 AND ruleType = 2 AND status = 0; -- 沈阳1918装饰 3万 -> 6万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3557 AND ruleType = 2 AND status = 0; -- 沈阳恩林房翻新 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3558 AND ruleType = 2 AND status = 0; -- 沈阳爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3566 AND ruleType = 2 AND status = 0; -- 盘锦爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3567 AND ruleType = 2 AND status = 0; -- 本溪爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3568 AND ruleType = 2 AND status = 0; -- 葫芦岛爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3569 AND ruleType = 2 AND status = 0; -- 丹东爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3570 AND ruleType = 2 AND status = 0; -- 朝阳爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 60000000 WHERE aid = 3583 AND ruleType = 2 AND status = 0; -- 大连1918装饰 3万 -> 6万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3585 AND ruleType = 2 AND status = 0; -- 鞍山爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3592 AND ruleType = 2 AND status = 0; -- 沈阳方林整装 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3594 AND ruleType = 2 AND status = 0; -- 沈北爱林装饰 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3608 AND ruleType = 2 AND status = 0; -- 安庆方林整装 3万 -> 2万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3614 AND ruleType = 2 AND status = 0; -- 北京方林整装 3万 -> 2万
UPDATE information.activityrule SET perAmount = 60000000 WHERE aid = 3615 AND ruleType = 2 AND status = 0; -- 北京方林大宅 3万 -> 6万
UPDATE information.activityrule SET perAmount = 20000000 WHERE aid = 3620 AND ruleType = 2 AND status = 0; -- 上海方林整装 3万 -> 2万
