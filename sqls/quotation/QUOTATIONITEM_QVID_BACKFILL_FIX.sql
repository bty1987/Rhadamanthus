-- ============================================================================
-- 文件: QUOTATIONITEM_QVID_BACKFILL_FIX.sql
-- 库表: quotation.quotationitem / quotation.quotationversion
-- 用途: 全表修复报价项 qvid(所有 item 按 versionId 关联版本行回填正确 qvid)。
-- 现状: 2026-12-06 生产实查 —— quotationitem 全表 143,249 行中 142,813 行(99.7%)的
--       qvid 被刷成 265(QV_253 的 qvid), 涉及 QV_007/QV_071/QV_028 等百余版本(含
--       QV_245/247/248/249 与新导入 QV_246/250/251/252); 唯一"幸存一致"的 436 行是
--       QV_253 自身(其正确值恰为 265)。孤儿 versionId=0 行, qvid IS NULL=0 行。
-- 根因: qvid 回填 UPDATE 缺多表 JOIN 条件(MySQL 多表 UPDATE 无 JOIN 即笛卡尔积):
--       ①「WHERE qi.versionId='QV_xxx' AND qi.qvid IS NULL」(仅过滤 qi, qv 侧全表, SET 值随扫描漂移);
--       ②「WHERE qv.no='QV_253'」(仅过滤 qv, qi 侧全表无过滤, 全表行被覆盖为 265)。
-- 影响: qi.qvid 现无任何读取消费方(Java 无 getQvid 业务调用; 前端仅版本页自用版本行 qvId),
--       不影响现行业务功能; 但页面新增报价项时程序写入正确值(QuotationItemServiceImpl:257
--       setQvid(quotationVersionPO.getQvId())), 同版本内 qvid 混杂属数据语义错误, 须修复对齐。
-- 修复: 按 qi.versionId = qv.no JOIN 全表修正(所有 item 一并回填), qi.qvid <> qv.qvid
--       守卫保证幂等可重跑; 预期 UPDATE 影响行数 ≈ 142,813。
-- 前置: 无(导入文件 QUOTATIONITEM_IMPORT_QV246_QV250_QV251_QV252_QV253.sql 已执行完毕:
--       5 版本 item/price/offset 均已到位, 本文件只修 qvid, 互不冲突)。
-- 回滚: 不需要(修复即恢复程序语义的正确值); 改前值统一为 265(污染值), 如需追溯可查 binlog。
-- 验证(执行后核对):
--       SELECT qi.versionId, qi.qvid, COUNT(*) c FROM quotation.quotationitem qi
--       JOIN quotation.quotationversion qv ON qi.versionId = qv.no
--       WHERE qi.qvid <> qv.qvid GROUP BY qi.versionId, qi.qvid;   -- 期望: 空(0 行)
--       SELECT versionId, qvid, COUNT(*) FROM quotation.quotationitem
--       WHERE versionId IN ('QV_245','QV_246','QV_247','QV_248','QV_249','QV_250','QV_251','QV_252','QV_253')
--       GROUP BY versionId, qvid;
--       -- 期望: QV_245→257 / QV_246→258 / QV_247→259 / QV_248→260 / QV_249→261 /
--       --       QV_250→262 / QV_251→263 / QV_252→264 / QV_253→265(各版本行数见导入验证段)
-- 生效方式: 纯数据修正, 免发版免重启(qvid 无读取消费方, 修正后无行为变化, 纯数据对齐)。
-- 执行步骤: ①先建备份表(14.3万行, 秒级) → ②跑 UPDATE → ③跑验证段 → ④业务确认无误后 DROP 备份表。
-- ============================================================================

-- ① 备份(全表 qiid/versionId/qvid 三列, 改前留痕)
CREATE TABLE quotation.bak_quotationitem_qvid_20261206 AS
SELECT qiid, versionId, qvid FROM quotation.quotationitem;
-- 预期 ≈ 143249 行; 备份表确认无误后再执行下方 UPDATE

-- ② 全表修正(幂等, 预期影响 ≈ 142813 行)
UPDATE quotation.quotationitem qi, quotation.quotationversion qv
SET qi.qvid = qv.qvid
WHERE qi.versionId = qv.no
  AND qi.qvid <> qv.qvid;
