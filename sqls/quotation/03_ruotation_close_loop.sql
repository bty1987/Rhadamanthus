-- =============================================================================
-- 03_ruotation_close_loop.sql —— 退报单闭环: 终止硬约束线上开关 + 手动作废按钮
-- 日期: 2026-12-20
-- 前置: docs/10-指南手册/RUOTATION_UPGRADE.sql 已执行(ruotation.status 列 / 页面配置 name=ruotation)
--       🔴 2026-09 核查时生产未执行该脚本, 本脚本执行前务必先确认
-- 口径(用户 2026-12-20 拍板):
--   1) 退款硬约束走线上开关: RUOTATION_TERMINAL_HARD=1 时
--        - 提交终止审批: 必须已有编辑中退报单(否则 200150)
--        - 终止落地 terminalDecoration: 扣留款项合计 >= 退报单已发生项目金额(否则 200151)
--          (退给客户 = 已收工程款 - 扣留款项, 等价于 退款 <= 已收 - 已发生)
--      默认插入 value=0(关闭 = 现状行为零变化); 按公司开启时插 company=<公司> 行, 公司行优先, 缺省回落 company=0
--   2) 增减单减项已退给客户, 不进入退报单候选(代码侧过滤, 无 SQL)
--   3) 手动作废: 列表页"作废"按钮(仅编辑中可见), 作废后订单可重建
--   4) 金额后端计算(§3 DDL): 行金额 = 数量×原价×来源单据折算系数(实收/原价合计), 总额功能区有项目即整块计入,
--      总价 = 计算金额 + 人工调整额(非0必填原因); 不再采信前端 totalPrice
-- 执行顺序: 本脚本与 quotation/decoration/approval 三 jar 同批, 先 SQL 后 jar
-- 幂等: INSERT 带 WHERE NOT EXISTS; §3 ALTER 不带 IF NOT EXISTS(MySQL 5.6), 重复执行报 Duplicate column 即跳过
-- 🔴 §3 DDL 必须先于 quotation jar(新 PO 映射缺列启动即炸)
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1. 线上开关(集团默认关闭)
--    开启: UPDATE communion.systemconfig SET value='1' WHERE `key`='RUOTATION_TERMINAL_HARD' AND company=0;
--    仅某公司开启: 另插 company=<公司> value='1' 行
-- -----------------------------------------------------------------------------

INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'quotation', 'RUOTATION_TERMINAL_HARD', '0', 34, '合同终止退报单硬约束:1开启(须建退报单且扣留款项>=已发生项目金额),0关闭(仅预填提示)', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'RUOTATION_TERMINAL_HARD' AND company = 0);

-- -----------------------------------------------------------------------------
-- 2. 列表页"作废"按钮(pageBtn=obsolete), 绑定 depage=ruotation
-- -----------------------------------------------------------------------------

INSERT INTO quotation.quotationfunction (name, `key`, value, `group`, type, subtype, status, sort, comment)
SELECT '作废(退报)', 'pageBtn', 'obsolete', 0, 4, 1, 0, 3, '退报单行按钮'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM quotation.quotationfunction WHERE `key`='pageBtn' AND value='obsolete' AND name='作废(退报)'
);

INSERT INTO platform.quotationfunctionright (name, qfid, type, company)
SELECT 'ruotation', qfid, 9, 1
FROM quotation.quotationfunction
WHERE `key`='pageBtn' AND value='obsolete' AND name='作废(退报)'
  AND NOT EXISTS (
    SELECT 1 FROM platform.quotationfunctionright WHERE name='ruotation' AND qfid=quotation.quotationfunction.qfid
);

-- -----------------------------------------------------------------------------
-- 3. 金额后端计算: 单头快照/计算金额/人工调整 + 行折算系数/折后金额
--    生产 ruotation 0 行无存量; dev 存量单无折算快照(contractPrice/listPrice=0), 测试请新建退报单, 勿用旧单验金额
-- -----------------------------------------------------------------------------

ALTER TABLE quotation.ruotation
    ADD COLUMN computePrice bigint(20) NOT NULL DEFAULT 0 COMMENT '按明细计算的已发生金额(厘)',
    ADD COLUMN adjustPrice bigint(20) NOT NULL DEFAULT 0 COMMENT '人工调整额(厘,可负)',
    ADD COLUMN adjustReason varchar(200) DEFAULT NULL COMMENT '人工调整原因(调整额非0必填)',
    ADD COLUMN contractPrice bigint(20) NOT NULL DEFAULT 0 COMMENT '快照:报价折后总额(厘)',
    ADD COLUMN listPrice bigint(20) NOT NULL DEFAULT 0 COMMENT '快照:报价原价计入合计(厘)';

ALTER TABLE quotation.ruotationitem
    ADD COLUMN ratio bigint(20) NOT NULL DEFAULT 1000000 COMMENT '来源单据折算系数(x1000000,实收/原价合计)',
    ADD COLUMN amount bigint(20) NOT NULL DEFAULT 0 COMMENT '折后已发生金额(厘)';
