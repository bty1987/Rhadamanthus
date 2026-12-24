-- =============================================================================
-- 01_three_dept_attribution.sql —— 销售单/销售结算页三归属列(销售单归属/装修单归属/渠道归属)
-- 用途: sales页(sales.js)与salesBalance页(salesBalance.js)的propertyArr配置三个新键,
--       数据链=pageSales/pageSalesBalance已批量回填sales.decoration(仅orderId+设计部门)
-- 键语义: salesmanDept=渠道归属(salesman.dept.name), decorationDept=装修单归属(decoration.designDept.name),
--         salesDept=销售单归属(sales.dept.name, 仅salesBalance页需要; sales页'dept'键已承担)
-- 锚点复制: 以既有键'dept'的授权面(name)为锚点复制, 自动覆盖全部公司(salesfunctionright无公司维度, name即页面)
-- 执行前置条件: sales/decoration双jar已部署(列渲染依赖接口回填designDept, 未部署时列显示空)
-- 回滚方式: DELETE FROM platform.salesfunctionright WHERE sfid IN (SELECT sfid FROM sales.salesfunction WHERE `key`='propertyArr' AND value IN ('salesmanDept','decorationDept','salesDept'));
--           DELETE FROM sales.salesfunction WHERE `key`='propertyArr' AND value IN ('salesmanDept','decorationDept','salesDept');
-- 验证语句: SELECT r.name, f.value FROM platform.salesfunctionright r JOIN sales.salesfunction f ON f.sfid=r.sfid
--           WHERE f.`key`='propertyArr' AND f.value IN ('salesmanDept','decorationDept','salesDept') ORDER BY r.name, f.value;
-- =============================================================================

-- 1. 登记列定义(幂等, sort 90+排尾部)
INSERT INTO sales.salesfunction (name, `key`, value, type, subtype, `group`, comment, sort)
SELECT '渠道归属', 'propertyArr', 'salesmanDept', 3, 1, 0, '销售单/结算列表-渠道归属(业务员部门)', 90
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sales.salesfunction WHERE `key`='propertyArr' AND value='salesmanDept');

INSERT INTO sales.salesfunction (name, `key`, value, type, subtype, `group`, comment, sort)
SELECT '装修单归属', 'propertyArr', 'decorationDept', 3, 1, 0, '销售单/结算列表-装修单归属(装修单设计部门)', 91
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sales.salesfunction WHERE `key`='propertyArr' AND value='decorationDept');

INSERT INTO sales.salesfunction (name, `key`, value, type, subtype, `group`, comment, sort)
SELECT '销售单归属', 'propertyArr', 'salesDept', 3, 1, 0, '结算列表-销售单归属(sales.dept)', 92
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sales.salesfunction WHERE `key`='propertyArr' AND value='salesDept');

-- 2. 授权面锚点复制(全部公司: 以既有'dept'键所在的页面name为准逐一复制, 无则插0行)
INSERT INTO platform.salesfunctionright (name, sfid, company)
SELECT r.name, nf.sfid, 0
FROM platform.salesfunctionright r
JOIN sales.salesfunction ef ON ef.sfid = r.sfid AND ef.`key` = 'propertyArr' AND ef.value = 'dept'
JOIN sales.salesfunction nf ON nf.`key` = 'propertyArr' AND nf.value = 'salesmanDept'
WHERE NOT EXISTS (SELECT 1 FROM platform.salesfunctionright r2 WHERE r2.name = r.name AND r2.sfid = nf.sfid);

INSERT INTO platform.salesfunctionright (name, sfid, company)
SELECT r.name, nf.sfid, 0
FROM platform.salesfunctionright r
JOIN sales.salesfunction ef ON ef.sfid = r.sfid AND ef.`key` = 'propertyArr' AND ef.value = 'dept'
JOIN sales.salesfunction nf ON nf.`key` = 'propertyArr' AND nf.value = 'decorationDept'
WHERE NOT EXISTS (SELECT 1 FROM platform.salesfunctionright r2 WHERE r2.name = r.name AND r2.sfid = nf.sfid);

INSERT INTO platform.salesfunctionright (name, sfid, company)
SELECT r.name, nf.sfid, 0
FROM platform.salesfunctionright r
JOIN sales.salesfunction ef ON ef.sfid = r.sfid AND ef.`key` = 'propertyArr' AND ef.value = 'dept'
JOIN sales.salesfunction nf ON nf.`key` = 'propertyArr' AND nf.value = 'salesDept'
WHERE NOT EXISTS (SELECT 1 FROM platform.salesfunctionright r2 WHERE r2.name = r.name AND r2.sfid = nf.sfid);
