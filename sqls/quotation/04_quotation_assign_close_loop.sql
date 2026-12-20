-- =============================================================================
-- 报价预算员分配(quotationassign)闭环补齐 — 常量
-- 日期: 2026-12-20
--
-- 后端变更(同批 quotation / decoration jar):
--   1) 分配请求新增状态 4 已取消(STATUS_CANCELED_INT), 取消接口 cancelQuotationAssign.do
--      装修单废单/终止自动取消分配, 释放预算员并清空装修单报价员
--   2) 分配记录新增类型 5 取消(ASSIGN_TYPE_CANCEL_INT)
--   3) 队列先到先得(优先级 → 请求时间), 自动分配不插队; 交付/转交/重新分配/取消/规则变更后派单
--   4) quotation.quotationassignrequest.status 为 smallint, 新状态值无需 DDL
--
-- 前端 constant.quotation().quotationAssignRequest.status / quotationAssignRecord.assignType 消费以下常量;
-- 原种子仅登记了 状态1/2、类型1/2/3, 已完成(3)/转交(4) 一并按 NOT EXISTS 补齐(已存在则跳过)
-- 执行: 可重复执行
-- =============================================================================

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '已完成(分配请求状态)', 'quotation', 'quotationAssignRequest', 'status', 'STATUS_COMPLETED_INT', '3', '已完成', 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='quotationAssignRequest' AND type='status' AND `key`='3');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '已取消(分配请求状态)', 'quotation', 'quotationAssignRequest', 'status', 'STATUS_CANCELED_INT', '4', '已取消', 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='quotationAssignRequest' AND type='status' AND `key`='4');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '转交(分配类型)', 'quotation', 'quotationAssignRecord', 'assignType', 'ASSIGN_TYPE_TRANSFER_INT', '4', '转交', 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='quotationAssignRecord' AND type='assignType' AND `key`='4');

INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status)
SELECT '取消(分配类型)', 'quotation', 'quotationAssignRecord', 'assignType', 'ASSIGN_TYPE_CANCEL_INT', '5', '取消', 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='quotationAssignRecord' AND type='assignType' AND `key`='5');

-- 校验
-- SELECT clazz, type, field, `key`, value FROM communion.constant
--  WHERE module='quotation' AND clazz IN ('quotationAssignRequest','quotationAssignRecord') AND type IN ('status','assignType') ORDER BY clazz, type, `key`;
