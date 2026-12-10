-- =====================================================================
-- 用途    : 款项收据明细导出(2026-11 整月, 全公司, 按决算时间)
--           复刻 scripts/plan/plan_export_payment_receipt.py (type=0, company=0)
--           的导出口径, 修正其两处缺陷(见下方"原脚本缺陷"段)
-- 性质    : 纯只读 SELECT, 主库/只读副本均可执行, 无任何写操作
-- 执行方式: Navicat/DBeaver/mysql 客户端直接执行, 结果集另存为 xls/xlsx
-- 换月份   : 只改下方 @d1 / @d2 两个变量
-- 列口径  : 与原脚本表头一致(金额: 现金/预付款=厘→元; 刷卡/银行=bankInfo 内已存元, 原样)
-- 验证    : 行数参考 13482(2026-12-07 实测, 之后新收款会使行数略增);
--           交叉验证: SELECT COUNT(*) FROM payment.decorationpayment dp
--                     JOIN decoration.decoration d ON dp.orderId=d.orderId
--                     WHERE d.accountTime >= CONCAT(@d1,' 00:00:00')
--                       AND d.accountTime <= CONCAT(@d2,' 23:59:59')
--                       AND dp.paymentstatus IN (1,2,4);   -- 应=13005
-- 原脚本缺陷(本文件已修正):
--   ① if(sp.type == 0,...) 在 MySQL 5.x 是 1064 语法错误, 服务款分支必炸 → 改为 =
--   ② handleReceipt 写列索引与表头错位一列(公司列被"装修款"覆盖,
--      金额/银行帐号/收款时间整体左移) → 本文件按表头原始意图对齐
--   ③ 银行(checkvBank)分段无"|"时兜底金额误用刷卡总额(bank) → 按银行本义取 checkv
-- 数据结构说明:
--   decorationreceipt.bankInfo / checkvBank 格式: 帐号|金额|时间#帐号|金额|时间#...
--   data.receipttype: (no, company) 唯一(2026-12-07 实测无重复无空值), LEFT JOIN 不翻倍
-- =====================================================================

SET @d1 = '2026/11/01';
SET @d2 = '2026/11/30';

SELECT
  t.装修单号, t.楼盘, t.楼号, t.计价面积, t.类型, t.状态, t.决算时间, t.公司,
  t.款项类型1, t.款项类型2, t.收款方式, t.收据名称, t.金额, t.银行帐号, t.收款时间
FROM (

  -- ---------- 1. 装修款-现金 ----------
  -- 注: UNION 派生表列名取自本分支, 别名与外层引用一致
  SELECT d.orderId AS 装修单号, v.name AS 楼盘, h.houseNumber AS 楼号, IFNULL(h.innerArea/1000, 0) AS 计价面积,
         communion.kv('decoration','decoration','typeness', d.typeness) AS 类型,
         communion.kv('decoration','decoration','status', d.status) AS 状态,
         d.accountTime AS 决算时间, co.name AS 公司,
         '装修款' AS 款项类型1, dp.paymentType AS 款项类型2, '现金' AS 收款方式, rt.name AS 收据名称,
         dr.cash/1000 AS 金额, rt.bankno AS 银行帐号, dr.collectTime AS 收款时间
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.decorationpayment dp ON dp.orderId = d.orderId AND dp.paymentstatus IN (1,2,4)
  JOIN payment.decorationreceipt dr ON dr.drid = dp.drid
  LEFT JOIN data.receipttype rt ON rt.no = dr.cashInfo AND rt.company = dp.company
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')
    AND dr.cash > 0

  UNION ALL

  -- ---------- 2. 装修款-刷卡 (bankInfo: 帐号|金额|时间#帐号|金额|时间#...) ----------
  SELECT d.orderId, v.name, h.houseNumber, IFNULL(h.innerArea/1000, 0),
         communion.kv('decoration','decoration','typeness', d.typeness),
         communion.kv('decoration','decoration','status', d.status),
         d.accountTime, co.name,
         '装修款', dp.paymentType, '刷卡', rt.name,
         IF(el.v LIKE '%|%',
            CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',2),'|',-1) AS DECIMAL(18,2)),
            dr.bank/1000),
         rt.bankno,
         IF(el.v LIKE '%|%', SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',3),'|',-1), dr.collectTime)
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.decorationpayment dp ON dp.orderId = d.orderId AND dp.paymentstatus IN (1,2,4)
  JOIN payment.decorationreceipt dr ON dr.drid = dp.drid AND dr.bank > 0
  JOIN (
    SELECT dr.drid AS drid,
           SUBSTRING_INDEX(SUBSTRING_INDEX(dr.bankInfo, '#', n.n), '#', -1) AS v
    FROM payment.decorationreceipt dr
    JOIN (
      SELECT a.i + b.i*10 + c.i*100 + 1 AS n
      FROM (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2) c
    ) n ON n.n <= CHAR_LENGTH(dr.bankInfo) - CHAR_LENGTH(REPLACE(dr.bankInfo,'#','')) + 1
    WHERE dr.bankInfo IS NOT NULL AND dr.bankInfo <> ''
  ) el ON el.drid = dr.drid
  LEFT JOIN data.receipttype rt
         ON rt.no = IF(el.v LIKE '%|%', SUBSTRING_INDEX(el.v,'|',1), el.v) AND rt.company = dp.company
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')

  UNION ALL

  -- ---------- 3. 装修款-银行 (checkvBank: 帐号|金额|时间#...; 分段无|时金额取 checkv 总额) ----------
  SELECT d.orderId, v.name, h.houseNumber, IFNULL(h.innerArea/1000, 0),
         communion.kv('decoration','decoration','typeness', d.typeness),
         communion.kv('decoration','decoration','status', d.status),
         d.accountTime, co.name,
         '装修款', dp.paymentType, '银行', rt.name,
         IF(el.v LIKE '%|%',
            CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',2),'|',-1) AS DECIMAL(18,2)),
            dr.checkv/1000),
         rt.bankno,
         IF(el.v LIKE '%|%', SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',3),'|',-1), dr.collectTime)
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.decorationpayment dp ON dp.orderId = d.orderId AND dp.paymentstatus IN (1,2,4)
  JOIN payment.decorationreceipt dr ON dr.drid = dp.drid AND dr.checkv > 0
  JOIN (
    SELECT dr.drid AS drid,
           SUBSTRING_INDEX(SUBSTRING_INDEX(dr.checkvBank, '#', n.n), '#', -1) AS v
    FROM payment.decorationreceipt dr
    JOIN (
      SELECT a.i + b.i*10 + c.i*100 + 1 AS n
      FROM (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2) c
    ) n ON n.n <= CHAR_LENGTH(dr.checkvBank) - CHAR_LENGTH(REPLACE(dr.checkvBank,'#','')) + 1
    WHERE dr.checkvBank IS NOT NULL AND dr.checkvBank <> ''
  ) el ON el.drid = dr.drid
  LEFT JOIN data.receipttype rt
         ON rt.no = IF(el.v LIKE '%|%', SUBSTRING_INDEX(el.v,'|',1), el.v) AND rt.company = dp.company
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')

  UNION ALL

  -- ---------- 4. 装修款-预付款 ----------
  SELECT d.orderId, v.name, h.houseNumber, IFNULL(h.innerArea/1000, 0),
         communion.kv('decoration','decoration','typeness', d.typeness),
         communion.kv('decoration','decoration','status', d.status),
         d.accountTime, co.name,
         '装修款', dp.paymentType,
         CONCAT(communion.kv('payment','salesPayment','advanceType', dr.advanceType), '预付款'),
         '', dr.advance/1000, '', dr.collectTime
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.decorationpayment dp ON dp.orderId = d.orderId AND dp.paymentstatus IN (1,2,4)
  JOIN payment.decorationreceipt dr ON dr.drid = dp.drid
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')
    AND dr.advance > 0

  UNION ALL

  -- ---------- 5. 服务款-现金 ----------
  SELECT d.orderId, v.name, h.houseNumber, IFNULL(h.innerArea/1000, 0),
         communion.kv('decoration','decoration','typeness', d.typeness),
         communion.kv('decoration','decoration','status', d.status),
         d.accountTime, co.name,
         '服务款', IF(sp.type = 0, '服务款', '服务款退款'), '现金', rt.name, sr.cash/1000, rt.bankno, sr.collectTime
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.servicepayment sp ON sp.orderId = d.orderId AND sp.status IN (1,2)
  JOIN payment.servicereceipt sr ON sr.srid = sp.srid
  LEFT JOIN data.receipttype rt ON rt.no = sr.cashInfo AND rt.company = sp.company
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')
    AND sr.cash > 0

  UNION ALL

  -- ---------- 6. 服务款-刷卡 ----------
  SELECT d.orderId, v.name, h.houseNumber, IFNULL(h.innerArea/1000, 0),
         communion.kv('decoration','decoration','typeness', d.typeness),
         communion.kv('decoration','decoration','status', d.status),
         d.accountTime, co.name,
         '服务款', IF(sp.type = 0, '服务款', '服务款退款'), '刷卡', rt.name,
         IF(el.v LIKE '%|%',
            CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',2),'|',-1) AS DECIMAL(18,2)),
            sr.bank/1000),
         rt.bankno,
         IF(el.v LIKE '%|%', SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',3),'|',-1), sr.collectTime)
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.servicepayment sp ON sp.orderId = d.orderId AND sp.status IN (1,2)
  JOIN payment.servicereceipt sr ON sr.srid = sp.srid AND sr.bank > 0
  JOIN (
    SELECT sr.srid AS srid,
           SUBSTRING_INDEX(SUBSTRING_INDEX(sr.bankInfo, '#', n.n), '#', -1) AS v
    FROM payment.servicereceipt sr
    JOIN (
      SELECT a.i + b.i*10 + c.i*100 + 1 AS n
      FROM (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2) c
    ) n ON n.n <= CHAR_LENGTH(sr.bankInfo) - CHAR_LENGTH(REPLACE(sr.bankInfo,'#','')) + 1
    WHERE sr.bankInfo IS NOT NULL AND sr.bankInfo <> ''
  ) el ON el.srid = sr.srid
  LEFT JOIN data.receipttype rt
         ON rt.no = IF(el.v LIKE '%|%', SUBSTRING_INDEX(el.v,'|',1), el.v) AND rt.company = sp.company
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')

  UNION ALL

  -- ---------- 7. 服务款-银行 ----------
  SELECT d.orderId, v.name, h.houseNumber, IFNULL(h.innerArea/1000, 0),
         communion.kv('decoration','decoration','typeness', d.typeness),
         communion.kv('decoration','decoration','status', d.status),
         d.accountTime, co.name,
         '服务款', IF(sp.type = 0, '服务款', '服务款退款'), '银行', rt.name,
         IF(el.v LIKE '%|%',
            CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',2),'|',-1) AS DECIMAL(18,2)),
            sr.checkv/1000),
         rt.bankno,
         IF(el.v LIKE '%|%', SUBSTRING_INDEX(SUBSTRING_INDEX(el.v,'|',3),'|',-1), sr.collectTime)
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.servicepayment sp ON sp.orderId = d.orderId AND sp.status IN (1,2)
  JOIN payment.servicereceipt sr ON sr.srid = sp.srid AND sr.checkv > 0
  JOIN (
    SELECT sr.srid AS srid,
           SUBSTRING_INDEX(SUBSTRING_INDEX(sr.checkvBank, '#', n.n), '#', -1) AS v
    FROM payment.servicereceipt sr
    JOIN (
      SELECT a.i + b.i*10 + c.i*100 + 1 AS n
      FROM (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b,
           (SELECT 0 i UNION ALL SELECT 1 UNION ALL SELECT 2) c
    ) n ON n.n <= CHAR_LENGTH(sr.checkvBank) - CHAR_LENGTH(REPLACE(sr.checkvBank,'#','')) + 1
    WHERE sr.checkvBank IS NOT NULL AND sr.checkvBank <> ''
  ) el ON el.srid = sr.srid
  LEFT JOIN data.receipttype rt
         ON rt.no = IF(el.v LIKE '%|%', SUBSTRING_INDEX(el.v,'|',1), el.v) AND rt.company = sp.company
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')

  UNION ALL

  -- ---------- 8. 服务款-预付款 ----------
  SELECT d.orderId, v.name, h.houseNumber, IFNULL(h.innerArea/1000, 0),
         communion.kv('decoration','decoration','typeness', d.typeness),
         communion.kv('decoration','decoration','status', d.status),
         d.accountTime, co.name,
         '服务款', IF(sp.type = 0, '服务款', '服务款退款'),
         CONCAT(communion.kv('payment','salesPayment','advanceType', sr.advanceType), '预付款'),
         '', sr.advance/1000, '', sr.collectTime
  FROM decoration.decoration d
  JOIN communion.house h    ON h.hid  = d.hid
  JOIN communion.village v  ON v.vid  = h.vid
  JOIN communion.company co ON co.cid = d.company
  JOIN payment.servicepayment sp ON sp.orderId = d.orderId AND sp.status IN (1,2)
  JOIN payment.servicereceipt sr ON sr.srid = sp.srid
  WHERE d.accountTime >= CONCAT(@d1,' 00:00:00') AND d.accountTime <= CONCAT(@d2,' 23:59:59')
    AND sr.advance > 0

) t
ORDER BY t.决算时间, t.装修单号, t.款项类型1, t.收款时间;
