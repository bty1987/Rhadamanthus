-- ============================================================================
-- 127_lottery_backfill_split_20261230.sql
-- ============================================================================
-- 用途: 抽奖券(type=20)全量自动补差——覆盖**全部在窗抽奖活动**, 按 **2026-12-23 分算口径**
--       (与现役引擎 issueDecorationActivityItemByOrderId 完全一致)逐单算应得, 补发真缺口。
--       背景: ①12-29 排查实锤全国 77 单/123 张缺口(引擎口径应得>已发, 武汉方林 2603150385 等),
--       成因=收款发生在引擎上线(11-05)前/收款确认链旁路未触发, 之后该单再无触发事件;
--       ②issueDecorationActivityItem 批量入口整批单事务执行过慢(候选=全公司已签约单),
--       HTTP 超时后整批回滚, 12-30 实测无效; 本 SQL 为定点替代(与 123 号同思路)。
--       ⚠️123 号(2026-12-12)为**合并净额口径**(主材+外销合并过档), 与 12-23 分算改版后的
--       现役引擎不一致(分算应得 ≤ 合并应得, 合并版可能多补), **勿再执行 123 号**, 以本文件为准。
-- 口径对照(引擎源码锚点 DecorationActivityItemServiceImpl:819 起, 12-23 分算版):
--   materialNet = 窗内主材净额(payment.payment paymentType=2, type=1收/0提, status IN(1,2), 锚=createTime)
--   oalesNet    = 名下外销单(非废单)有窗内已付/确认(1,2)收款时计 sales.oales.total, 仅规则含 ruleType=4 标记行
--   signed      = decoration.status NOT IN (4,5,6) AND (contractTime 在窗 OR precontractTime 在窗)
--   ent         = Σ规则行, 主材/外销**各自独立**过档取整:
--                 1=签约赠(signed 才计) / 2=每满(floor(各自净额/perAmount)*tickets, maxTickets 封顶)
--                 / 3=阶梯(各自净额>=threshold)
--   counted     = decorationactivityitem type=20, asid∈本活动规则asids, state NOT IN (1,3)
--   content     = 现役引擎同构文本(12-29 生产采样核对): 段间'；', 主材段后接外销段,
--                 尾部='活动期内主材预存净额X元'[+'；活动外销款Y元'], X/Y=厘→元截断
--   asid/奖品   = 首个非签约规则行的 asid, 奖品名/库存标志取 information.awardstock
-- 执行前置: ①活动窗内执行(12-31 18:00 前开奖, 过窗后本 SQL 自动空转=安全) ②低峰执行
--           ③批量入口 issueDecorationActivityItem 已于 2026-12-31 拍板撤除(598a95f62), 并发面仅剩实时事件触发(已齐单幂等跳过)
-- 幂等: 可重跑。实时券数(counted)含已补发数, 已齐单自动跳过; 引擎后续触发按 diff 自洽。
-- 回滚: 段8(注释态): DELETE 补发轨迹 + DELETE 补发券行(daiId > @maxDai 天然圈定本次范围)。
-- 验证: 段6(补发后残缺应为 0 行) + 事后只读复扫缺口合计=0。
-- ============================================================================

-- ---------- 段0: 基线 ----------
SET @maxDai = (SELECT COALESCE(MAX(daiId), 0) FROM decoration.decorationactivityitem);
SET @cuid   = 34;  -- 补发轨迹操作人(uid, 121/122/123 号同款=白添宇)

-- ---------- 段1: 在窗活动清单(执行前人工过目) ----------
SELECT aid, name, company, startTime, endTime
FROM information.activity
WHERE type = 20 AND status = 0
  AND (startTime IS NULL OR startTime <= NOW())
  AND (endTime IS NULL OR endTime >= NOW())
ORDER BY company, aid;

-- ---------- 段2: 构建缺口清单(tmp 物化; 段2b 预览人工确认后再跑段3) ----------
DROP TABLE IF EXISTS decoration.tmp_lottery_split_20261230;
CREATE TABLE decoration.tmp_lottery_split_20261230 (
  orderId VARCHAR(20), aid INT, ent INT, materialNet BIGINT, oalesNet BIGINT,
  content VARCHAR(255), asid BIGINT, counted INT,
  PRIMARY KEY (orderId, aid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO decoration.tmp_lottery_split_20261230
  (orderId, aid, ent, materialNet, oalesNet, content, asid, counted)
SELECT
  b.orderId,
  b.aid,
  -- ent: 应得张数(12-23 分算口径: 主材/外销各自过档取整再相加)
  (SELECT SUM(CASE
      WHEN r.ruleType = 1 THEN IF(b.signed, r.tickets, 0)
      WHEN r.ruleType = 2 THEN
        IF(r.perAmount > 0 AND b.materialNet >= r.perAmount,
           IF(r.maxTickets > 0, LEAST(FLOOR(b.materialNet / r.perAmount) * r.tickets, r.maxTickets),
                               FLOOR(b.materialNet / r.perAmount) * r.tickets), 0)
        + IF(b.hasOales AND r.perAmount > 0 AND b.oalesNet >= r.perAmount,
             IF(r.maxTickets > 0, LEAST(FLOOR(b.oalesNet / r.perAmount) * r.tickets, r.maxTickets),
                                 FLOOR(b.oalesNet / r.perAmount) * r.tickets), 0)
      WHEN r.ruleType = 3 THEN
        IF(b.materialNet >= r.threshold, r.tickets, 0)
        + IF(b.hasOales AND b.oalesNet >= r.threshold, r.tickets, 0)
      ELSE 0 END)
   FROM information.activityrule r
   WHERE r.aid = b.aid AND r.status = 0 AND r.ruleType IN (1,2,3)),
  b.materialNet,
  b.oalesNet,
  -- content: 现役引擎同构文本(回收锚=规则段, 措辞一字不差; 外销段紧跟同规则主材段之后)
  CONCAT(b.activityName, '：',
    (SELECT GROUP_CONCAT(CASE
           WHEN r.ruleType = 1 AND b.signed
             THEN CONCAT('签约赠', r.tickets, '张')
           WHEN r.ruleType = 2 AND r.perAmount > 0 AND b.materialNet >= r.perAmount
             THEN CONCAT('预存主材款每满', r.perAmount/1000, '元赠', r.tickets, '张',
                   IF(b.hasOales AND b.oalesNet >= r.perAmount,
                      CONCAT('；活动外销款每满', r.perAmount/1000, '元赠', r.tickets, '张'), ''))
           WHEN r.ruleType = 2
             THEN IF(b.hasOales AND b.oalesNet >= r.perAmount,
                     CONCAT('活动外销款每满', r.perAmount/1000, '元赠', r.tickets, '张'), NULL)
           WHEN r.ruleType = 3 AND b.materialNet >= r.threshold
             THEN CONCAT('预存主材款满', r.threshold/1000, '元赠', r.tickets, '张',
                   IF(b.hasOales AND b.oalesNet >= r.threshold,
                      CONCAT('；活动外销款满', r.threshold/1000, '元赠', r.tickets, '张'), ''))
           WHEN r.ruleType = 3
             THEN IF(b.hasOales AND b.oalesNet >= r.threshold,
                     CONCAT('活动外销款满', r.threshold/1000, '元赠', r.tickets, '张'), NULL)
           ELSE NULL END
           ORDER BY r.sort, r.arid SEPARATOR '；')
     FROM information.activityrule r
     WHERE r.aid = b.aid AND r.status = 0),
    '；活动期内主材预存净额', TRUNCATE(b.materialNet/1000, 0), '元',
    IF(b.hasOales AND b.oalesNet <> 0, CONCAT('；活动外销款', TRUNCATE(b.oalesNet/1000, 0), '元'), '')),
  -- asid: 引擎同款 = 首个非签约规则行(全签约取首行)
  COALESCE(
    (SELECT r.asid FROM information.activityrule r
     WHERE r.aid = b.aid AND r.status = 0 AND r.ruleType <> 1
     ORDER BY r.sort, r.arid LIMIT 1),
    (SELECT r.asid FROM information.activityrule r
     WHERE r.aid = b.aid AND r.status = 0
     ORDER BY r.sort, r.arid LIMIT 1)),
  -- counted: 实时有效券数(type=20, 排除失效/退货)
  (SELECT COUNT(*) FROM decoration.decorationactivityitem i
   WHERE i.orderId = b.orderId AND i.type = 20 AND i.state NOT IN (1,3)
     AND i.asid IN (SELECT r2.asid FROM information.activityrule r2
                    WHERE r2.aid = b.aid AND r2.status = 0))
FROM (
  SELECT t.orderId, t.aid, t.signed, t.hasOales,
         t.materialNet,
         t.oalesNet,
         a.name AS activityName
  FROM (
    SELECT d.orderId, a.aid AS aid,
      COALESCE((SELECT SUM(CASE WHEN p.type = 1 THEN p.recharge WHEN p.type = 0 THEN -p.recharge ELSE 0 END)
                FROM payment.payment p
                WHERE p.orderId = d.orderId AND p.paymentType = 2 AND p.status IN (1,2)
                  AND (a.startTime IS NULL OR p.createTime >= a.startTime)
                  AND (a.endTime IS NULL OR p.createTime <= a.endTime)), 0) AS materialNet,
      -- 外销净额: 仅规则含 ruleType=4 标记行的活动才计(引擎闸门: 无标记行连查询都不发生)
      CASE WHEN EXISTS (SELECT 1 FROM information.activityrule g
                        WHERE g.aid = a.aid AND g.status = 0 AND g.ruleType = 4)
           THEN COALESCE((SELECT SUM(o.total) FROM sales.oales o
                          WHERE o.orderId = d.orderId AND EXISTS (
                            SELECT 1 FROM payment.oalespayment op JOIN payment.oalesreceipt r ON op.orid = r.orid
                            WHERE op.oid = o.oid AND op.status IN (1,2)
                              AND (a.startTime IS NULL OR r.collectTime >= a.startTime)
                              AND (a.endTime IS NULL OR r.collectTime <= a.endTime))), 0)
           ELSE 0 END AS oalesNet,
      EXISTS (SELECT 1 FROM information.activityrule g
              WHERE g.aid = a.aid AND g.status = 0 AND g.ruleType = 4) AS hasOales,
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
       t.materialNet, t.oalesNet, t.content
FROM decoration.tmp_lottery_split_20261230 t
JOIN information.activity a ON a.aid = t.aid
WHERE t.ent > t.counted
ORDER BY t.aid, t.orderId;

-- ---------- 段3: 补发券行(nums 展开 × 缺口张数; 实时数守卫, 幂等) ----------
INSERT INTO decoration.decorationactivityitem
  (aId, asid, orderId, activityName, activityItemName, type, state, atttype, num, money, expendPrice, discountPrice, isPrefor, isStock, isPayment, cuid, content, createTime)
SELECT t.aid, t.asid, t.orderId, a.name, w.name, 20, 0, 0, 1, 0, 0, 0, 1, w.isStock, 1, @cuid, t.content, NOW()
FROM decoration.tmp_lottery_split_20261230 t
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
FROM decoration.tmp_lottery_split_20261230 t
JOIN (SELECT orderId, aid, COUNT(*) AS counted_now
      FROM decoration.decorationactivityitem
      WHERE type = 20 AND state NOT IN (1,3) GROUP BY orderId, aid) c
  ON c.orderId = t.orderId AND c.aid = t.aid
WHERE t.ent > c.counted_now;

-- ---------- 段7: 清理 ----------
DROP TABLE IF EXISTS decoration.tmp_lottery_split_20261230;

-- ---------- 段8: 回滚(需要时去掉注释执行) ----------
-- DELETE rec FROM decoration.decorationactivityrecord rec
-- JOIN decoration.decorationactivityitem dai ON rec.daiid = dai.daiId
-- WHERE dai.daiId > @maxDai;
-- DELETE FROM decoration.decorationactivityitem WHERE daiId > @maxDai;
