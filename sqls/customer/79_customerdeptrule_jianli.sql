-- =====================================================================
-- 79号: customerdeptrule 监理部门补全——参照北京样板生成其他公司 INSERT(7 条)
-- =====================================================================
-- 用途:
--   客源规则(customer.customerdeptrule, atttype=1 监理属性)补全: 各分公司 → 对应工程公司
--   (company=73)交付中心下的监理组。参照北京样板(company 91/92 → 4217 北京方林监理组,
--   type=2, atttype=1, dbid=2497 工程返单客源, focus=0), 对全部 28 个交付中心下的
--   44 个监理组(type=8)与 99 家公司做"城市+品牌"映射后, 找出 45 个映射对中
--   **已配置 38 对、真正缺失仅以下 7 对**。
--
--   缺失清单:
--     ① 沈阳方林装饰(1)      ← 沈阳方林监理组(3647)
--     ② 沈阳方林整装(55)      ← 沈阳方林监理组(3647)
--     ③ 沈阳爱林装饰(12)      ← 沈阳铁西爱林监理组(3621)  [沈阳爱林监理组3853已配]
--     ④ 沈阳方林整装见②(同did)
--     ⑤ 安庆方林整装(83)      ← 安庆方林监理组(4088)      [安庆方林装饰82已配]
--     ⑥ 北京方林大宅(93)      ← 北京方林监理组(4217)      [北京样板91/92已配, 大宅未配——是否纳入请业务确认]
--     ⑦ 济南方林装饰(98)/济南爱林装饰(99) ← 济南方林监理组(4452)/济南爱林监理组(4457)
--
--   ⚠️ 城市内非前缀公司未自动纳入(需业务拍板, 如需可另补):
--     - 武汉方林监理组(3671) ↔ 汉口方林装饰(68)
--     - 西安方林监理组(3679) ↔ 未央方林装饰(69)
--
-- 前置条件:
--   - 无 DDL; customer.customerdeptrule 表已存在。
--
-- 幂等性: 每条 INSERT ... SELECT ... FROM DUAL + NOT EXISTS(company+did+atttype=1) 守卫, 可重跑。
--
-- 回滚方式:
--   -- 只删本脚本新增行(备份表外的行), 防交叉条件误删既有 cuid=34 规则
--   DELETE FROM customer.customerdeptrule WHERE company IN (1, 55, 12, 83, 93, 98, 99)
--     AND did IN (3647, 3621, 4088, 4217, 4452, 4457) AND atttype = 1 AND cuid = 34
--     AND cdrid NOT IN (SELECT cdrid FROM customer.bak_customerdeptrule_20261206_79);
--
-- 验证语句:
--   SELECT cdr.company, c.name, d.name, cdr.name, cdr.type, cdr.atttype
--   FROM customer.customerdeptrule cdr
--   JOIN communion.company c ON cdr.company = c.cid
--   JOIN communion.department d ON cdr.did = d.did
--   WHERE cdr.company IN (1, 55, 12, 83, 93, 98, 99) AND cdr.atttype = 1
--     AND cdr.did IN (3647, 3621, 4088, 4217, 4452, 4457);
--   -- 应 7 行
-- =====================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS customer.bak_customerdeptrule_20261206_79 AS
SELECT cdrid, name, did, type, atttype, dbid, focus, cuid, createTime, company
FROM customer.customerdeptrule
WHERE company IN (1, 55, 12, 83, 93, 98, 99)
   OR did IN (3647, 3621, 4088, 4217, 4452, 4457);

SELECT COUNT(*) AS bak_rows FROM customer.bak_customerdeptrule_20261206_79;

-- ---------- 段2: 补全 7 条(幂等) ----------
INSERT INTO customer.customerdeptrule (name, did, type, atttype, dbid, focus, cuid, createTime, company)
SELECT '沈阳方林监理组', 3647, 2, 1, 2497, 0, 34, NOW(), 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM customer.customerdeptrule WHERE company = 1 AND did = 3647 AND atttype = 1);

INSERT INTO customer.customerdeptrule (name, did, type, atttype, dbid, focus, cuid, createTime, company)
SELECT '沈阳铁西爱林监理组', 3621, 2, 1, 2497, 0, 34, NOW(), 12 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM customer.customerdeptrule WHERE company = 12 AND did = 3621 AND atttype = 1);

INSERT INTO customer.customerdeptrule (name, did, type, atttype, dbid, focus, cuid, createTime, company)
SELECT '沈阳方林监理组', 3647, 2, 1, 2497, 0, 34, NOW(), 55 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM customer.customerdeptrule WHERE company = 55 AND did = 3647 AND atttype = 1);

INSERT INTO customer.customerdeptrule (name, did, type, atttype, dbid, focus, cuid, createTime, company)
SELECT '安庆方林监理组', 4088, 2, 1, 2497, 0, 34, NOW(), 83 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM customer.customerdeptrule WHERE company = 83 AND did = 4088 AND atttype = 1);

INSERT INTO customer.customerdeptrule (name, did, type, atttype, dbid, focus, cuid, createTime, company)
SELECT '北京方林监理组', 4217, 2, 1, 2497, 0, 34, NOW(), 93 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM customer.customerdeptrule WHERE company = 93 AND did = 4217 AND atttype = 1);

INSERT INTO customer.customerdeptrule (name, did, type, atttype, dbid, focus, cuid, createTime, company)
SELECT '济南方林监理组', 4452, 2, 1, 2497, 0, 34, NOW(), 98 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM customer.customerdeptrule WHERE company = 98 AND did = 4452 AND atttype = 1);

INSERT INTO customer.customerdeptrule (name, did, type, atttype, dbid, focus, cuid, createTime, company)
SELECT '济南爱林监理组', 4457, 2, 1, 2497, 0, 34, NOW(), 99 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM customer.customerdeptrule WHERE company = 99 AND did = 4457 AND atttype = 1);

-- ---------- 验证 ----------
SELECT cdr.company, c.name AS company_name, d.name AS dept_name, cdr.name, cdr.type, cdr.atttype, cdr.dbid
FROM customer.customerdeptrule cdr
JOIN communion.company c ON cdr.company = c.cid
JOIN communion.department d ON cdr.did = d.did
WHERE cdr.company IN (1, 55, 12, 83, 93, 98, 99)
  AND cdr.atttype = 1
  AND cdr.did IN (3647, 3621, 4088, 4217, 4452, 4457);
-- 应 7 行
