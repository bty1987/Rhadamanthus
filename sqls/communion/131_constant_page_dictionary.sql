-- ============================================================================
-- 131_constant_page_dictionary.sql
-- ============================================================================
-- 用途: 页面JS中写死的业务字典补录到 communion.constant, 共 34 组 154 行; 键值取自后端 PO 常量, 文案取自页面现有显示
-- 影响: 只增不改。已按线上字典(2027-01-01 queryConstant.do)核对: 售后状态、活动物品类型、结算扣款类型线上已有部分键, 只补缺的键, 文案沿用线上说法; 其余分组线上均没有;
--       页面改用字典的前端改动须在本脚本执行之后发布, 否则取不到字典页面会报错
-- 幂等: 同 module/clazz/type/key 已存在则跳过, 不覆盖线上已有文案, 可重复执行
-- 生效: 直接写库不会清服务端缓存, 最长约 5 分钟后新登录的用户生效
-- 回滚: 按段2 各行的 module/clazz/type/key 逐行删除; 售后状态、活动物品类型、结算扣款类型线上原本有数据, 不可整组删除
-- ============================================================================

-- ---------- 段1: 执行前核对(期望 27 行: customerAfterSales.status 的 0-8, activityItem.type 的 0/1/2/10/20/30/31, balanceCutpay.type 的 2-12) ----------
SELECT module, clazz, type, field, `key`, value, status FROM communion.constant
WHERE (module='approval' AND clazz='approvalFlowNode' AND type='approverRule')
    OR (module='approval' AND clazz='approvalFlowNode' AND type='nodeType')
    OR (module='approval' AND clazz='approvalFlowNode' AND type='rejectStrategy')
    OR (module='balance' AND clazz='balanceCutpay' AND type='type')
    OR (module='customer' AND clazz='customerAccount' AND type='type')
    OR (module='customer' AND clazz='customerAfterSales' AND type='priority')
    OR (module='customer' AND clazz='customerAfterSales' AND type='status')
    OR (module='customer' AND clazz='customerAfterSales' AND type='type')
    OR (module='customer' AND clazz='customerAfterSalesRecord' AND type='type')
    OR (module='customer' AND clazz='customerAfterSalesRef' AND type='type')
    OR (module='customer' AND clazz='customerCityProperRule' AND type='type')
    OR (module='data' AND clazz='aoods' AND type='deliveryFlag')
    OR (module='data' AND clazz='decorationBusitype' AND type='isMember')
    OR (module='data' AND clazz='quotationVersion' AND type='relateFlag')
    OR (module='data' AND clazz='quotationVersion' AND type='split')
    OR (module='data' AND clazz='signet' AND type='provider')
    OR (module='information' AND clazz='activityItem' AND type='type')
    OR (module='information' AND clazz='activityRule' AND type='ruleType')
    OR (module='inventory' AND clazz='accessories' AND type='assignFlag')
    OR (module='inventory' AND clazz='purchase' AND type='balanceStatus')
    OR (module='personel' AND clazz='userRequire' AND type='status')
    OR (module='personel' AND clazz='userRequire' AND type='type')
    OR (module='quotation' AND clazz='normChangeRecord' AND type='changeType')
    OR (module='quotation' AND clazz='normChangeRecord' AND type='type')
    OR (module='quotation' AND clazz='normtimeItem' AND type='normtype')
    OR (module='quotation' AND clazz='normtimeItem' AND type='type')
    OR (module='quotation' AND clazz='normtion' AND type='lockStatus')
    OR (module='quotation' AND clazz='normtion' AND type='split')
    OR (module='sales' AND clazz='oalesRecord' AND type='type')
    OR (module='sales' AND clazz='salesOperate' AND type='type')
    OR (module='sales' AND clazz='salesPostFollowup' AND type='item')
    OR (module='sales' AND clazz='salesPostFollowup' AND type='way')
    OR (module='sales' AND clazz='salesPreFollowup' AND type='item')
    OR (module='sales' AND clazz='salesPreFollowup' AND type='way')
ORDER BY module, clazz, type, CAST(`key` AS SIGNED);

-- ---------- 段2: 补录 ----------
-- 定额工时项来源: constant.quotation().normtimeItem.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '报价(定额工时项来源)', 'quotation', 'normtimeItem', 'type', 'TYPE_OFFER_INT', '0', '报价', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtimeItem' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '拓展(定额工时项来源)', 'quotation', 'normtimeItem', 'type', 'TYPE_EXPAND_INT', '1', '拓展', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtimeItem' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '增减(定额工时项来源)', 'quotation', 'normtimeItem', 'type', 'TYPE_ADDCUT_INT', '2', '增减', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtimeItem' AND type='type' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '定额(定额工时项来源)', 'quotation', 'normtimeItem', 'type', 'TYPE_QUOTA_INT', '3', '定额', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtimeItem' AND type='type' AND `key`='3');

-- 定额工时项类型: constant.quotation().normtimeItem.normtype
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '工时(定额工时项类型)', 'quotation', 'normtimeItem', 'normtype', 'NORMTYPE_WORKDAYS_INT', '0', '工时', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtimeItem' AND type='normtype' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '附加(定额工时项类型)', 'quotation', 'normtimeItem', 'normtype', 'NORMTYPE_ADD_INT', '1', '附加', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtimeItem' AND type='normtype' AND `key`='1');

-- 定额单拆单标识: constant.quotation().normtion.split
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '未拆单(定额单拆单标识)', 'quotation', 'normtion', 'split', 'SPLIT_NONE_INT', '0', '未拆单', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtion' AND type='split' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '已拆单(定额单拆单标识)', 'quotation', 'normtion', 'split', 'SPLIT_LOCKED_INT', '1', '已拆单', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtion' AND type='split' AND `key`='1');

-- 定额单锁定状态: constant.quotation().normtion.lockStatus
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '未锁定(定额单锁定状态)', 'quotation', 'normtion', 'lockStatus', 'LOCK_STATUS_INIT_INT', '0', '未锁定', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtion' AND type='lockStatus' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '已锁定(定额单锁定状态)', 'quotation', 'normtion', 'lockStatus', 'LOCK_STATUS_LOCKED_INT', '1', '已锁定', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normtion' AND type='lockStatus' AND `key`='1');

-- 定额变更类型: constant.quotation().normChangeRecord.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '增减项制作(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_ADDREDUCE_MAKE_INT', '1', '增减项制作', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '增减项删除(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_ADDREDUCE_DELETE_INT', '2', '增减项删除', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '定材浮动额(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_NOODS_SURPLUS_INT', '3', '定材浮动额', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '节点工费浮动(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_SCHEDULE_NORM_INT', '4', '节点工费浮动', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '下定材增删/重算(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_NORMOODITEM_INT', '5', '下定材增删/重算', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='5');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '定额单开关(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_NORMTION_STATUS_INT', '6', '定额单开关', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='6');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '辅材绑定额(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_AOODS_NORM_INT', '7', '辅材绑定额', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='7');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '报价项定额关联(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_QUOTATIONITEM_QFID_INT', '8', '报价项定额关联', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='8');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '报价明细换绑报价项(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_QUOTATIONFUNCTIONAREAITEM_QIID_INT', '9', '报价明细换绑报价项', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='9');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '增减明细换绑报价项(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_ADDREDUCEITEM_QIID_INT', '10', '增减明细换绑报价项', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='10');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '工费项数量修改(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_NORMRICEITEM_NUM_INT', '11', '工费项数量修改', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='11');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '工时项数量修改(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_NORMTIMEITEM_NUM_INT', '12', '工时项数量修改', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='12');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '拆单锁定/回退(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_NORMTION_SPLIT_INT', '13', '拆单锁定/回退', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='13');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '定材绑定(定额变更类型)', 'quotation', 'normChangeRecord', 'type', 'TYPE_NOODS_BIND_INT', '14', '定材绑定', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='type' AND `key`='14');

-- 定额变更动作: constant.quotation().normChangeRecord.changeType
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '添加(定额变更动作)', 'quotation', 'normChangeRecord', 'changeType', 'CHANGETYPE_ADD_INT', '1', '添加', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='changeType' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '修改(定额变更动作)', 'quotation', 'normChangeRecord', 'changeType', 'CHANGETYPE_UPDATE_INT', '2', '修改', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='changeType' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '删除(定额变更动作)', 'quotation', 'normChangeRecord', 'changeType', 'CHANGETYPE_DELETE_INT', '3', '删除', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='changeType' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '绑定(定额变更动作)', 'quotation', 'normChangeRecord', 'changeType', 'CHANGETYPE_BIND_INT', '4', '绑定', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='changeType' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '解绑(定额变更动作)', 'quotation', 'normChangeRecord', 'changeType', 'CHANGETYPE_UNBIND_INT', '5', '解绑', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='changeType' AND `key`='5');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '启用(定额变更动作)', 'quotation', 'normChangeRecord', 'changeType', 'CHANGETYPE_ENABLE_INT', '6', '启用', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='changeType' AND `key`='6');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '禁用(定额变更动作)', 'quotation', 'normChangeRecord', 'changeType', 'CHANGETYPE_DISABLE_INT', '7', '禁用', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='quotation' AND clazz='normChangeRecord' AND type='changeType' AND `key`='7');

-- 报价版本拆单标识: constant.data().quotationVersion.split
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '未拆单(报价版本拆单标识)', 'data', 'quotationVersion', 'split', 'SPLIT_NONE_INT', '0', '未拆单', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='quotationVersion' AND type='split' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '已拆单(报价版本拆单标识)', 'data', 'quotationVersion', 'split', 'SPLIT_YES_INT', '1', '已拆单', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='quotationVersion' AND type='split' AND `key`='1');

-- 报价版本关联标识: constant.data().quotationVersion.relateFlag
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '自由(报价版本关联标识)', 'data', 'quotationVersion', 'relateFlag', 'RELATEFLAG_FREE_INT', '0', '自由', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='quotationVersion' AND type='relateFlag' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '必须关联(报价版本关联标识)', 'data', 'quotationVersion', 'relateFlag', 'RELATEFLAG_REQUIRE_INT', '1', '必须关联', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='quotationVersion' AND type='relateFlag' AND `key`='1');

-- 电子签厂商: constant.data().signet.provider
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '法大大(电子签厂商)', 'data', 'signet', 'provider', 'PROVIDER_FADADA_INT', '1', '法大大', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='signet' AND type='provider' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT 'e签宝(电子签厂商)', 'data', 'signet', 'provider', 'PROVIDER_ESIGN_INT', '2', 'e签宝', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='signet' AND type='provider' AND `key`='2');

-- 业务类型会员标识: constant.data().decorationBusitype.isMember
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '通用(业务类型会员标识)', 'data', 'decorationBusitype', 'isMember', 'ISMEMBER_COMMON_INT', '0', '通用', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='decorationBusitype' AND type='isMember' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '会员(业务类型会员标识)', 'data', 'decorationBusitype', 'isMember', 'ISMEMBER_MEMBER_INT', '1', '会员', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='decorationBusitype' AND type='isMember' AND `key`='1');

-- 辅材配送标识: constant.data().aoods.deliveryFlag
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '自配(辅材配送标识)', 'data', 'aoods', 'deliveryFlag', 'DELIVERY_NO_INT', '0', '自配', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='aoods' AND type='deliveryFlag' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '配送(辅材配送标识)', 'data', 'aoods', 'deliveryFlag', 'DELIVERY_YES_INT', '1', '配送', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='data' AND clazz='aoods' AND type='deliveryFlag' AND `key`='1');

-- 审批节点类型: constant.approval().approvalFlowNode.nodeType
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '串行(审批节点类型)', 'approval', 'approvalFlowNode', 'nodeType', 'NODE_TYPE_SERIAL_INT', '1', '串行', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='nodeType' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '并签(审批节点类型)', 'approval', 'approvalFlowNode', 'nodeType', 'NODE_TYPE_COUNTERSIGN_INT', '2', '并签', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='nodeType' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '或签(审批节点类型)', 'approval', 'approvalFlowNode', 'nodeType', 'NODE_TYPE_ORSIGN_INT', '3', '或签', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='nodeType' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '会签(审批节点类型)', 'approval', 'approvalFlowNode', 'nodeType', 'NODE_TYPE_RATIO_INT', '4', '会签', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='nodeType' AND `key`='4');

-- 审批人规则: constant.approval().approvalFlowNode.approverRule
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '指定人(审批人规则)', 'approval', 'approvalFlowNode', 'approverRule', 'APPROVER_RULE_DESIGNATED_INT', '0', '指定人', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='approverRule' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '直属上级(审批人规则)', 'approval', 'approvalFlowNode', 'approverRule', 'APPROVER_RULE_LEADER_INT', '1', '直属上级', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='approverRule' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '部门负责人(审批人规则)', 'approval', 'approvalFlowNode', 'approverRule', 'APPROVER_RULE_DEPT_MANAGER_INT', '2', '部门负责人', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='approverRule' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '角色(审批人规则)', 'approval', 'approvalFlowNode', 'approverRule', 'APPROVER_RULE_ROLE_INT', '3', '角色', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='approverRule' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '自选(审批人规则)', 'approval', 'approvalFlowNode', 'approverRule', 'APPROVER_RULE_SELF_SELECT_INT', '4', '自选', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='approverRule' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '表达式(审批人规则)', 'approval', 'approvalFlowNode', 'approverRule', 'APPROVER_RULE_EXPRESSION_INT', '5', '表达式', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='approverRule' AND `key`='5');

-- 审批驳回策略: constant.approval().approvalFlowNode.rejectStrategy
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '整体驳回(审批驳回策略)', 'approval', 'approvalFlowNode', 'rejectStrategy', 'REJECT_TERMINAL_INT', '0', '整体驳回', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='rejectStrategy' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '回退上一节点(审批驳回策略)', 'approval', 'approvalFlowNode', 'rejectStrategy', 'REJECT_TO_PREV_INT', '1', '回退上一节点', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='rejectStrategy' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '回退发起人(审批驳回策略)', 'approval', 'approvalFlowNode', 'rejectStrategy', 'REJECT_TO_INITIATOR_INT', '2', '回退发起人', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='approval' AND clazz='approvalFlowNode' AND type='rejectStrategy' AND `key`='2');

-- 售后类型: constant.customer().customerAfterSales.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '反馈(售后类型)', 'customer', 'customerAfterSales', 'type', 'TYPE_FEEDBACK_INT', '0', '反馈', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '投诉(售后类型)', 'customer', 'customerAfterSales', 'type', 'TYPE_COMPLAINT_INT', '1', '投诉', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '报修(售后类型)', 'customer', 'customerAfterSales', 'type', 'TYPE_AEPAIR_INT', '2', '报修', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='type' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '维修(售后类型)', 'customer', 'customerAfterSales', 'type', 'TYPE_REPAIR_INT', '3', '维修', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='type' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '建议(售后类型)', 'customer', 'customerAfterSales', 'type', 'TYPE_ADVICE_INT', '4', '建议', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='type' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '表扬(售后类型)', 'customer', 'customerAfterSales', 'type', 'TYPE_PRAISE_INT', '5', '表扬', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='type' AND `key`='5');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '退款(售后类型)', 'customer', 'customerAfterSales', 'type', 'TYPE_REFUND_INT', '6', '退款', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='type' AND `key`='6');

-- 售后优先级: constant.customer().customerAfterSales.priority
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '普通(售后优先级)', 'customer', 'customerAfterSales', 'priority', 'PRIORITY_COMMON_INT', '0', '普通', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='priority' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '重要(售后优先级)', 'customer', 'customerAfterSales', 'priority', 'PRIORITY_IMPORTANT_INT', '1', '重要', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='priority' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '紧急(售后优先级)', 'customer', 'customerAfterSales', 'priority', 'PRIORITY_URGENT_INT', '2', '紧急', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='priority' AND `key`='2');

-- 售后状态: constant.customer().customerAfterSales.status
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '升级(售后状态)', 'customer', 'customerAfterSales', 'status', 'STATUS_UPGRADE_INT', '9', '升级', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='status' AND `key`='9');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '重开(售后状态)', 'customer', 'customerAfterSales', 'status', 'STATUS_REOPEN_INT', '10', '重开', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSales' AND type='status' AND `key`='10');

-- 结算扣款类型: constant.balance().balanceCutpay.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '扣款(结算扣款类型)', 'balance', 'balanceCutpay', 'type', 'TYPE_CUTPAY_INT', '0', '扣款', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='balance' AND clazz='balanceCutpay' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '返款(结算扣款类型)', 'balance', 'balanceCutpay', 'type', 'TYPE_UNCUTPAY_INT', '1', '返款', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='balance' AND clazz='balanceCutpay' AND type='type' AND `key`='1');

-- 活动物品类型: constant.information().activityItem.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '限额物品(活动物品类型)', 'information', 'activityItem', 'type', 'TYPE_COST_THING_INT', '11', '限额物品', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='information' AND clazz='activityItem' AND type='type' AND `key`='11');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '限额红包(活动物品类型)', 'information', 'activityItem', 'type', 'TYPE_COST_REDPACKAGE_INT', '12', '限额红包', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='information' AND clazz='activityItem' AND type='type' AND `key`='12');

-- 外销单操作类型: constant.sales().oalesRecord.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '新增(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_ADD', '1', '新增', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '更新(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_UPDATE', '2', '更新', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '提交(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_SUBMIT', '3', '提交', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '取消(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_CANCEL', '4', '取消', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '确认(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_CONFIRM', '5', '确认', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='5');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '驳回(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_REJECT', '6', '驳回', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='6');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '复核(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_CHECK', '7', '复核', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='7');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '完结(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_FINISH', '8', '完结', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='8');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '废单(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_ABATE', '9', '废单', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='9');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '退款(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_REFUND', '10', '退款', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='10');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '删除(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_DELETE', '11', '删除', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='11');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '活动标记(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_ACTIVITY', '12', '活动标记', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='12');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '新增支付(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_ADD_PAY', '13', '新增支付', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='13');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '更新支付(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_UPDATE_PAY', '14', '更新支付', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='14');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '删除支付(外销单操作类型)', 'sales', 'oalesRecord', 'type', 'TYPE_DELETE_PAY', '15', '删除支付', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='oalesRecord' AND type='type' AND `key`='15');

-- 售后记录类型: constant.customer().customerAfterSalesRecord.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '创建(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_CREATE_INT', '0', '创建', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '接收(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_RECEIVE_INT', '1', '接收', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '派工(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_DISPATCH_INT', '2', '派工', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '处理(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_HANDLE_INT', '3', '处理', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '转交(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_TRAN_INT', '4', '转交', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '完成(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_FINISH_INT', '5', '完成', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='5');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '关闭(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_CLOSE_INT', '6', '关闭', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='6');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '取消(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_CANCEL_INT', '7', '取消', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='7');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '挂起(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_HOLD_INT', '8', '挂起', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='8');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '升级(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_UPGRADE_INT', '9', '升级', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='9');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '重开(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_REOPEN_INT', '10', '重开', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='10');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '备注(售后记录类型)', 'customer', 'customerAfterSalesRecord', 'type', 'TYPE_COMMENT_INT', '11', '备注', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRecord' AND type='type' AND `key`='11');

-- 售后关联类型: constant.customer().customerAfterSalesRef.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '反馈(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_FEEDBACK_INT', '0', '反馈', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '反馈投诉(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_FEEDBACK_COMPLAINT_INT', '1', '反馈投诉', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '反馈维修(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_FEEDBACK_GUARANTEE_INT', '2', '反馈维修', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '老维修(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_AEPAIR_INT', '3', '老维修', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '维修(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_REPAIR_INT', '4', '维修', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '投诉(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_COMPLAIN_INT', '5', '投诉', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='5');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '投诉明细(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_COMPLAINT_INT', '6', '投诉明细', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='6');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '回访(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_REVISIT_INT', '7', '回访', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='7');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '调研(售后关联类型)', 'customer', 'customerAfterSalesRef', 'type', 'TYPE_SURVEY_INT', '8', '调研', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAfterSalesRef' AND type='type' AND `key`='8');

-- 城区规则类型: constant.customer().customerCityProperRule.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '城区→公司(城区规则类型)', 'customer', 'customerCityProperRule', 'type', 'TYPE_COMPANY_INT', '0', '城区→公司', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerCityProperRule' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '城区→部门(城区规则类型)', 'customer', 'customerCityProperRule', 'type', 'TYPE_DEPT_INT', '1', '城区→部门', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerCityProperRule' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '城区→设计师(城区规则类型)', 'customer', 'customerCityProperRule', 'type', 'TYPE_USER_INT', '2', '城区→设计师', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerCityProperRule' AND type='type' AND `key`='2');

-- 客户账户类型: constant.customer().customerAccount.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '对私(客户账户类型)', 'customer', 'customerAccount', 'type', 'TYPE_PRIVATE', '0', '对私', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAccount' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '对公(客户账户类型)', 'customer', 'customerAccount', 'type', 'TYPE_PUBLIC', '1', '对公', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='customer' AND clazz='customerAccount' AND type='type' AND `key`='1');

-- 辅材配送进度: constant.inventory().accessories.assignFlag
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '自配送(辅材配送进度)', 'inventory', 'accessories', 'assignFlag', 'ASSIGNFLAG_INIT_INT', '0', '自配送', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='inventory' AND clazz='accessories' AND type='assignFlag' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '需配送(辅材配送进度)', 'inventory', 'accessories', 'assignFlag', 'ASSIGNFLAG_MARKED_INT', '1', '需配送', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='inventory' AND clazz='accessories' AND type='assignFlag' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '已分配(辅材配送进度)', 'inventory', 'accessories', 'assignFlag', 'ASSIGNFLAG_ASSIGNED_INT', '2', '已分配', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='inventory' AND clazz='accessories' AND type='assignFlag' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '已到货(辅材配送进度)', 'inventory', 'accessories', 'assignFlag', 'ASSIGNFLAG_RECEIVED_INT', '3', '已到货', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='inventory' AND clazz='accessories' AND type='assignFlag' AND `key`='3');

-- 采购单结算状态: constant.inventory().purchase.balanceStatus
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '初始(采购单结算状态)', 'inventory', 'purchase', 'balanceStatus', 'BALANCESTATUS_INIT_INT', '0', '初始', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='inventory' AND clazz='purchase' AND type='balanceStatus' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '已结算(采购单结算状态)', 'inventory', 'purchase', 'balanceStatus', 'BALANCESTATUS_BALANCE_INT', '1', '已结算', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='inventory' AND clazz='purchase' AND type='balanceStatus' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '已完结(采购单结算状态)', 'inventory', 'purchase', 'balanceStatus', 'BALANCESTATUS_FINISH_INT', '2', '已完结', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='inventory' AND clazz='purchase' AND type='balanceStatus' AND `key`='2');

-- 人员需求类型: constant.personel().userRequire.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '招聘(人员需求类型)', 'personel', 'userRequire', 'type', 'TYPE_RECRUIT_INT', '0', '招聘', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='personel' AND clazz='userRequire' AND type='type' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '培训(人员需求类型)', 'personel', 'userRequire', 'type', 'TYPE_TRAIN_INT', '1', '培训', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='personel' AND clazz='userRequire' AND type='type' AND `key`='1');

-- 人员需求状态: constant.personel().userRequire.status
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '初始(人员需求状态)', 'personel', 'userRequire', 'status', 'STATUS_INIT_INT', '0', '初始', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='personel' AND clazz='userRequire' AND type='status' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '通过(人员需求状态)', 'personel', 'userRequire', 'status', 'STATUS_THROUGH_INT', '1', '通过', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='personel' AND clazz='userRequire' AND type='status' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '拒绝(人员需求状态)', 'personel', 'userRequire', 'status', 'STATUS_REFUSED_INT', '2', '拒绝', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='personel' AND clazz='userRequire' AND type='status' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '完成(人员需求状态)', 'personel', 'userRequire', 'status', 'STATUS_COMPLETE_INT', '3', '完成', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='personel' AND clazz='userRequire' AND type='status' AND `key`='3');

-- 销售单操作类型: constant.sales().salesOperate.type
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '废单(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_TERMINAL_INT', '1', '废单', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '恢复(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_ADVANCE_INT', '2', '恢复', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '完结(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_FINISH_INT', '3', '完结', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '反付款(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_UNPAY_INT', '4', '反付款', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='4');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '归属变更(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_BELONG_INT', '5', '归属变更', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='5');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '活动标记(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_ACTIVITY_INT', '6', '活动标记', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='6');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '删明细(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_DELETE_ITEM_INT', '7', '删明细', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='7');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '明细结算改(销售单操作类型)', 'sales', 'salesOperate', 'type', 'TYPE_ITEM_BALANCE_INT', '8', '明细结算改', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesOperate' AND type='type' AND `key`='8');

-- 售前跟进事项: constant.sales().salesPreFollowup.item
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '意向沟通(售前跟进事项)', 'sales', 'salesPreFollowup', 'item', 'ITEM_INTENTION_INT', '0', '意向沟通', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='item' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '品牌到店(售前跟进事项)', 'sales', 'salesPreFollowup', 'item', 'ITEM_VISIT_INT', '1', '品牌到店', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='item' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '方案比价(售前跟进事项)', 'sales', 'salesPreFollowup', 'item', 'ITEM_COMPARE_INT', '2', '方案比价', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='item' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '其他(售前跟进事项)', 'sales', 'salesPreFollowup', 'item', 'ITEM_OTHER_INT', '9', '其他', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='item' AND `key`='9');

-- 售前跟进方式: constant.sales().salesPreFollowup.way
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '电话(售前跟进方式)', 'sales', 'salesPreFollowup', 'way', 'WAY_PHONE_INT', '0', '电话', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='way' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '微信(售前跟进方式)', 'sales', 'salesPreFollowup', 'way', 'WAY_WECHAT_INT', '1', '微信', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='way' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '到店接待(售前跟进方式)', 'sales', 'salesPreFollowup', 'way', 'WAY_RECEPTION_INT', '2', '到店接待', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='way' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '上门(售前跟进方式)', 'sales', 'salesPreFollowup', 'way', 'WAY_ONSITE_INT', '3', '上门', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='way' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '其他(售前跟进方式)', 'sales', 'salesPreFollowup', 'way', 'WAY_OTHER_INT', '9', '其他', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPreFollowup' AND type='way' AND `key`='9');

-- 售后跟进事项: constant.sales().salesPostFollowup.item
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '配送协调(售后跟进事项)', 'sales', 'salesPostFollowup', 'item', 'ITEM_DELIVERY_INT', '0', '配送协调', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='item' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '安装服务(售后跟进事项)', 'sales', 'salesPostFollowup', 'item', 'ITEM_INSTALL_INT', '1', '安装服务', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='item' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '客户回访(售后跟进事项)', 'sales', 'salesPostFollowup', 'item', 'ITEM_RETURNVISIT_INT', '2', '客户回访', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='item' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '投诉处理(售后跟进事项)', 'sales', 'salesPostFollowup', 'item', 'ITEM_COMPLAINT_INT', '3', '投诉处理', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='item' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '其他(售后跟进事项)', 'sales', 'salesPostFollowup', 'item', 'ITEM_OTHER_INT', '9', '其他', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='item' AND `key`='9');

-- 售后跟进方式: constant.sales().salesPostFollowup.way
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '电话(售后跟进方式)', 'sales', 'salesPostFollowup', 'way', 'WAY_PHONE_INT', '0', '电话', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='way' AND `key`='0');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '微信(售后跟进方式)', 'sales', 'salesPostFollowup', 'way', 'WAY_WECHAT_INT', '1', '微信', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='way' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '上门(售后跟进方式)', 'sales', 'salesPostFollowup', 'way', 'WAY_ONSITE_INT', '2', '上门', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='way' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '其他(售后跟进方式)', 'sales', 'salesPostFollowup', 'way', 'WAY_OTHER_INT', '9', '其他', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='sales' AND clazz='salesPostFollowup' AND type='way' AND `key`='9');

-- 活动规则类型: constant.information().activityRule.ruleType
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '签约赠(活动规则类型)', 'information', 'activityRule', 'ruleType', 'RULETYPE_SIGN_INT', '1', '签约赠', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='information' AND clazz='activityRule' AND type='ruleType' AND `key`='1');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '预存每满(活动规则类型)', 'information', 'activityRule', 'ruleType', 'RULETYPE_EVERY_INT', '2', '预存每满', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='information' AND clazz='activityRule' AND type='ruleType' AND `key`='2');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '预存阶梯(活动规则类型)', 'information', 'activityRule', 'ruleType', 'RULETYPE_LADDER_INT', '3', '预存阶梯', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='information' AND clazz='activityRule' AND type='ruleType' AND `key`='3');
INSERT INTO communion.constant (name, module, clazz, type, field, `key`, value, status) SELECT '场外款并入(活动规则类型)', 'information', 'activityRule', 'ruleType', 'RULETYPE_OALES_MERGE_INT', '4', '场外款并入', 0 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module='information' AND clazz='activityRule' AND type='ruleType' AND `key`='4');

-- ---------- 段3: 验证(应 34 行) ----------
SELECT module, clazz, type, COUNT(*) AS num FROM communion.constant
WHERE (module='approval' AND clazz='approvalFlowNode' AND type='approverRule')
    OR (module='approval' AND clazz='approvalFlowNode' AND type='nodeType')
    OR (module='approval' AND clazz='approvalFlowNode' AND type='rejectStrategy')
    OR (module='balance' AND clazz='balanceCutpay' AND type='type')
    OR (module='customer' AND clazz='customerAccount' AND type='type')
    OR (module='customer' AND clazz='customerAfterSales' AND type='priority')
    OR (module='customer' AND clazz='customerAfterSales' AND type='status')
    OR (module='customer' AND clazz='customerAfterSales' AND type='type')
    OR (module='customer' AND clazz='customerAfterSalesRecord' AND type='type')
    OR (module='customer' AND clazz='customerAfterSalesRef' AND type='type')
    OR (module='customer' AND clazz='customerCityProperRule' AND type='type')
    OR (module='data' AND clazz='aoods' AND type='deliveryFlag')
    OR (module='data' AND clazz='decorationBusitype' AND type='isMember')
    OR (module='data' AND clazz='quotationVersion' AND type='relateFlag')
    OR (module='data' AND clazz='quotationVersion' AND type='split')
    OR (module='data' AND clazz='signet' AND type='provider')
    OR (module='information' AND clazz='activityItem' AND type='type')
    OR (module='information' AND clazz='activityRule' AND type='ruleType')
    OR (module='inventory' AND clazz='accessories' AND type='assignFlag')
    OR (module='inventory' AND clazz='purchase' AND type='balanceStatus')
    OR (module='personel' AND clazz='userRequire' AND type='status')
    OR (module='personel' AND clazz='userRequire' AND type='type')
    OR (module='quotation' AND clazz='normChangeRecord' AND type='changeType')
    OR (module='quotation' AND clazz='normChangeRecord' AND type='type')
    OR (module='quotation' AND clazz='normtimeItem' AND type='normtype')
    OR (module='quotation' AND clazz='normtimeItem' AND type='type')
    OR (module='quotation' AND clazz='normtion' AND type='lockStatus')
    OR (module='quotation' AND clazz='normtion' AND type='split')
    OR (module='sales' AND clazz='oalesRecord' AND type='type')
    OR (module='sales' AND clazz='salesOperate' AND type='type')
    OR (module='sales' AND clazz='salesPostFollowup' AND type='item')
    OR (module='sales' AND clazz='salesPostFollowup' AND type='way')
    OR (module='sales' AND clazz='salesPreFollowup' AND type='item')
    OR (module='sales' AND clazz='salesPreFollowup' AND type='way')
GROUP BY module, clazz, type ORDER BY module, clazz, type;
