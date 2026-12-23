-- =============================================================================
-- 06_normtion_index_conditions.sql —— 定额单列表页(normtionIndex)新增三个查询条件的配置行
-- 用途: 客户名(模糊)/定额单状态/拆单标识 三条件挂到 normtionIndex 页条件区
-- 前置: ① 前端条件规则(quotation-norm-customerName/status/split)已随 WebContent 发版
--       ② quotation jar(含 NormtionDaoImpl 新白名单 customerName/status/split)与本 SQL 同批
-- 机制: 条件渲染 = quotationfunction 行(key=condArr, subtype=1, value=规则全名) + quotationfunctionright 授权行;
--       授权面(name/type/company)照抄既有 quotation-norm-decoration-orderId 条件行, 新条件与老条件同页同公司可见
-- 回滚: DELETE FROM platform.quotationfunctionright WHERE qfid IN (SELECT qfid FROM quotation.quotationfunction WHERE `key`='condArr' AND value IN ('quotation-norm-customerName','quotation-norm-status','quotation-norm-split'));
--       DELETE FROM quotation.quotationfunction WHERE `key`='condArr' AND value IN ('quotation-norm-customerName','quotation-norm-status','quotation-norm-split');
-- 验证: SELECT f.value, r.name, r.company FROM quotation.quotationfunction f JOIN platform.quotationfunctionright r ON r.qfid=f.qfid WHERE f.value LIKE 'quotation-norm-%' ORDER BY f.sort;
-- =============================================================================

-- 1. 条件项(幂等, type=0 非 API 引用, subtype=1 追加, sort 排既有条件之后)
INSERT INTO quotation.quotationfunction (name, `key`, value, `group`, type, subtype, status, sort, comment)
SELECT '客户名', 'condArr', 'quotation-norm-customerName', 0, 0, 1, 0, 21, '定额单列表-客户名模糊'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM quotation.quotationfunction WHERE `key`='condArr' AND value='quotation-norm-customerName');

INSERT INTO quotation.quotationfunction (name, `key`, value, `group`, type, subtype, status, sort, comment)
SELECT '状态', 'condArr', 'quotation-norm-status', 0, 0, 1, 0, 22, '定额单列表-定额单状态'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM quotation.quotationfunction WHERE `key`='condArr' AND value='quotation-norm-status');

INSERT INTO quotation.quotationfunction (name, `key`, value, `group`, type, subtype, status, sort, comment)
SELECT '拆单', 'condArr', 'quotation-norm-split', 0, 0, 1, 0, 23, '定额单列表-拆单标识'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM quotation.quotationfunction WHERE `key`='condArr' AND value='quotation-norm-split');

-- 2. 授权面照抄既有装修单号条件(逐 name/type/company 复制; 若该页尚无任何条件授权则插 0 行, 页面维持现状)
INSERT INTO platform.quotationfunctionright (name, qfid, type, company)
SELECT r.name, nf.qfid, r.type, r.company
FROM platform.quotationfunctionright r
JOIN quotation.quotationfunction ef ON ef.qfid = r.qfid AND ef.`key` = 'condArr' AND ef.value = 'quotation-norm-decoration-orderId'
JOIN quotation.quotationfunction nf ON nf.`key` = 'condArr' AND nf.value = 'quotation-norm-customerName'
WHERE NOT EXISTS (
    SELECT 1 FROM platform.quotationfunctionright r2
    WHERE r2.name = r.name AND r2.qfid = nf.qfid AND r2.company = r.company
);

INSERT INTO platform.quotationfunctionright (name, qfid, type, company)
SELECT r.name, nf.qfid, r.type, r.company
FROM platform.quotationfunctionright r
JOIN quotation.quotationfunction ef ON ef.qfid = r.qfid AND ef.`key` = 'condArr' AND ef.value = 'quotation-norm-decoration-orderId'
JOIN quotation.quotationfunction nf ON nf.`key` = 'condArr' AND nf.value = 'quotation-norm-status'
WHERE NOT EXISTS (
    SELECT 1 FROM platform.quotationfunctionright r2
    WHERE r2.name = r.name AND r2.qfid = nf.qfid AND r2.company = r.company
);

INSERT INTO platform.quotationfunctionright (name, qfid, type, company)
SELECT r.name, nf.qfid, r.type, r.company
FROM platform.quotationfunctionright r
JOIN quotation.quotationfunction ef ON ef.qfid = r.qfid AND ef.`key` = 'condArr' AND ef.value = 'quotation-norm-decoration-orderId'
JOIN quotation.quotationfunction nf ON nf.`key` = 'condArr' AND nf.value = 'quotation-norm-split'
WHERE NOT EXISTS (
    SELECT 1 FROM platform.quotationfunctionright r2
    WHERE r2.name = r.name AND r2.qfid = nf.qfid AND r2.company = r.company
);
