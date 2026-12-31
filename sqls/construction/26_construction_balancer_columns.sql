-- 用途: 工程单页(construction.js)新增"结算人"(balancer)/"结算时间"(balanceTime)两列的 propertyArr 配置
-- 锚点复制: 以既有列 balanceStatus 的定义(type/subtype/sort)与授权面(name+company)为准复制, 排在结算状态之后; 未配置 balanceStatus 的页面/公司不插入
-- 执行前置: construction jar 与前端已部署(接口返回 balancer; 前端无对应列时配置被忽略)
-- 回滚方式: DELETE FROM platform.constructionfunctionright WHERE cfid IN (SELECT cfid FROM construction.constructionfunction WHERE `key`='propertyArr' AND value IN ('balancer','balanceTime'));
--           DELETE FROM construction.constructionfunction WHERE `key`='propertyArr' AND value IN ('balancer','balanceTime');
-- 验证语句: SELECT r.name, r.company, f.name, f.value, f.sort FROM platform.constructionfunctionright r JOIN construction.constructionfunction f ON f.cfid=r.cfid
--           WHERE f.`key`='propertyArr' AND f.value IN ('balanceStatus','balancer','balanceTime') ORDER BY r.name, r.company, f.sort, f.cfid;

-- 1. 登记列定义(幂等)
INSERT INTO construction.constructionfunction (name, `key`, value, type, subtype, comment, sort)
SELECT '结算人', 'propertyArr', 'balancer', ef.type, ef.subtype, '工程单列表-结算人', ef.sort
FROM construction.constructionfunction ef
WHERE ef.`key` = 'propertyArr' AND ef.value = 'balanceStatus'
AND NOT EXISTS (SELECT 1 FROM (SELECT cfid FROM construction.constructionfunction WHERE `key` = 'propertyArr' AND value = 'balancer') t)
ORDER BY ef.cfid LIMIT 1;

INSERT INTO construction.constructionfunction (name, `key`, value, type, subtype, comment, sort)
SELECT '结算时间', 'propertyArr', 'balanceTime', ef.type, ef.subtype, '工程单列表-结算时间', ef.sort
FROM construction.constructionfunction ef
WHERE ef.`key` = 'propertyArr' AND ef.value = 'balanceStatus'
AND NOT EXISTS (SELECT 1 FROM (SELECT cfid FROM construction.constructionfunction WHERE `key` = 'propertyArr' AND value = 'balanceTime') t)
ORDER BY ef.cfid LIMIT 1;

-- 2. 授权面复制(幂等)
INSERT INTO platform.constructionfunctionright (name, cfid, company)
SELECT DISTINCT r.name, nf.cfid, r.company
FROM platform.constructionfunctionright r
JOIN construction.constructionfunction ef ON ef.cfid = r.cfid AND ef.`key` = 'propertyArr' AND ef.value = 'balanceStatus'
JOIN construction.constructionfunction nf ON nf.`key` = 'propertyArr' AND nf.value IN ('balancer', 'balanceTime')
WHERE NOT EXISTS (SELECT 1 FROM (SELECT name, cfid, company FROM platform.constructionfunctionright) r2 WHERE r2.name = r.name AND r2.cfid = nf.cfid AND r2.company = r.company)
ORDER BY r.name, r.company, nf.cfid;
