-- 用途: 大连方林(aid=3582)按新规则拆行——type=1 单专用每满2万行 + 原行保持通用(3万)
-- 前置: 62号(atttype列)已执行; 幂等: 语句1值级守卫, 语句2 NOT EXISTS, 可重复执行
-- 修正(2027-01-01): 原版 SELECT 的 sort/status 写反, 而种子每满行 sort=2, 专用行会落成 status=2(引擎只认0, 不生效);
--                   原版已执行的库由语句1修复, 未执行的库语句1影响0行
-- 验证: SELECT arId, atttype, perAmount, sort, status FROM information.activityrule WHERE aid = 3582 AND ruleType = 2;
--       期望: 通用行(atttype NULL, 30000000)与专用行(atttype 1, 20000000)各1行, status 均为0, sort 相同
-- 回滚: DELETE FROM information.activityrule WHERE aid = 3582 AND ruleType = 2 AND atttype = 1 AND perAmount = 20000000;

-- 语句1: 修复原版已写入的专用行(sort/status 归位, 取自通用行; 仅命中非法状态行, 不动人工停用的 status=1)
UPDATE information.activityrule s
JOIN information.activityrule g ON g.aid = s.aid AND g.ruleType = s.ruleType AND g.asid = s.asid AND g.atttype IS NULL AND g.status = 0
SET s.sort = g.sort, s.status = 0
WHERE s.aid = 3582 AND s.ruleType = 2 AND s.atttype = 1 AND s.perAmount = 20000000 AND s.status NOT IN (0, 1);

-- 语句2: 新增专用行(已存在则不重复插入)
INSERT INTO information.activityrule (aid, ruleType, asid, perAmount, tickets, maxTickets, threshold, sort, status, atttype, createTime)
SELECT g.aid, g.ruleType, g.asid, 20000000, g.tickets, g.maxTickets, g.threshold, g.sort, g.status, 1, NOW()
FROM information.activityrule g
WHERE g.aid = 3582 AND g.ruleType = 2 AND g.status = 0 AND g.atttype IS NULL
  AND NOT EXISTS (SELECT 1 FROM (SELECT aid, ruleType, atttype FROM information.activityrule) e WHERE e.aid = g.aid AND e.ruleType = g.ruleType AND e.atttype = 1);
