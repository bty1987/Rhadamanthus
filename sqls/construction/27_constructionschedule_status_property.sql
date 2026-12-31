-- =====================================================================
-- 27号: 施工进度页(constructionSchedule)放开 开工/完工信息 列
-- =====================================================================
-- 用途: 列白名单补 环节状态/预计开工时间/预计完工时间/开工时间/完工时间
-- 前置: 与前端 constructionSchedule.js 同批; 无 jar 依赖
-- 口径: 只给"已配置过列白名单"的公司补; 未配置列的公司本就显示全部列, 不能插
--       (插了会变成只显示这几列)
-- 幂等: 可重跑
-- 回滚: DELETE r FROM platform.constructionfunctionright r
--         JOIN construction.constructionfunction f ON f.cfid = r.cfid
--        WHERE f.name='constructionSchedule' AND f.`key`='propertyArr' AND f.value='status';
--       (其余列可能为原有配置, 请按①的结果判断, 勿直接删)
-- =====================================================================

-- ---------- ① 执行前查看: 各列已授权公司数 ----------
SELECT f.cfid, f.value, f.comment, f.sort, COUNT(r.company) AS companys
  FROM construction.constructionfunction f
  LEFT JOIN platform.constructionfunctionright r ON r.cfid = f.cfid
 WHERE f.name = 'constructionSchedule' AND f.`key` = 'propertyArr'
 GROUP BY f.cfid, f.value, f.comment, f.sort ORDER BY f.sort;

-- ---------- ② 补列定义 ----------
INSERT INTO construction.constructionfunction (`name`,`key`,`value`,`type`,`subtype`,`comment`,`sort`)
SELECT 'constructionSchedule', 'propertyArr', n.value, 3, 1, n.comment, n.sort
  FROM (SELECT 'status' AS value, '环节状态' AS comment, 11 AS sort
        UNION ALL SELECT 'proStartTime', '预计开工时间', 11
        UNION ALL SELECT 'proEndTime', '预计完工时间', 11
        UNION ALL SELECT 'startTime', '开工时间', 12
        UNION ALL SELECT 'endTime', '完工时间', 13) n
  LEFT JOIN construction.constructionfunction f
    ON f.name = 'constructionSchedule' AND f.`key` = 'propertyArr' AND f.value = n.value
 WHERE f.cfid IS NULL;

-- ---------- ③ 给已配置列白名单的公司授权 ----------
INSERT INTO platform.constructionfunctionright (name, cfid, company)
SELECT 'constructionSchedule', f.cfid, c.company
  FROM (SELECT value, MIN(cfid) AS cfid
          FROM construction.constructionfunction
         WHERE name = 'constructionSchedule' AND `key` = 'propertyArr'
           AND value IN ('status', 'proStartTime', 'proEndTime', 'startTime', 'endTime')
         GROUP BY value) f
  JOIN (SELECT DISTINCT r.company
          FROM platform.constructionfunctionright r
          JOIN construction.constructionfunction pf ON pf.cfid = r.cfid
         WHERE r.name = 'constructionSchedule' AND pf.name = 'constructionSchedule' AND pf.`key` = 'propertyArr') c
  LEFT JOIN (SELECT r.company, pf.value
               FROM platform.constructionfunctionright r
               JOIN construction.constructionfunction pf ON pf.cfid = r.cfid
              WHERE r.name = 'constructionSchedule' AND pf.name = 'constructionSchedule' AND pf.`key` = 'propertyArr') e
    ON e.company = c.company AND e.value = f.value
 WHERE e.company IS NULL;

-- ---------- ④ 验证: 五列的 companys 应一致 ----------
SELECT f.value, COUNT(DISTINCT r.company) AS companys
  FROM construction.constructionfunction f
  JOIN platform.constructionfunctionright r ON r.cfid = f.cfid
 WHERE f.name = 'constructionSchedule' AND f.`key` = 'propertyArr'
   AND f.value IN ('status', 'proStartTime', 'proEndTime', 'startTime', 'endTime')
 GROUP BY f.value;
