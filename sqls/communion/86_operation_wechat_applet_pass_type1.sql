-- ============================================================================ 
-- 86_operation_wechat_applet_pass_type1.sql
-- ============================================================================ 
-- 用途: 小程序(Wechat/Applet)全量调用面登记 communion.operation -> through=1(放行) + type=1(组标签)
--       84 号 PASS 档收口后, Applet 依赖的接口(C端顾客 queryCus*/vustomer 系 + 免登链 queryGroupInfoByCode/
--       queryGroup/updateGroup/saveWXOpenUnion + 支付回调轮询 wxpay/pollingPaymentContract 等)若无有效员工凭证
--       会被降档到 through=2 拦截; 本批显式登记 Applet 全量调用面保持放行, 并打 type=1 组标签便于后续整组操作。
--
-- 采集源: D:\ERP\Wechat\Applet 全量 *.js 扫描(2026-12-07), 去重 123 个 action 名
-- 口径  : AccessInterceptor 取 Struts2 getActionName()(不含 namespace),
--         upload/img.do 与 /img.do 双注册同方法 -> 登记为 img; upload/other.do 同理 -> other。
--
-- 🔴 执行顺序: 必须在 84 号 SQL 之后执行!
--   84 号先把存量 through=1(非白名单)降到 2, 本批再把 Applet 组升回 1; 若顺序颠倒(本批先执行),
--   84 号随后会把本批放行的非白名单行统一降回 2, 终态错误。
--
-- 🔴 img/other 风险声明: through=1 免的是 AccessInterceptor 档位, UploadAction 内部仍自带独立鉴权
--   (AuthResolver 三形态解析, 无凭证抛 -2) + IP 限速 + 扩展名/魔数白名单, 不会变成匿名上传口。
--   副作用: img/other 为全局 action 名, 根命名空间兼容注册的 /img.do 与 /upload/img.do 同时被覆盖。
--
-- type=1 语义说明: SOP 第八章组标签(原语义=login/common->base 迁移组), 本批 Applet 组并入 type=1,
--   未来按 type=1 整组关闸/回滚会同时作用于迁移组与 Applet 组, 拆组时按 operation 名单反向清理。
--
-- 涉及 84 号白名单成员: makeSession, queryVode(已是 through=1, 本批仅补 type=1 标签)
-- 未采集面声明: showImg 本仓无 Action 源码(宿主为已下线的 5.101 老war, 断链中), 登记行暂无实际流量;
--   wx.downloadFile 直链 URL 与 wxml 内 showImg.do 图片直链同属 showImg, 已含在名单内。
--
-- 前置条件: 84 号已执行; 无需重启(AccessInterceptor 每请求实时读 operation, 即时生效)
-- 幂等性:   段2 天然幂等; 段3 每行 NOT EXISTS 守卫, 重复执行第二遍 0 行
-- 回滚方式: 段4(按 bak 恢复 through/type + 删除本批新增行)
-- 验证语句: 段5
-- ============================================================================ 

-- ---------- 段1: 备份(值级快照, 本批名单命中的存量行) ----------
CREATE TABLE IF NOT EXISTS bak_operation_applet_20261207_86 AS
SELECT *
FROM communion.operation
WHERE operation IN (
	  'addCircle', 'addEmember', 'addFeedback', 'addGroupUser',
	  'addProxyPayment', 'addVustomer', 'affirmAddReduce', 'affirmDecorationAccount',
	  'affirmDecorationActivityItem', 'affirmDecorationPayment', 'affirmSales', 'affirmSalesActivityItem',
	  'affirmSalesPayment', 'affirmSalesRefunds', 'affirmSelection', 'amountSalesActivityForActivity',
	  'bindingCusDecoration', 'buildVustomerNet', 'confirmApproval', 'confirmCustomerChance',
	  'confirmCustomerOrigin', 'confirmDecorationBelong', 'confirmDecorationInfo', 'countCusMaterialPaymentForAmount',
	  'countCusSalesPaymentForAmount', 'countCusServicePaymentForAmount', 'countVustomerByUnionId', 'countVustomerNetByUnionId',
	  'deleteVustomer', 'handleSurvey', 'makeSession', 'pageCircleByOrderId',
	  'pageCircleByUnionId', 'pageConversation', 'pageVscoreRecordByUnionId', 'pickupVscore',
	  'pollingPaymentContract', 'queryAddReduceByOrderId', 'queryAdvancePaymentByOrderId', 'queryApproval',
	  'queryBackground', 'queryBrandByBid', 'queryConstant', 'queryConstructerByCrid',
	  'queryConstructionNodeByOrderId', 'queryConstructionPlanByOrderId', 'queryCusAdvance', 'queryCusConstructer',
	  'queryCusConstruction', 'queryCusConstructionDrawing', 'queryCusConstructionSchedule', 'queryCusDecoration',
	  'queryCusDecorationActivity', 'queryCusDecorationByOrderId', 'queryCusDecorationHolonomy', 'queryCusDecorationPayment',
	  'queryCusDecorationPaymentForContract', 'queryCusDecorationPicture', 'queryCusDecorationUser', 'queryCusMaterialPayment',
	  'queryCusPayment', 'queryCusPaymentConfig', 'queryCusPaymentPlatform', 'queryCusProxyPayment',
	  'queryCusSalesPayment', 'queryCusServicePayment', 'queryCusTalking', 'queryCustomerChanceByCcid',
	  'queryCustomerOriginByCsid', 'queryDecoraionReceiptByDrId', 'queryDecorationAccount', 'queryDecorationActivityItem',
	  'queryDecorationBelong', 'queryDecorationContract', 'queryDecorationHolonomy', 'queryDecorationOrderByOrderId',
	  'queryDecorationPaymentByDpid', 'queryDecorationPaymentByOrderId', 'queryDecorationPaymentForNotInitByDrId', 'queryDecorationSchedule',
	  'queryDroup', 'queryEmember', 'queryGroup', 'queryGroupInfoByCode',
	  'queryGroupUser', 'queryMemberCard', 'queryMemberDetail', 'queryPaymentByPaymentId',
	  'queryPaymentByPid', 'queryPaytran', 'queryPaytranByPtid', 'queryPuser',
	  'queryReceiptType', 'querySalesActivityItem', 'querySalesBySid', 'querySalesItemBySid',
	  'querySalesPaymentBySpid', 'querySalesPaymentForNotInitBySrid', 'querySalesRefundsItemByRid', 'querySelectionByOrderId',
	  'querySelectionItemByOrderId', 'queryServicePaymentBySpid', 'queryServicePaymentForNotInitBySrId', 'queryServiceReceiptBySrId',
	  'querySurveyByOrderId', 'querySurveyBySid', 'queryVawardByNo', 'queryVode',
	  'queryVpaymentByNo', 'queryVscoreByUnionId', 'queryVustomerByUnionId', 'rateConstructer',
	  'requestConversation', 'saveWXOpenUnion', 'showImg', 'updateBackground',
	  'updateCircleForPraise', 'updateDroup', 'updateGroup', 'img',
	  'other', 'vodeCusDecoration', 'wxpay'
);

-- ---------- 段2: 存量行置 through=1 + type=1 ----------
UPDATE communion.operation
SET through = 1, type = 1
WHERE operation IN (
	  'addCircle', 'addEmember', 'addFeedback', 'addGroupUser',
	  'addProxyPayment', 'addVustomer', 'affirmAddReduce', 'affirmDecorationAccount',
	  'affirmDecorationActivityItem', 'affirmDecorationPayment', 'affirmSales', 'affirmSalesActivityItem',
	  'affirmSalesPayment', 'affirmSalesRefunds', 'affirmSelection', 'amountSalesActivityForActivity',
	  'bindingCusDecoration', 'buildVustomerNet', 'confirmApproval', 'confirmCustomerChance',
	  'confirmCustomerOrigin', 'confirmDecorationBelong', 'confirmDecorationInfo', 'countCusMaterialPaymentForAmount',
	  'countCusSalesPaymentForAmount', 'countCusServicePaymentForAmount', 'countVustomerByUnionId', 'countVustomerNetByUnionId',
	  'deleteVustomer', 'handleSurvey', 'makeSession', 'pageCircleByOrderId',
	  'pageCircleByUnionId', 'pageConversation', 'pageVscoreRecordByUnionId', 'pickupVscore',
	  'pollingPaymentContract', 'queryAddReduceByOrderId', 'queryAdvancePaymentByOrderId', 'queryApproval',
	  'queryBackground', 'queryBrandByBid', 'queryConstant', 'queryConstructerByCrid',
	  'queryConstructionNodeByOrderId', 'queryConstructionPlanByOrderId', 'queryCusAdvance', 'queryCusConstructer',
	  'queryCusConstruction', 'queryCusConstructionDrawing', 'queryCusConstructionSchedule', 'queryCusDecoration',
	  'queryCusDecorationActivity', 'queryCusDecorationByOrderId', 'queryCusDecorationHolonomy', 'queryCusDecorationPayment',
	  'queryCusDecorationPaymentForContract', 'queryCusDecorationPicture', 'queryCusDecorationUser', 'queryCusMaterialPayment',
	  'queryCusPayment', 'queryCusPaymentConfig', 'queryCusPaymentPlatform', 'queryCusProxyPayment',
	  'queryCusSalesPayment', 'queryCusServicePayment', 'queryCusTalking', 'queryCustomerChanceByCcid',
	  'queryCustomerOriginByCsid', 'queryDecoraionReceiptByDrId', 'queryDecorationAccount', 'queryDecorationActivityItem',
	  'queryDecorationBelong', 'queryDecorationContract', 'queryDecorationHolonomy', 'queryDecorationOrderByOrderId',
	  'queryDecorationPaymentByDpid', 'queryDecorationPaymentByOrderId', 'queryDecorationPaymentForNotInitByDrId', 'queryDecorationSchedule',
	  'queryDroup', 'queryEmember', 'queryGroup', 'queryGroupInfoByCode',
	  'queryGroupUser', 'queryMemberCard', 'queryMemberDetail', 'queryPaymentByPaymentId',
	  'queryPaymentByPid', 'queryPaytran', 'queryPaytranByPtid', 'queryPuser',
	  'queryReceiptType', 'querySalesActivityItem', 'querySalesBySid', 'querySalesItemBySid',
	  'querySalesPaymentBySpid', 'querySalesPaymentForNotInitBySrid', 'querySalesRefundsItemByRid', 'querySelectionByOrderId',
	  'querySelectionItemByOrderId', 'queryServicePaymentBySpid', 'queryServicePaymentForNotInitBySrId', 'queryServiceReceiptBySrId',
	  'querySurveyByOrderId', 'querySurveyBySid', 'queryVawardByNo', 'queryVode',
	  'queryVpaymentByNo', 'queryVscoreByUnionId', 'queryVustomerByUnionId', 'rateConstructer',
	  'requestConversation', 'saveWXOpenUnion', 'showImg', 'updateBackground',
	  'updateCircleForPraise', 'updateDroup', 'updateGroup', 'img',
	  'other', 'vodeCusDecoration', 'wxpay'
);

-- ---------- 段3: 补登记未落表接口(NOT EXISTS 幂等; system=1/status=0 与影子收集同口径, name=NULL) ----------
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addCircle', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addCircle');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addEmember', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addEmember');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addFeedback', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addFeedback');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addGroupUser', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addGroupUser');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addProxyPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addProxyPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addVustomer', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addVustomer');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmAddReduce', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmAddReduce');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmDecorationAccount', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmDecorationAccount');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmDecorationActivityItem', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmDecorationActivityItem');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmDecorationPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmDecorationPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmSales', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmSales');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmSalesActivityItem', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmSalesActivityItem');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmSalesPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmSalesPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmSalesRefunds', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmSalesRefunds');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'affirmSelection', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'affirmSelection');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'amountSalesActivityForActivity', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'amountSalesActivityForActivity');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'bindingCusDecoration', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'bindingCusDecoration');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'buildVustomerNet', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'buildVustomerNet');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'confirmApproval', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'confirmApproval');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'confirmCustomerChance', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'confirmCustomerChance');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'confirmCustomerOrigin', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'confirmCustomerOrigin');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'confirmDecorationBelong', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'confirmDecorationBelong');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'confirmDecorationInfo', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'confirmDecorationInfo');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'countCusMaterialPaymentForAmount', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'countCusMaterialPaymentForAmount');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'countCusSalesPaymentForAmount', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'countCusSalesPaymentForAmount');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'countCusServicePaymentForAmount', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'countCusServicePaymentForAmount');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'countVustomerByUnionId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'countVustomerByUnionId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'countVustomerNetByUnionId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'countVustomerNetByUnionId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'deleteVustomer', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'deleteVustomer');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'handleSurvey', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'handleSurvey');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'makeSession', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'makeSession');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'pageCircleByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'pageCircleByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'pageCircleByUnionId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'pageCircleByUnionId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'pageConversation', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'pageConversation');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'pageVscoreRecordByUnionId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'pageVscoreRecordByUnionId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'pickupVscore', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'pickupVscore');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'pollingPaymentContract', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'pollingPaymentContract');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryAddReduceByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryAddReduceByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryAdvancePaymentByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryAdvancePaymentByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryApproval', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryApproval');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryBackground', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryBackground');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryBrandByBid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryBrandByBid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryConstant', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryConstant');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryConstructerByCrid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryConstructerByCrid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryConstructionNodeByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryConstructionNodeByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryConstructionPlanByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryConstructionPlanByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusAdvance', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusAdvance');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusConstructer', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusConstructer');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusConstruction', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusConstruction');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusConstructionDrawing', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusConstructionDrawing');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusConstructionSchedule', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusConstructionSchedule');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecoration', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecoration');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecorationActivity', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecorationActivity');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecorationByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecorationByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecorationHolonomy', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecorationHolonomy');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecorationPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecorationPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecorationPaymentForContract', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecorationPaymentForContract');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecorationPicture', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecorationPicture');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusDecorationUser', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusDecorationUser');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusMaterialPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusMaterialPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusPaymentConfig', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusPaymentConfig');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusPaymentPlatform', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusPaymentPlatform');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusProxyPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusProxyPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusSalesPayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusSalesPayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusServicePayment', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusServicePayment');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCusTalking', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCusTalking');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCustomerChanceByCcid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCustomerChanceByCcid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryCustomerOriginByCsid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryCustomerOriginByCsid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecoraionReceiptByDrId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecoraionReceiptByDrId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationAccount', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationAccount');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationActivityItem', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationActivityItem');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationBelong', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationBelong');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationContract', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationContract');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationHolonomy', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationHolonomy');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationOrderByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationOrderByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationPaymentByDpid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationPaymentByDpid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationPaymentByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationPaymentByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationPaymentForNotInitByDrId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationPaymentForNotInitByDrId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationSchedule', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationSchedule');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDroup', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDroup');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryEmember', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryEmember');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryGroup', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryGroup');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryGroupInfoByCode', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryGroupInfoByCode');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryGroupUser', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryGroupUser');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryMemberCard', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryMemberCard');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryMemberDetail', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryMemberDetail');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryPaymentByPaymentId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryPaymentByPaymentId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryPaymentByPid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryPaymentByPid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryPaytran', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryPaytran');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryPaytranByPtid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryPaytranByPtid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryPuser', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryPuser');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryReceiptType', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryReceiptType');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySalesActivityItem', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySalesActivityItem');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySalesBySid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySalesBySid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySalesItemBySid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySalesItemBySid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySalesPaymentBySpid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySalesPaymentBySpid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySalesPaymentForNotInitBySrid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySalesPaymentForNotInitBySrid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySalesRefundsItemByRid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySalesRefundsItemByRid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySelectionByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySelectionByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySelectionItemByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySelectionItemByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryServicePaymentBySpid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryServicePaymentBySpid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryServicePaymentForNotInitBySrId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryServicePaymentForNotInitBySrId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryServiceReceiptBySrId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryServiceReceiptBySrId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySurveyByOrderId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySurveyByOrderId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'querySurveyBySid', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'querySurveyBySid');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryVawardByNo', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryVawardByNo');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryVode', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryVode');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryVpaymentByNo', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryVpaymentByNo');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryVscoreByUnionId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryVscoreByUnionId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryVustomerByUnionId', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryVustomerByUnionId');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'rateConstructer', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'rateConstructer');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'requestConversation', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'requestConversation');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'saveWXOpenUnion', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'saveWXOpenUnion');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'showImg', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'showImg');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'updateBackground', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateBackground');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'updateCircleForPraise', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateCircleForPraise');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'updateDroup', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateDroup');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'updateGroup', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateGroup');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'img', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'img');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'other', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'other');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'vodeCusDecoration', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'vodeCusDecoration');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'wxpay', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'wxpay');

-- ---------- 段4: 回滚(仅需要时执行) ----------
-- 4a. 存量行按备份恢复原 through/type:
-- UPDATE communion.operation o
-- JOIN bak_operation_applet_20261207_86 b ON b.oid = o.oid
-- SET o.through = b.through, o.type = b.type;
-- 4b. 删除本批新增行(不在备份中的):
-- DELETE FROM communion.operation
-- WHERE oid NOT IN (SELECT oid FROM bak_operation_applet_20261207_86)
--   AND operation IN (
     'addCircle', 'addEmember', 'addFeedback', 'addGroupUser',
     'addProxyPayment', 'addVustomer', 'affirmAddReduce', 'affirmDecorationAccount',
     'affirmDecorationActivityItem', 'affirmDecorationPayment', 'affirmSales', 'affirmSalesActivityItem',
     'affirmSalesPayment', 'affirmSalesRefunds', 'affirmSelection', 'amountSalesActivityForActivity',
     'bindingCusDecoration', 'buildVustomerNet', 'confirmApproval', 'confirmCustomerChance',
     'confirmCustomerOrigin', 'confirmDecorationBelong', 'confirmDecorationInfo', 'countCusMaterialPaymentForAmount',
     'countCusSalesPaymentForAmount', 'countCusServicePaymentForAmount', 'countVustomerByUnionId', 'countVustomerNetByUnionId',
     'deleteVustomer', 'handleSurvey', 'makeSession', 'pageCircleByOrderId',
     'pageCircleByUnionId', 'pageConversation', 'pageVscoreRecordByUnionId', 'pickupVscore',
     'pollingPaymentContract', 'queryAddReduceByOrderId', 'queryAdvancePaymentByOrderId', 'queryApproval',
     'queryBackground', 'queryBrandByBid', 'queryConstant', 'queryConstructerByCrid',
     'queryConstructionNodeByOrderId', 'queryConstructionPlanByOrderId', 'queryCusAdvance', 'queryCusConstructer',
     'queryCusConstruction', 'queryCusConstructionDrawing', 'queryCusConstructionSchedule', 'queryCusDecoration',
     'queryCusDecorationActivity', 'queryCusDecorationByOrderId', 'queryCusDecorationHolonomy', 'queryCusDecorationPayment',
     'queryCusDecorationPaymentForContract', 'queryCusDecorationPicture', 'queryCusDecorationUser', 'queryCusMaterialPayment',
     'queryCusPayment', 'queryCusPaymentConfig', 'queryCusPaymentPlatform', 'queryCusProxyPayment',
     'queryCusSalesPayment', 'queryCusServicePayment', 'queryCusTalking', 'queryCustomerChanceByCcid',
     'queryCustomerOriginByCsid', 'queryDecoraionReceiptByDrId', 'queryDecorationAccount', 'queryDecorationActivityItem',
     'queryDecorationBelong', 'queryDecorationContract', 'queryDecorationHolonomy', 'queryDecorationOrderByOrderId',
     'queryDecorationPaymentByDpid', 'queryDecorationPaymentByOrderId', 'queryDecorationPaymentForNotInitByDrId', 'queryDecorationSchedule',
     'queryDroup', 'queryEmember', 'queryGroup', 'queryGroupInfoByCode',
     'queryGroupUser', 'queryMemberCard', 'queryMemberDetail', 'queryPaymentByPaymentId',
     'queryPaymentByPid', 'queryPaytran', 'queryPaytranByPtid', 'queryPuser',
     'queryReceiptType', 'querySalesActivityItem', 'querySalesBySid', 'querySalesItemBySid',
     'querySalesPaymentBySpid', 'querySalesPaymentForNotInitBySrid', 'querySalesRefundsItemByRid', 'querySelectionByOrderId',
     'querySelectionItemByOrderId', 'queryServicePaymentBySpid', 'queryServicePaymentForNotInitBySrId', 'queryServiceReceiptBySrId',
     'querySurveyByOrderId', 'querySurveyBySid', 'queryVawardByNo', 'queryVode',
     'queryVpaymentByNo', 'queryVscoreByUnionId', 'queryVustomerByUnionId', 'rateConstructer',
     'requestConversation', 'saveWXOpenUnion', 'showImg', 'updateBackground',
     'updateCircleForPraise', 'updateDroup', 'updateGroup', 'img',
     'other', 'vodeCusDecoration', 'wxpay'
--   );

-- ---------- 段5: 验证 ----------
-- 5a. 本批名单全部已登记(期望 123):
-- SELECT COUNT(*) AS registered FROM communion.operation WHERE operation IN (
--   'addCircle', 'addEmember', 'addFeedback', 'addGroupUser',
--   'addProxyPayment', 'addVustomer', 'affirmAddReduce', 'affirmDecorationAccount',
--   'affirmDecorationActivityItem', 'affirmDecorationPayment', 'affirmSales', 'affirmSalesActivityItem',
--   'affirmSalesPayment', 'affirmSalesRefunds', 'affirmSelection', 'amountSalesActivityForActivity',
--   'bindingCusDecoration', 'buildVustomerNet', 'confirmApproval', 'confirmCustomerChance',
--   'confirmCustomerOrigin', 'confirmDecorationBelong', 'confirmDecorationInfo', 'countCusMaterialPaymentForAmount',
--   'countCusSalesPaymentForAmount', 'countCusServicePaymentForAmount', 'countVustomerByUnionId', 'countVustomerNetByUnionId',
--   'deleteVustomer', 'handleSurvey', 'makeSession', 'pageCircleByOrderId',
--   'pageCircleByUnionId', 'pageConversation', 'pageVscoreRecordByUnionId', 'pickupVscore',
--   'pollingPaymentContract', 'queryAddReduceByOrderId', 'queryAdvancePaymentByOrderId', 'queryApproval',
--   'queryBackground', 'queryBrandByBid', 'queryConstant', 'queryConstructerByCrid',
--   'queryConstructionNodeByOrderId', 'queryConstructionPlanByOrderId', 'queryCusAdvance', 'queryCusConstructer',
--   'queryCusConstruction', 'queryCusConstructionDrawing', 'queryCusConstructionSchedule', 'queryCusDecoration',
--   'queryCusDecorationActivity', 'queryCusDecorationByOrderId', 'queryCusDecorationHolonomy', 'queryCusDecorationPayment',
--   'queryCusDecorationPaymentForContract', 'queryCusDecorationPicture', 'queryCusDecorationUser', 'queryCusMaterialPayment',
--   'queryCusPayment', 'queryCusPaymentConfig', 'queryCusPaymentPlatform', 'queryCusProxyPayment',
--   'queryCusSalesPayment', 'queryCusServicePayment', 'queryCusTalking', 'queryCustomerChanceByCcid',
--   'queryCustomerOriginByCsid', 'queryDecoraionReceiptByDrId', 'queryDecorationAccount', 'queryDecorationActivityItem',
--   'queryDecorationBelong', 'queryDecorationContract', 'queryDecorationHolonomy', 'queryDecorationOrderByOrderId',
--   'queryDecorationPaymentByDpid', 'queryDecorationPaymentByOrderId', 'queryDecorationPaymentForNotInitByDrId', 'queryDecorationSchedule',
--   'queryDroup', 'queryEmember', 'queryGroup', 'queryGroupInfoByCode',
--   'queryGroupUser', 'queryMemberCard', 'queryMemberDetail', 'queryPaymentByPaymentId',
--   'queryPaymentByPid', 'queryPaytran', 'queryPaytranByPtid', 'queryPuser',
--   'queryReceiptType', 'querySalesActivityItem', 'querySalesBySid', 'querySalesItemBySid',
--   'querySalesPaymentBySpid', 'querySalesPaymentForNotInitBySrid', 'querySalesRefundsItemByRid', 'querySelectionByOrderId',
--   'querySelectionItemByOrderId', 'queryServicePaymentBySpid', 'queryServicePaymentForNotInitBySrId', 'queryServiceReceiptBySrId',
--   'querySurveyByOrderId', 'querySurveyBySid', 'queryVawardByNo', 'queryVode',
--   'queryVpaymentByNo', 'queryVscoreByUnionId', 'queryVustomerByUnionId', 'rateConstructer',
--   'requestConversation', 'saveWXOpenUnion', 'showImg', 'updateBackground',
--   'updateCircleForPraise', 'updateDroup', 'updateGroup', 'img',
--   'other', 'vodeCusDecoration', 'wxpay'
-- );
-- 5b. 本批接口全部 through=1 AND type=1(期望 = 5a 计数):
-- SELECT COUNT(*) AS pass_typed FROM communion.operation
-- WHERE through = 1 AND type = 1 AND operation IN (
--   'addCircle', 'addEmember', 'addFeedback', 'addGroupUser',
--   'addProxyPayment', 'addVustomer', 'affirmAddReduce', 'affirmDecorationAccount',
--   'affirmDecorationActivityItem', 'affirmDecorationPayment', 'affirmSales', 'affirmSalesActivityItem',
--   'affirmSalesPayment', 'affirmSalesRefunds', 'affirmSelection', 'amountSalesActivityForActivity',
--   'bindingCusDecoration', 'buildVustomerNet', 'confirmApproval', 'confirmCustomerChance',
--   'confirmCustomerOrigin', 'confirmDecorationBelong', 'confirmDecorationInfo', 'countCusMaterialPaymentForAmount',
--   'countCusSalesPaymentForAmount', 'countCusServicePaymentForAmount', 'countVustomerByUnionId', 'countVustomerNetByUnionId',
--   'deleteVustomer', 'handleSurvey', 'makeSession', 'pageCircleByOrderId',
--   'pageCircleByUnionId', 'pageConversation', 'pageVscoreRecordByUnionId', 'pickupVscore',
--   'pollingPaymentContract', 'queryAddReduceByOrderId', 'queryAdvancePaymentByOrderId', 'queryApproval',
--   'queryBackground', 'queryBrandByBid', 'queryConstant', 'queryConstructerByCrid',
--   'queryConstructionNodeByOrderId', 'queryConstructionPlanByOrderId', 'queryCusAdvance', 'queryCusConstructer',
--   'queryCusConstruction', 'queryCusConstructionDrawing', 'queryCusConstructionSchedule', 'queryCusDecoration',
--   'queryCusDecorationActivity', 'queryCusDecorationByOrderId', 'queryCusDecorationHolonomy', 'queryCusDecorationPayment',
--   'queryCusDecorationPaymentForContract', 'queryCusDecorationPicture', 'queryCusDecorationUser', 'queryCusMaterialPayment',
--   'queryCusPayment', 'queryCusPaymentConfig', 'queryCusPaymentPlatform', 'queryCusProxyPayment',
--   'queryCusSalesPayment', 'queryCusServicePayment', 'queryCusTalking', 'queryCustomerChanceByCcid',
--   'queryCustomerOriginByCsid', 'queryDecoraionReceiptByDrId', 'queryDecorationAccount', 'queryDecorationActivityItem',
--   'queryDecorationBelong', 'queryDecorationContract', 'queryDecorationHolonomy', 'queryDecorationOrderByOrderId',
--   'queryDecorationPaymentByDpid', 'queryDecorationPaymentByOrderId', 'queryDecorationPaymentForNotInitByDrId', 'queryDecorationSchedule',
--   'queryDroup', 'queryEmember', 'queryGroup', 'queryGroupInfoByCode',
--   'queryGroupUser', 'queryMemberCard', 'queryMemberDetail', 'queryPaymentByPaymentId',
--   'queryPaymentByPid', 'queryPaytran', 'queryPaytranByPtid', 'queryPuser',
--   'queryReceiptType', 'querySalesActivityItem', 'querySalesBySid', 'querySalesItemBySid',
--   'querySalesPaymentBySpid', 'querySalesPaymentForNotInitBySrid', 'querySalesRefundsItemByRid', 'querySelectionByOrderId',
--   'querySelectionItemByOrderId', 'queryServicePaymentBySpid', 'queryServicePaymentForNotInitBySrId', 'queryServiceReceiptBySrId',
--   'querySurveyByOrderId', 'querySurveyBySid', 'queryVawardByNo', 'queryVode',
--   'queryVpaymentByNo', 'queryVscoreByUnionId', 'queryVustomerByUnionId', 'rateConstructer',
--   'requestConversation', 'saveWXOpenUnion', 'showImg', 'updateBackground',
--   'updateCircleForPraise', 'updateDroup', 'updateGroup', 'img',
--   'other', 'vodeCusDecoration', 'wxpay'
-- );
-- 5c. 抽查关键行:
-- SELECT operation, name, through, type, status FROM communion.operation
-- WHERE operation IN ('queryVode','makeSession','queryCusDecoration','wxpay','img','other','queryGroupInfoByCode','saveWXOpenUnion');
-- 5d. 对照 84 号段4a: 全表 through=1 总数应 = 84 白名单数 + 本批新增/恢复数(无第三方混入):
