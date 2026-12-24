-- =============================================================================
-- 08_three_dept_attribution.sql —— salesPayment(销售收款, type=8)页面三归属列(照07号家法)
-- 用途: payment.paymentfunction 登记 salesmanDept(渠道归属)/decorationDept(装修单归属) 两新键,
--       并配至 type=8 全部五场景(collect/common/confirm/history/pos, company=0=全局哨兵);
--       salesDept 既有键仅更名(渠道部门→销售单归属, 其prop本就读sales.dept.name=销售单归属, 名实理顺)
-- 数据链: pageSalesPayment 已回填 salesman.dept(构造修正)与 sales.decoration.designDept(DecorationVO新增)
-- 执行前置条件: payment/decoration双jar已部署 + 前端paymentUtils.js随批部署(未部署时列显示空)
-- 回滚方式: DELETE FROM platform.paymentfunctionright WHERE type = 8 AND pfid IN
--             (SELECT pfid FROM payment.paymentfunction WHERE value IN ('salesmanDept','decorationDept') AND `group` = 8);
--           DELETE FROM payment.paymentfunction WHERE value IN ('salesmanDept','decorationDept') AND `group` = 8;
--           UPDATE payment.paymentfunction SET name = '渠道部门' WHERE value = 'salesDept' AND name = '销售单归属';
-- 验证语句: SELECT r.name, f.value, f.sort FROM platform.paymentfunctionright r
--           JOIN payment.paymentfunction f ON f.pfid = r.pfid
--           WHERE r.type = 8 AND f.value IN ('salesmanDept','decorationDept') ORDER BY f.value, r.name;  -- 预期 10 行
-- =============================================================================

-- 1. 登记列定义(幂等, sort 33/34 紧跟销售单归属salesDept既有排序)
INSERT INTO payment.paymentfunction (name, `key`, value, `group`, type, subtype, status, sort)
SELECT '渠道归属', 'propertyArr', 'salesmanDept', 8, 3, 1, 0, 33
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM payment.paymentfunction WHERE `key` = 'propertyArr' AND value = 'salesmanDept' AND `group` = 8);

INSERT INTO payment.paymentfunction (name, `key`, value, `group`, type, subtype, status, sort)
SELECT '装修单归属', 'propertyArr', 'decorationDept', 8, 3, 1, 0, 34
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM payment.paymentfunction WHERE `key` = 'propertyArr' AND value = 'decorationDept' AND `group` = 8);

-- 2. 配置到 salesPayment 五场景(幂等, company=0=全局哨兵)
INSERT INTO platform.paymentfunctionright (name, pfid, type, company)
SELECT t.name, f.pfid, 8, 0
FROM (SELECT 'collect' name UNION SELECT 'common' UNION SELECT 'confirm' UNION SELECT 'history' UNION SELECT 'pos') t
JOIN payment.paymentfunction f ON f.value = 'salesmanDept' AND f.`group` = 8
WHERE NOT EXISTS (SELECT 1 FROM platform.paymentfunctionright r WHERE r.name = t.name AND r.type = 8 AND r.pfid = f.pfid);

INSERT INTO platform.paymentfunctionright (name, pfid, type, company)
SELECT t.name, f.pfid, 8, 0
FROM (SELECT 'collect' name UNION SELECT 'common' UNION SELECT 'confirm' UNION SELECT 'history' UNION SELECT 'pos') t
JOIN payment.paymentfunction f ON f.value = 'decorationDept' AND f.`group` = 8
WHERE NOT EXISTS (SELECT 1 FROM platform.paymentfunctionright r WHERE r.name = t.name AND r.type = 8 AND r.pfid = f.pfid);

-- 3. salesDept 既有键更名(名实理顺: prop一直读sales.dept.name=销售单归属)
UPDATE payment.paymentfunction SET name = '销售单归属' WHERE value = 'salesDept' AND name = '渠道部门';

-- 4. 验证
SELECT r.name, f.value, f.sort FROM platform.paymentfunctionright r
JOIN payment.paymentfunction f ON f.pfid = r.pfid
WHERE r.type = 8 AND f.value IN ('salesDept', 'salesmanDept', 'decorationDept') ORDER BY f.value, r.name;
