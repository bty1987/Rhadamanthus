-- 07_normtion_orderid.sql —— 定额单改为按装修单(orderId)关联: 一个装修单一张, qid 仅表示当前默认报价
-- 执行顺序: 先跑【一】核对, 再执行【二】索引, 然后发布后端。历史重复数据本次不清理, 代码优先取默认报价对应的那张

-- 【一】发布前核对(只读)
-- 1. orderId 为空或与报价不一致的定额单(期望 0; 不为 0 时这些单会查不到, 须先修正)
SELECT COUNT(*) FROM quotation.normtion n JOIN quotation.quotation q ON q.qid = n.qid WHERE n.orderId IS NULL OR n.orderId <> q.orderId;

-- 2. 一个装修单多张定额单的数量
SELECT COUNT(*) FROM (SELECT orderId FROM quotation.normtion GROUP BY orderId HAVING COUNT(*) > 1) t;

-- 3. 定额单 qid 不是默认报价的数量
SELECT COUNT(*) FROM quotation.normtion n JOIN quotation.quotation q ON q.qid = n.qid WHERE q.defaults <> 1;

-- 4. 现有索引(已有以 orderId 开头的索引则跳过【二】)
SHOW INDEX FROM quotation.normtion;

-- 【二】orderId 索引(定额单查询条件由 qid 改为 orderId)
ALTER TABLE quotation.normtion ADD INDEX idx_normtion_orderid (orderId);
