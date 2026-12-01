-- =====================================================================
-- 64号: approvalbelongtranitem 加 ouid 列(移交人明细级)
-- =====================================================================
-- 用途:
--   移交审批合批改造: 一张审批包裹全部调整明细(原按移交人一人一张, 现合批一张);
--   移交人维度从主表 approvalbelongtran.ouid 下放到明细级 item.ouid。
--   主表 ouid/tranType 保留为首批明细推导值(兼容旧展示), 物化逻辑(approveForBelongTran)
--   按 (orderId|belongType|ouid) 分组, 移交人取明细 ouid。
--
-- 前置条件:
--   - approval.approvalbelongtranitem 表存在(60号建表);
--   - 配套 jar: approval-8.3.031(合批提交/物化逻辑) 与前端 decoration4belong.js 同批;
--   - 存量在途审批: 旧明细 ouid=0(默认值), 若部署时有在途移交审批, 通过物化将按 ouid=0 找不到
--     移交人行而失败——部署前确认无在途 BELONG_TRAN 审批(或等其处理完再部署)。
--     存量已完成审批不受影响(已物化)。
--
-- 幂等性: MySQL5.6 无 IF NOT EXISTS, 重复执行报1060=列已存在, 跳过即可。
--
-- 回滚方式(仅当需要撤销功能时; 有数据后不可回滚):
--   ALTER TABLE approval.approvalbelongtranitem DROP COLUMN ouid;
--
-- 验证语句:
--   SHOW COLUMNS FROM approval.approvalbelongtranitem LIKE 'ouid';
--   SELECT COUNT(*) FROM approval.approvalbelongtranitem WHERE ouid = 0;  -- 上线后新明细应>0计数为0增长
-- =====================================================================

ALTER TABLE approval.approvalbelongtranitem ADD COLUMN ouid INT(11) NOT NULL DEFAULT 0 COMMENT '移交人uid(合批审批明细级)';

-- ---------- 验证 ----------
SHOW COLUMNS FROM approval.approvalbelongtranitem LIKE 'ouid';
