-- 用途: 大连方林(aid=3582)按新规则拆行——type=1 单专用每满2万行 + 原行转通用(3万)
-- 前置: 62号(atttype列)已执行; 回滚: DELETE 新增专用行(perAmount=20000000 AND atttype=1)
INSERT INTO information.activityrule (aid, ruleType, asid, perAmount, tickets, maxTickets, threshold, sort, status, atttype, createTime)
SELECT aid, ruleType, asid, 20000000, tickets, maxTickets, threshold, status, sort, 1, NOW()
FROM information.activityrule WHERE aid = 3582 AND ruleType = 2 AND status = 0;
