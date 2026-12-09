-- ============================================================================
-- 114_sales_supplier_fk_indexes.sql
-- ============================================================================
-- 用途: 供应商对账两条慢查询(pageSalesDeliveryItemForSupplier/pageSalesBalanceForSupplier)
--       的 UNION 改写前置索引 + 主链 JOIN 列索引。
--       慢日志实锤(2026-12-09 经 ActionTrail/慢日志 API 勘得):
--       count/取数每次全表扫 salesdeliveryitem ≈690万行, 5~8秒/次, 单日 2600+ 次进慢日志,
--       跨表 OR(sales.ocuid=? OR brand.ocuid=? OR itembrand.ocuid=?) 无法逐路走索引。
--
-- 列名依据(PO 实体核对, 非猜):
--   sales.salesdeliveryitem.sid  -> sales.sales.sid        (DeliveryItemPO:151)
--   sales.salesdeliveryitem.bid  -> communion.brand.bid    (DeliveryItemPO:182)
--   sales.sales.ocuid            -> communion.user.uid     (SalesPO:271 supplier 关联! 非 iuid)
--   sales.sales.bid              -> communion.brand.bid    (SalesPO:426)
--   communion.brand.ocuid        -> communion.user.uid     (BrandPO:141 supplier 关联)
--   sales.salesbalance.sid       -> sales.sales.sid        (BalancePO:212)
--
-- ⚠️ 执行注意:
--   ① MySQL 5.6 无 ADD INDEX IF NOT EXISTS——已存在的索引会报 1061 Duplicate key name,
--      该条忽略跳过继续下一条即可(幂等靠重跑报错跳过);
--   ② salesdeliveryitem ≈690万行, ADD INDEX 在线 DDL(5.6 默认 INPLACE/LOCK=NONE 不锁写),
--      但仍有 IO 压力, 建议业务低峰(午休/夜间)逐条执行;
--   ③ 执行前可跑段0 确认现状(预期这些列大多无索引)。
--
-- 回滚方式: 段3 DROP INDEX(仅需要时, 索引无业务副作用一般不回滚)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段0: 现状预检(可选, 看哪些列已有索引) ----------
-- SHOW INDEX FROM sales.salesdeliveryitem;
-- SHOW INDEX FROM sales.sales;
-- SHOW INDEX FROM sales.salesbalance;
-- SHOW INDEX FROM communion.brand;

-- ---------- 段2: 加索引(逐条执行, 1061=已存在跳过) ----------
ALTER TABLE sales.salesdeliveryitem ADD INDEX idx_sdi_sid (sid);
ALTER TABLE sales.salesdeliveryitem ADD INDEX idx_sdi_bid (bid);
ALTER TABLE sales.sales ADD INDEX idx_sales_ocuid (ocuid);
ALTER TABLE sales.sales ADD INDEX idx_sales_bid (bid);
ALTER TABLE communion.brand ADD INDEX idx_brand_ocuid (ocuid);
ALTER TABLE sales.salesbalance ADD INDEX idx_sb_sid (sid);

-- ---------- 段3: 回滚(仅需要时) ----------
-- ALTER TABLE sales.salesdeliveryitem DROP INDEX idx_sdi_sid;
-- ALTER TABLE sales.salesdeliveryitem DROP INDEX idx_sdi_bid;
-- ALTER TABLE sales.sales DROP INDEX idx_sales_ocuid;
-- ALTER TABLE sales.sales DROP INDEX idx_sales_bid;
-- ALTER TABLE communion.brand DROP INDEX idx_brand_ocuid;
-- ALTER TABLE sales.salesbalance DROP INDEX idx_sb_sid;

-- ---------- 段4: 验证 ----------
-- SHOW INDEX FROM sales.salesdeliveryitem;   -- 应见 idx_sdi_sid / idx_sdi_bid
-- SHOW INDEX FROM sales.sales;               -- 应见 idx_sales_ocuid / idx_sales_bid
-- SHOW INDEX FROM communion.brand;           -- 应见 idx_brand_ocuid
-- SHOW INDEX FROM sales.salesbalance;        -- 应见 idx_sb_sid
-- ============================================================================
-- 关联说明:
--   ① 本索引单独上线对现有 OR 三路 SQL 缓解有限(跨表 OR 无法逐路用索引, 仍全表扫);
--     真正生效要等 sales jar 的 UNION 三路改写发版——每条腿各自走上述索引, 5~8秒→毫秒级。
--   ② 加索引对现状无害(在线 DDL 不锁写), 可先于 jar 任意时点执行。
-- ============================================================================
