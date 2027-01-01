-- ============================================================================
-- 18_app_wrong_option_check.sql
-- ============================================================================
-- 用途: 排查手机端选项/状态写错期间(2026-10-30 起, 2027-01-01 提交 cfadda7a5 修复)可能存错的数据
-- 影响: 只有 SELECT, 不改任何数据
-- 依据: 操作日志 log.actionlog 的请求参数。日志默认保留 90 天, 更早的在 log.actionlog_yyyyMM 月表
-- 用法: 先跑段0 确认日志够用, 再逐段执行。段1 可确定是手机端写错; 段2 电脑端也会产生同样的请求, 需找操作人核对
-- 注意: 手机端修复版实际发布时间晚于提交时间的, 以发布时间为准; 段内不设截止时间
-- ============================================================================

SET @since = '2026-10-30 00:00:00';

-- ---------- 段0: 日志是否覆盖(最早时间应不晚于 @since; 某接口没有行 = 没人操作过, 或该接口未开日志) ----------
SELECT MIN(createTime) AS 最早日志, MAX(createTime) AS 最晚日志 FROM log.actionlog;

SELECT actionName AS 接口, COUNT(*) AS 次数, MIN(createTime) AS 首次, MAX(createTime) AS 最近
FROM log.actionlog
WHERE createTime >= @since AND resultState = 0
  AND actionName IN ('addPayment','addOalesPayment','sendMessage','addWalletres','createActivityPayment','updateDepartmentForStatus',
      'updateReceiptTypeForStatus','posPay','addAwardStock','updateAwardStock','updateAwardStockForCG','updateAwardStockForXG',
      'addBuildingHouse','addBuildingCustomer','addUser','updateUser','addSupplierContractBrand','updateSupplierContractBrand','addSupplierContractCategory')
GROUP BY actionName ORDER BY actionName;

-- ---------- 段1: 可确定是手机端写错 ----------
-- 1.1 生成预付款: 页面选的是"合同额", 存成 1 工程预付款(电脑端只有 0/2 两个选项)
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'addPayment' AND params LIKE '%"payment.paymentType":"1"%'
ORDER BY createTime;

-- 1.2 添加外销款: 只有手机端调用。页面选项 0定金/1补款/2全额, 实际含义 0收款/1退款, 1 和 2 都是错的
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'addOalesPayment'
  AND (params LIKE '%"oalesPayment.type":"1"%' OR params LIKE '%"oalesPayment.type":"2"%')
ORDER BY createTime;

-- 1.3 个人消息存成了 1 审批消息(电脑端固定传 4)
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'sendMessage' AND params LIKE '%"message.type":"1"%'
ORDER BY createTime;

-- 1.4 开户资料: 手机端存 0身份证/1银行卡/2其他, 正确编码为 00/19/20/30... 两位数
SELECT wrid, wid, name, type, path FROM payment.walletres WHERE type IN ('0', '1', '2') ORDER BY wrid;

-- 1.5 客户类型: 手机端房源/客源页建客户时存了 0本人/1亲属/2朋友, 正确内容是文字(普通客户 等)
SELECT cid, no, name, relationshipType, company FROM communion.customer WHERE relationshipType IN ('0', '1', '2') ORDER BY cid;

-- ---------- 段2: 需找操作人核对(电脑端也会产生同样的请求) ----------
-- 2.1 部门: 手机端点"删除"实际是启用。列出传 1(启用)的记录
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'updateDepartmentForStatus' AND params LIKE '%"dept.status":"1"%'
ORDER BY createTime;

-- 2.2 收款类型: 手机端启用/禁用正好相反。先看操作记录, 再核对现状(0失效 1有效)
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'updateReceiptTypeForStatus' ORDER BY createTime;
SELECT rtId, no, name, type, status, company FROM data.receipttype ORDER BY company, no;

-- 2.3 活动款类型: 手机端 0定金/1补款/2全额, 实际含义 0装修款/1装修定金/2主材款(3主材定金只有电脑端能选, 已排除)
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'createActivityPayment' AND params NOT LIKE '%"activityPayment.type":"3"%'
ORDER BY createTime;

-- 2.4 推送收款: 手机端选"微信"传 0 刷卡, 选"短信"传 1 微信。只影响当次推送, 一般无需修数据
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'posPay' ORDER BY createTime;

-- 2.5 奖品库存: 手机端 类型 0物品/1券(实际 0券/1物品), 子类只有 0/1, 库房只有 0/1。三项都落在手机端选项内的才列出
SELECT createTime AS 时间, createUserId AS 操作人, actionName AS 接口, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName IN ('addAwardStock', 'updateAwardStock')
  AND params REGEXP '"awardStock.subtype":"[01]"' AND params REGEXP '"awardStock.storeroom":"[01]"'
  AND (actionName = 'updateAwardStock' OR params REGEXP '"awardStock.type":"[012]"')
ORDER BY createTime;

-- 2.6 奖品出入库子类: 手机端入库传 2采购/4其他, 出库传 1销售/3其他(实际 2盘盈 4无此项 1出库 3盘亏)
SELECT createTime AS 时间, createUserId AS 操作人, actionName AS 接口, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0
  AND ((actionName = 'updateAwardStockForCG' AND params REGEXP '"awardStock.subtype":"[24]"')
    OR (actionName = 'updateAwardStockForXG' AND params REGEXP '"awardStock.subtype":"[13]"'))
ORDER BY createTime;

-- 2.7 房源: 允许贷款写反, 来源/装修程度/商议/历史/房产类型/朝向/供暖/水气/交租方式 含义均不同
SELECT hsid, no, type, sourceType, decorateDegree, discussType, rentType, history, allowLoan, cuid, createTime
FROM building.buildingHouse WHERE createTime >= @since ORDER BY createTime;

-- 2.8 客源: 类型 0求购/1求租 与字典一致, 朝向含义不同
SELECT createTime AS 时间, createUserId AS 操作人, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName = 'addBuildingCustomer' ORDER BY createTime;

-- 2.9 员工资料: 政治面貌 1/2 互换(手机端 1党员/2团员, 实际 1团员/2党员), 户口 0/1 互换(手机端 0城镇/1农村, 实际 0农村/1城镇)。参数超长被截断的也列出
SELECT createTime AS 时间, createUserId AS 操作人, actionName AS 接口, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0 AND actionName IN ('addUser', 'updateUser')
  AND (params LIKE '%"userInfo.political"%' OR params LIKE '%"userInfo.householdType"%' OR params LIKE '%[truncated]')
ORDER BY createTime;

-- 2.10 厂商合同结算类型: 手机端 0比例/1金额, 实际 0底价/1点位
SELECT createTime AS 时间, createUserId AS 操作人, actionName AS 接口, params AS 参数 FROM log.actionlog
WHERE createTime >= @since AND resultState = 0
  AND actionName IN ('addSupplierContractBrand', 'updateSupplierContractBrand', 'addSupplierContractCategory')
ORDER BY createTime;
