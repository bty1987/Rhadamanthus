-- =============================================================================
-- 报价预算员分配(quotationassign)接口命名对齐 — 权限登记与服务令牌白名单跟随改名
-- 日期: 2026-12-20
--
-- 后端 @Action 改名(同批 quotation jar + 两套前端):
--   createQuotationAssignConfig               → addQuotationAssignConfig
--   createQuotationAssignRecord               → addQuotationAssignRecord
--   createQuotationAssignRequest              → addQuotationAssignRequest
--   createQuotationAssignUserRule             → addQuotationAssignUserRule
--   createQuotationAssignUserRuleItem         → addQuotationAssignUserRuleItem
--   createQuotationAssignUserRuleItemWithRule → addQuotationAssignUserRuleItemForRule
--   queryQuotationAssignUserRuleForAvaile     → queryQuotationAssignUserRuleForAvailable
--   pageQuotationAssignUserRuleSummary        → pageQuotationAssignUserRuleForSummary(条件后缀统一 ForXxx)
-- 依据: 项目新增动词惯例 add(361) vs create(18); 无 With 后缀先例(用 For); Availe 拼写错误
--
-- 执行时机: 与 jar 同一发布窗口, 紧挨重启前执行。
--   未登记接口默认放行并被 fillOperation 自动登记为 through=1(仅验登录),
--   故 §1 对"新名已被自动登记"的情况先删自动登记行再改名, 保住原登记行的 oid 与 roleoperation 权限绑定。
-- 可重复执行。
-- =============================================================================

-- -----------------------------------------------------------------------------
-- §1 communion.operation: 改名保留 oid(角色权限 roleoperation 按 oid 绑定, 随之生效)
-- -----------------------------------------------------------------------------

-- 1a 新名若已被自动收集登记(through=1 且旧名仍在), 删除自动登记行
DELETE n FROM communion.operation n
JOIN communion.operation o ON o.operation = CASE n.operation
        WHEN 'addQuotationAssignConfig' THEN 'createQuotationAssignConfig'
        WHEN 'addQuotationAssignRecord' THEN 'createQuotationAssignRecord'
        WHEN 'addQuotationAssignRequest' THEN 'createQuotationAssignRequest'
        WHEN 'addQuotationAssignUserRule' THEN 'createQuotationAssignUserRule'
        WHEN 'addQuotationAssignUserRuleItem' THEN 'createQuotationAssignUserRuleItem'
        WHEN 'addQuotationAssignUserRuleItemForRule' THEN 'createQuotationAssignUserRuleItemWithRule'
        WHEN 'queryQuotationAssignUserRuleForAvailable' THEN 'queryQuotationAssignUserRuleForAvaile'
        WHEN 'pageQuotationAssignUserRuleForSummary' THEN 'pageQuotationAssignUserRuleSummary'
    END
WHERE n.through = 1;

-- 1b 旧名改新名(新名已存在且非自动登记时跳过, 留待人工核对)
UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'addQuotationAssignConfig'
SET o.operation = 'addQuotationAssignConfig' WHERE o.operation = 'createQuotationAssignConfig' AND n.oid IS NULL;

UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'addQuotationAssignRecord'
SET o.operation = 'addQuotationAssignRecord' WHERE o.operation = 'createQuotationAssignRecord' AND n.oid IS NULL;

UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'addQuotationAssignRequest'
SET o.operation = 'addQuotationAssignRequest' WHERE o.operation = 'createQuotationAssignRequest' AND n.oid IS NULL;

UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'addQuotationAssignUserRule'
SET o.operation = 'addQuotationAssignUserRule' WHERE o.operation = 'createQuotationAssignUserRule' AND n.oid IS NULL;

UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'addQuotationAssignUserRuleItem'
SET o.operation = 'addQuotationAssignUserRuleItem' WHERE o.operation = 'createQuotationAssignUserRuleItem' AND n.oid IS NULL;

UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'addQuotationAssignUserRuleItemForRule'
SET o.operation = 'addQuotationAssignUserRuleItemForRule' WHERE o.operation = 'createQuotationAssignUserRuleItemWithRule' AND n.oid IS NULL;

UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'queryQuotationAssignUserRuleForAvailable'
SET o.operation = 'queryQuotationAssignUserRuleForAvailable' WHERE o.operation = 'queryQuotationAssignUserRuleForAvaile' AND n.oid IS NULL;

UPDATE communion.operation o LEFT JOIN communion.operation n ON n.operation = 'pageQuotationAssignUserRuleForSummary'
SET o.operation = 'pageQuotationAssignUserRuleForSummary' WHERE o.operation = 'pageQuotationAssignUserRuleSummary' AND n.oid IS NULL;

-- -----------------------------------------------------------------------------
-- §2 communion.serviceapp 白名单: 含旧名的应用追加新名(旧名保留无害, 不做串内替换以免误伤)
--    同时补上一轮新增的 cancelQuotationAssign(跟随 finishQuotationAssign)
-- -----------------------------------------------------------------------------

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',addQuotationAssignConfig')
WHERE FIND_IN_SET('createQuotationAssignConfig', operations) > 0 AND FIND_IN_SET('addQuotationAssignConfig', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',addQuotationAssignRecord')
WHERE FIND_IN_SET('createQuotationAssignRecord', operations) > 0 AND FIND_IN_SET('addQuotationAssignRecord', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',addQuotationAssignRequest')
WHERE FIND_IN_SET('createQuotationAssignRequest', operations) > 0 AND FIND_IN_SET('addQuotationAssignRequest', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',addQuotationAssignUserRule')
WHERE FIND_IN_SET('createQuotationAssignUserRule', operations) > 0 AND FIND_IN_SET('addQuotationAssignUserRule', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',addQuotationAssignUserRuleItem')
WHERE FIND_IN_SET('createQuotationAssignUserRuleItem', operations) > 0 AND FIND_IN_SET('addQuotationAssignUserRuleItem', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',addQuotationAssignUserRuleItemForRule')
WHERE FIND_IN_SET('createQuotationAssignUserRuleItemWithRule', operations) > 0 AND FIND_IN_SET('addQuotationAssignUserRuleItemForRule', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',queryQuotationAssignUserRuleForAvailable')
WHERE FIND_IN_SET('queryQuotationAssignUserRuleForAvaile', operations) > 0 AND FIND_IN_SET('queryQuotationAssignUserRuleForAvailable', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',pageQuotationAssignUserRuleForSummary')
WHERE FIND_IN_SET('pageQuotationAssignUserRuleSummary', operations) > 0 AND FIND_IN_SET('pageQuotationAssignUserRuleForSummary', operations) = 0;

UPDATE communion.serviceapp SET operations = CONCAT(operations, ',cancelQuotationAssign')
WHERE FIND_IN_SET('finishQuotationAssign', operations) > 0 AND FIND_IN_SET('cancelQuotationAssign', operations) = 0;

-- 校验
-- SELECT oid, operation, through, type FROM communion.operation WHERE operation LIKE '%QuotationAssign%' ORDER BY operation;
-- SELECT appId, FIND_IN_SET('addQuotationAssignConfig', operations) > 0 AS hasNew FROM communion.serviceapp;
