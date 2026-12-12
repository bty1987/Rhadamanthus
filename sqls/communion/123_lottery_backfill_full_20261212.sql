-- ============================================================================
-- 123_lottery_backfill_full_20261212.sql
-- ============================================================================
-- 用途: 抽奖券(type=20)全量自动补差——覆盖**全部在窗抽奖活动**, 按 12-12 代码审计口径
--       (与引擎 issueDecorationActivityItemByOrderId 完全一致)逐单算应得, 补发真缺口。
--       背景: ①外销收款链触发点缺 flush(OalesPaymentServiceImpl 275/357), 本笔外销收款对
--       引擎净额不可见 → 单笔外销恰跨档的单漏发(2610310484 同款坑的 oales 版, 代码已修);
--       ②预签/签约/主材/外销四口径整体盘点发现的其它缺口一并自愈。
--       与 121/122 号(手工映射表, 仅47单)不同, 本SQL自动圈单, 无需维护单据清单。
--
-- 范围: 仅 status=0 在窗活动(窗口含NOW); 已结束活动的缺口见 exports/lottery_audit_20261212.sql
--       段3 审计清单, 是否补发过期券待业务拍板, 本SQL不自动补。
-- 执行前置: 无强依赖(补差本身不依赖新jar; 但**补差SQL不等于修根因**, jar 须另行部署,
--           否则后续新收款仍会漏)。
-- 幂等: 可重跑。实时券数(counted)含已补发数, 已齐单自动跳过。
-- 回滚: 段8(注释态): DELETE 补发轨迹 + DELETE 补发券行(daiId > @maxDai 天然圈定本次范围)。
-- 验证: 段6。
-- 口径对照(引擎源码锚点 DecorationActivityItemServiceImpl:819起):
--   net        = 窗内主材净额(payment.payment paymentType=2, type=1收/0提, status IN(1,2), 锚=createTime)
--                + 外销款(仅规则含 ruleType=4 标记行: 名下外销单有窗内已付/确认(1,2)收款, 计 sales.oales.total)
--   signed     = decoration.status NOT IN (4,5,6) AND (contractTime 在窗 OR precontractTime 在窗)
--   ent        = Σ规则行: 1=签约赠(signed才计) / 2=每满(net>=perAmount, maxTickets封顶) / 3=阶梯(net>=threshold)
--   counted    = decorationactivityitem type=20, asid∈本活动规则asids, state NOT IN (1,3)
--   content    = 引擎同构文本(回收锚定按规则段匹配, 措辞一字不差, 勿改)
--   asid/奖品  = 首个非签约规则行(全签约取首行)的 asid, 奖品名/库存标志取 information.awardstock
-- ============================================================================

-- ---------- 段0: 基线 ----------
SET @maxDai = (SELECT COALESCE(MAX(daiId), 0) FROM decoration.decorationactivityitem);
SET @cuid   = 34;  -- 补发轨迹操作人(uid, 122号同款)

-- ---------- 段1: 在窗活动清单(执行前人工过目) ----------
SELECT aid, name, company, startTime, endTime
FROM information.activity
WHERE type = 20 AND status = 0
  AND (startTime IS NULL OR startTime <= NOW())
  AND (endTime IS NULL OR endTime >= NOW())
ORDER BY company, aid;

-- ---------- 段2: 构建缺口清单(tmp 物化; 段2b 预览人工确认后再跑段3) ----------
DROP TABLE IF EXISTS decoration.tmp_lottery_full_20261212;
CREATE TABLE decoration.tmp_lottery_full_20261212 (
  orderId VARCHAR(20), aid INT, ent INT, net BIGINT, oalesNet BIGINT,
  content TEXT, asid BIGINT, counted INT,
  PRIMARY KEY (orderId, aid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO decoration.tmp_lottery_full_20261212
  (orderId, aid, ent, net, oalesNet, content, asid, counted)
SELECT
  b.orderId,
  b.aid,
  -- ent: 应得张数(引擎口径, 判定与 content 规则段完全一致)
  (SELECT SUM(CASE
      WHEN r.ruleType = 1 THEN IF(b.signed, r.tickets, 0)
      WHEN r.ruleType = 2 THEN IF(r.perAmount > 0 AND b.net >= r.perAmount,
             IF(r.maxTickets > 0, LEAST(FLOOR(b.net / r.perAmount) * r.tickets, r.maxTickets),
                                 FLOOR(b.net / r.perAmount) * r.tickets), 0)
      WHEN r.ruleType = 3 THEN IF(b.net >= r.threshold, r.tickets, 0)
      ELSE 0 END)
   FROM information.activityrule r
   WHERE r.aid = b.aid AND r.status = 0 AND r.ruleType IN (1,2,3)),
  b.net,
  b.oalesNet,
  -- content: 引擎同构文本(规则段只列触发中的行; 段间'；'; 尾部净额摘要+外销尾注)
  CONCAT(b.activityName, '：',
    (SELECT GROUP_CONCAT(CASE
           WHEN r.ruleType = 1 AND b.signed
             THEN CONCAT('签约赠', r.tickets, '张')
           WHEN r.ruleType = 2 AND r.perAmount > 0 AND b.net >= r.perAmount
             THEN CONCAT('预存主材款每满', r.perAmount/1000, '元赠', r.tickets, '张')
           WHEN r.ruleType = 3 AND b.net >= r.threshold
             THEN CONCAT('预存主材款满', r.threshold/1000, '元赠', r.tickets, '张')
           ELSE NULL END
           ORDER BY r.sort, r.arId SEPARATOR '；')
     FROM information.activityrule r
     WHERE r.aid = b.aid AND r.status = 0),
    '；活动期内主材预存净额', b.net/1000, '元',
    IF(b.oalesNet <> 0, CONCAT('(含外销款', b.oalesNet/1000, '元)'), '')),
  -- asid: 引擎同款 = 首个非签约规则行(全签约取首行)
  COALESCE(
    (SELECT r.asid FROM information.activityrule r
     WHERE r.aid = b.aid AND r.status = 0 AND r.ruleType <> 1
     ORDER BY r.sort, r.arId LIMIT 1),
    (SELECT r.asid FROM information.activityrule r
     WHERE r.aid = b.aid AND r.status = 0
     ORDER BY r.sort, r.arId LIMIT 1)),
  -- counted: 实时有效券数
  (SELECT COUNT(*) FROM decoration.decorationactivityitem i
   WHERE i.orderId = b.orderId AND i.type = 20 AND i.state NOT IN (1,3)
     AND i.asid IN (SELECT r2.asid FROM information.activityrule r2
                    WHERE r2.aid = b.aid AND r2.status = 0))
FROM (
  SELECT t.orderId, t.aid, t.signed,
         t.materialNet + t.oalesNet AS net,
         t.oalesNet,
         a.name AS activityName
  FROM (
    SELECT d.orderId, a.aid AS aid,
      COALESCE((SELECT SUM(CASE WHEN p.type = 1 THEN p.recharge WHEN p.type = 0 THEN -p.recharge ELSE 0 END)
                FROM payment.payment p
                WHERE p.orderId = d.orderId AND p.paymentType = 2 AND p.status IN (1,2)
                  AND (a.startTime IS NULL OR p.createTime >= a.startTime)
                  AND (a.endTime IS NULL OR p.createTime <= a.endTime)), 0) AS materialNet,
      CASE WHEN EXISTS (SELECT 1 FROM information.activityrule g
                        WHERE g.aid = a.aid AND g.status = 0 AND g.ruleType = 4)
           THEN COALESCE((SELECT SUM(o.total) FROM sales.oales o
                          WHERE o.orderId = d.orderId AND EXISTS (
                            SELECT 1 FROM payment.oalespayment op JOIN payment.oalesreceipt r ON op.orid = r.orid
                            WHERE op.oid = o.oid AND op.status IN (1,2)
                              AND (a.startTime IS NULL OR r.collectTime >= a.startTime)
                              AND (a.endTime IS NULL OR r.collectTime <= a.endTime))), 0)
           ELSE 0 END AS oalesNet,
      (d.status NOT IN (4,5,6)
       AND ((d.contractTime IS NOT NULL AND (a.startTime IS NULL OR d.contractTime >= a.startTime) AND (a.endTime IS NULL OR d.contractTime <= a.endTime))
         OR (d.precontractTime IS NOT NULL AND (a.startTime IS NULL OR d.precontractTime >= a.startTime) AND (a.endTime IS NULL OR d.precontractTime <= a.endTime)))) AS signed
    FROM decoration.decoration d
    JOIN information.activity a
      ON a.type = 20 AND a.status = 0 AND d.company = a.company
     AND (a.startTime IS NULL OR a.startTime <= NOW())
     AND (a.endTime IS NULL OR a.endTime >= NOW())
    WHERE
      -- 圈单: 活动窗口内有触发痕迹(签约/预签在窗 / 窗内主材流水 / 名下窗内外销收款)
      ((d.contractTime IS NOT NULL AND (a.startTime IS NULL OR d.contractTime >= a.startTime) AND (a.endTime IS NULL OR d.contractTime <= a.endTime))
       OR (d.precontractTime IS NOT NULL AND (a.startTime IS NULL OR d.precontractTime >= a.startTime) AND (a.endTime IS NULL OR d.precontractTime <= a.endTime))
       OR EXISTS (SELECT 1 FROM payment.payment p
                  WHERE p.orderId = d.orderId AND p.paymentType = 2 AND p.status IN (1,2)
                    AND (a.startTime IS NULL OR p.createTime >= a.startTime)
                    AND (a.endTime IS NULL OR p.createTime <= a.endTime))
       OR EXISTS (SELECT 1 FROM sales.oales o
                  WHERE o.orderId = d.orderId AND EXISTS (
                    SELECT 1 FROM payment.oalespayment op JOIN payment.oalesreceipt r ON op.orid = r.orid
                    WHERE op.oid = o.oid AND op.status IN (1,2)
                      AND (a.startTime IS NULL OR r.collectTime >= a.startTime)
                      AND (a.endTime IS NULL OR r.collectTime <= a.endTime))))
  ) t
  JOIN information.activity a ON a.aid = t.aid
) b;

-- 段2b: 缺口预览(人工过目, willIssue>0 才会补; 确认无误再执行段3)
SELECT t.aid, a.name AS activityName, t.orderId, t.ent, t.counted, t.ent - t.counted AS willIssue,
       t.net, t.oalesNet, t.content, t.asid
FROM decoration.tmp_lottery_full_20261212 t
JOIN information.activity a ON a.aid = t.aid
WHERE t.ent > t.counted
ORDER BY t.aid, t.orderId;

-- ---------- 段3: 补发券行(nums 展开 × 缺口张数; 实时数守卫, 幂等) ----------
INSERT INTO decoration.decorationactivityitem
  (aId, asid, orderId, activityName, activityItemName, type, state, atttype, num, money, expendPrice, discountPrice, isPrefor, isStock, isPayment, cuid, content, createTime)
SELECT t.aid, t.asid, t.orderId, a.name, w.name, 20, 0, 0, 1, 0, 0, 0, 1, w.isStock, 1, @cuid, t.content, NOW()
FROM decoration.tmp_lottery_full_20261212 t
JOIN information.activity a ON a.aid = t.aid
JOIN information.awardstock w ON w.asId = t.asid
JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
      UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10
      UNION ALL SELECT 11 UNION ALL SELECT 12 UNION ALL SELECT 13 UNION ALL SELECT 14 UNION ALL SELECT 15
      UNION ALL SELECT 16 UNION ALL SELECT 17 UNION ALL SELECT 18 UNION ALL SELECT 19 UNION ALL SELECT 20
      UNION ALL SELECT 21 UNION ALL SELECT 22 UNION ALL SELECT 23 UNION ALL SELECT 24 UNION ALL SELECT 25
      UNION ALL SELECT 26 UNION ALL SELECT 27 UNION ALL SELECT 28 UNION ALL SELECT 29 UNION ALL SELECT 30) nums(n)
  ON n.n <= (t.ent - (SELECT COUNT(*) FROM decoration.decorationactivityitem dai
                      WHERE dai.orderId = t.orderId AND dai.type = 20 AND dai.state NOT IN (1,3)
                        AND dai.asid IN (SELECT r2.asid FROM information.activityrule r2
                                         WHERE r2.aid = t.aid AND r2.status = 0)))
WHERE (t.ent - (SELECT COUNT(*) FROM decoration.decorationactivityitem dai
                WHERE dai.orderId = t.orderId AND dai.type = 20 AND dai.state NOT IN (1,3)
                  AND dai.asid IN (SELECT r2.asid FROM information.activityrule r2
                                   WHERE r2.aid = t.aid AND r2.status = 0))) > 0;

-- ---------- 段4: no 补齐(LT+daiId, 仅本次新增行) ----------
UPDATE decoration.decorationactivityitem
SET no = CONCAT('LT', LPAD(daiId, 8, '0'))
WHERE daiId > @maxDai AND (no IS NULL OR no = '');

-- ---------- 段5: 轨迹行(NOT EXISTS 幂等) ----------
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, comment)
SELECT dai.aId, dai.daiId, @cuid, NOW(), 0, '抽奖券自动发放'
FROM decoration.decorationactivityitem dai
WHERE dai.daiId > @maxDai
  AND NOT EXISTS (SELECT 1 FROM decoration.decorationactivityrecord r
                  WHERE r.daiid = dai.daiId AND r.comment = '抽奖券自动发放');

-- ---------- 段6: 验证 ----------
SELECT COUNT(*) AS inserted_rows FROM decoration.decorationactivityitem WHERE daiId > @maxDai;
SELECT COUNT(DISTINCT orderId) AS touched_orders FROM decoration.decorationactivityitem WHERE daiId > @maxDai;
-- 补发后残缺应为 0 行(在窗活动内)
SELECT t.aid, t.orderId, t.ent, c.counted_now
FROM decoration.tmp_lottery_full_20261212 t
JOIN (SELECT orderId, aid, COUNT(*) AS counted_now
      FROM decoration.decorationactivityitem
      WHERE type = 20 AND state NOT IN (1,3) GROUP BY orderId, aid) c
  ON c.orderId = t.orderId AND c.aid = t.aid
WHERE t.ent > c.counted_now;

-- ---------- 段7: 清理 ----------
DROP TABLE IF EXISTS decoration.tmp_lottery_full_20261212;

-- ---------- 段8: 回滚(需要时去掉注释执行) ----------
-- DELETE rec FROM decoration.decorationactivityrecord rec
-- JOIN decoration.decorationactivityitem dai ON rec.daiid = dai.daiId
-- WHERE dai.daiId > @maxDai;
-- DELETE FROM decoration.decorationactivityitem WHERE daiId > @maxDai;
