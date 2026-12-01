-- =====================================================================
-- 01号: salesbalance onetype=0脏数据(结算退款行)核对清单 + 修数模板
-- =====================================================================
-- 用途:
--   2022-11-15提交508076da43(魔法数收敛)把salesItem.js三处approvalType改为
--   constant.sales().refunds.STATUS_TYPE_*(缺一层.type, 正确=refunds.type.STATUS_TYPE_*),
--   常量读undefined→提交空串→审批单approvalsalesrefund.type落0→审批通过传导
--   salesrefunds.type=0(ApprovalSalesRefundServiceImpl:303)→结算生成
--   salesbalance.onetype=0(SalesBalanceServiceImpl:853, onetype=refunds.getType())。
--   受影响: 审批单1978条 / 退款结算行(type IN (1,2), onetype=0)共39条(本案口径: type=2结算行7条+type=1预结算行32条)。
--   本脚本=①39条核对清单(业务逐单标注真实类型: 1退货/2全退/3倒单) ②修数模板(标注后放开)。
--
-- 范围口径(勿扩大):
--   仅修 type IN (1,2)(退款结算行)且 onetype=0 的39条 + 其关联 salesrefunds.type。
--   另有约5万条退款行 onetype=1 而 refunds.type=0 的组合形态,
--   其onetype为生成路径硬编码(非本bug传导), 语义另行拍板, 本脚本不触碰。
--
-- 前置条件:
--   - 业务已完成段1清单标注(每单真实退款类型);
--   - 源头修复已部署(salesItem.js补.type层 + approval jar 240092校验), 防修后再犯;
--   - 在只读库干跑段1核对, 生产执行段0备份→段2修数。
--
-- 幂等性: 段2全部带 onetype=0 守卫(修过的行不会再动), 可重跑; 备份段CREATE TABLE IF NOT EXISTS守卫。
--
-- 回滚方式:
--   UPDATE sales.salesbalance sb JOIN sales.salesbalance_bak_01_20261201 b ON sb.sbid=b.sbid
--     SET sb.onetype=b.onetype WHERE sb.onetype<>b.onetype;
--   UPDATE sales.salesrefunds r JOIN sales.salesrefunds_bak_01_20261201 b ON r.rid=b.rid
--     SET r.type=b.type WHERE r.type<>b.type;
--
-- 验证语句:
--   SELECT COUNT(*) FROM sales.salesbalance WHERE type=2 AND onetype=0;  -- 期望0
--   SELECT COUNT(*) FROM sales.salesrefunds r JOIN sales.salesbalance sb ON sb.rid=r.rid
--     WHERE sb.type=2 AND sb.onetype<>r.type;  -- 期望0(结算行与退款单类型一致)
-- =====================================================================

-- ---------- 段0: 备份 ----------
CREATE TABLE IF NOT EXISTS sales.salesbalance_bak_01_20261201 AS
SELECT sbid, sid, rid, type, onetype, status, createTime FROM sales.salesbalance WHERE type IN (1,2) AND onetype = 0;

CREATE TABLE IF NOT EXISTS sales.salesrefunds_bak_01_20261201 AS
SELECT r.rid, r.sid, r.type, r.status, r.total, r.createTime
FROM sales.salesrefunds r
WHERE r.rid IN (SELECT rid FROM sales.salesbalance WHERE type IN (1,2) AND onetype = 0);

-- ---------- 段1: 核对清单(只读, 业务标注用) ----------
-- 期望类型列(标注列)由业务填: 1=退货 2=全退 3=倒单; 依据=审批content金额/品牌+业务底单
SELECT
    sb.sbid,
    s.no            AS sales_no,
    d.orderId       AS decoration_orderId,
    sb.rid,
    r.total         AS refund_total,
    sb.total        AS sb_total,
    sb.balance      AS sb_balance,
    br.name         AS brand,
    u.userName      AS refund_creater,
    r.createTime    AS refund_time,
    sb.createTime   AS balance_time,
    sb.checkTime    AS check_time,
    ''              AS 期望类型_1退货2全退3倒单
FROM sales.salesbalance sb
LEFT JOIN sales.sales s        ON sb.sid = s.sid
LEFT JOIN decoration.decoration d ON s.orderId = d.orderId
LEFT JOIN sales.salesrefunds r ON sb.rid = r.rid
LEFT JOIN communion.brand br   ON sb.bid = br.bid
LEFT JOIN communion.user u     ON r.cuid = u.uid
WHERE sb.type = 2 AND sb.onetype = 0
ORDER BY sb.createTime;

-- ---------- 段2: 修数模板(业务标注后, 按单放开执行; 两表成对修保一致) ----------
-- 模板行(重复本块, 替换{sbid}/{rid}/{类型}):
-- UPDATE sales.salesbalance SET onetype = {类型} WHERE sbid = {sbid} AND type IN (1,2) AND onetype = 0;
-- UPDATE sales.salesrefunds   SET type    = {类型} WHERE rid  = {rid}  AND type = 0;

-- ---------- 验证 ----------
SELECT COUNT(*) AS dirty_balance_left FROM sales.salesbalance WHERE type IN (1,2) AND onetype = 0;
SELECT COUNT(*) AS mismatch_left FROM sales.salesbalance sb JOIN sales.salesrefunds r ON sb.rid = r.rid
WHERE sb.type IN (1,2) AND sb.onetype <> r.type;
