-- 用途: 退款审批锚点防重——salesrefunds/salesbalance 增加 aid(指向 approval.approval.aid) + 唯一索引;
--       一个审批单至多一条退款单(salesrefunds.uni_aid)、每品牌至多一条退款结算(salesbalance.uni_aid_bid);
--       应用层 370033 防重之外的 DB 兜底, 根治退货单重复生成结算(salesbalance 394408 案例: 创建+确认两时点各生成一条)
-- 前置: SHOW COLUMNS 确认 aid 列不存在; 列先行对旧代码无影响(旧 jar 不写 aid 全 NULL 不触发唯一冲突), 写入 aid 的 jar 后行
-- 回滚: 见文件尾注释
-- 验证: SHOW INDEX FROM sales.salesrefunds / sales.salesbalance 确认唯一键存在

ALTER TABLE sales.salesrefunds ADD COLUMN aid int NULL COMMENT '审批id(approval.approval.aid)' AFTER auid, ADD UNIQUE KEY uni_salesrefunds_aid (aid), ALGORITHM=INPLACE, LOCK=NONE;

ALTER TABLE sales.salesbalance ADD COLUMN aid int NULL COMMENT '审批id(approval.approval.aid)' AFTER rid, ADD UNIQUE KEY uni_salesbalance_aid_bid (aid, bid), ALGORITHM=INPLACE, LOCK=NONE;

-- 回滚:
-- ALTER TABLE sales.salesbalance DROP INDEX uni_salesbalance_aid_bid, DROP COLUMN aid;
-- ALTER TABLE sales.salesrefunds DROP INDEX uni_salesrefunds_aid, DROP COLUMN aid;
