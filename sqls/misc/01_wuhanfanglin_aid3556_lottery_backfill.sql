-- 用途: 武汉方林(company=8)双人海外玩翻天活动(aid=3556, 窗口2026-11-01 00:00 ~ 2026-12-31 18:00)抽奖券漏发补齐
-- 口径: 收款登记即计(status IN 0,1,2), 应得=窗内签约赠1张(单状态非4/5/6)+FLOOR(窗内主材净额/3000万, 无封顶), 补齐至应得; 审计快照=105单440张
-- 幂等: 守卫=有效券数(state∉1,3)<应得数, 可重跑、与引擎补发互斥; 前置=执行前勿让引擎再跑全量补发; 回滚=UPDATE decorationactivityitem SET state=1 WHERE aId=3556 AND type=20 AND no IS NULL
INSERT INTO decoration.decorationactivityitem
  (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime)
SELECT 3556, t.orderId, 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34,
  CONCAT('双人海外玩翻天：',
    CASE WHEN t.sgn=1 THEN '签约赠1张' ELSE '' END,
    CASE WHEN t.sgn=1 AND t.ev>=1 THEN '；' ELSE '' END,
    CASE WHEN t.ev>=1 THEN '预存主材款每满30000元赠1张' ELSE '' END,
    '；活动期内主材预存净额', FLOOR(t.net/1000), '元'),
  NOW()
FROM (
  SELECT d.orderId,
    (CASE WHEN d.status NOT IN (4,5,6) AND ((d.contractTime BETWEEN '2026-11-01 00:00:00' AND '2026-12-31 18:00:00') OR (d.precontractTime BETWEEN '2026-11-01 00:00:00' AND '2026-12-31 18:00:00')) THEN 1 ELSE 0 END) AS sgn,
    (CASE WHEN COALESCE(c.net,0) >= 30000000 THEN FLOOR(COALESCE(c.net,0)/30000000) ELSE 0 END) AS ev,
    COALESCE(c.net,0) AS net,
    (CASE WHEN d.status NOT IN (4,5,6) AND ((d.contractTime BETWEEN '2026-11-01 00:00:00' AND '2026-12-31 18:00:00') OR (d.precontractTime BETWEEN '2026-11-01 00:00:00' AND '2026-12-31 18:00:00')) THEN 1 ELSE 0 END
     + CASE WHEN COALESCE(c.net,0) >= 30000000 THEN FLOOR(COALESCE(c.net,0)/30000000) ELSE 0 END) AS ent,
    COALESCE(i.cnt,0) AS issued
  FROM decoration.decoration d
  LEFT JOIN (
    SELECT p.orderId, SUM(CASE WHEN p.type=1 THEN p.recharge WHEN p.type=0 THEN -p.recharge ELSE 0 END) AS net
    FROM payment.payment p
    WHERE p.paymentType=2 AND p.status IN (0,1,2) AND p.createTime >= '2026-11-01 00:00:00' AND p.createTime <= '2026-12-31 18:00:00'
      AND EXISTS (SELECT 1 FROM decoration.decoration d2 WHERE d2.orderId=p.orderId AND d2.company=8)
    GROUP BY p.orderId
  ) c ON c.orderId=d.orderId
  LEFT JOIN (
    SELECT orderId, COUNT(*) AS cnt FROM decoration.decorationactivityitem
    WHERE aId=3556 AND type=20 AND state NOT IN (1,3) GROUP BY orderId
  ) i ON i.orderId=d.orderId
  WHERE d.company=8 AND d.status NOT IN (4,6)
    AND ((d.contractTime BETWEEN '2026-11-01 00:00:00' AND '2026-12-31 18:00:00') OR (d.precontractTime BETWEEN '2026-11-01 00:00:00' AND '2026-12-31 18:00:00') OR c.orderId IS NOT NULL)
  HAVING ent > issued
) t
JOIN (SELECT 1 s UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
      UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
      UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25) seq ON seq.s <= t.ent - t.issued
LEFT JOIN (
  SELECT orderId, COUNT(*) AS cnt FROM decoration.decorationactivityitem
  WHERE aId=3556 AND type=20 AND state NOT IN (1,3) GROUP BY orderId
) i2 ON i2.orderId=t.orderId
WHERE COALESCE(i2.cnt,0) < t.ent;

INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`)
SELECT 3556, x.daiId, 34, NOW(), 0, '抽奖券自动发放'
FROM decoration.decorationactivityitem x
LEFT JOIN (SELECT daiid, COUNT(*) AS rc FROM decoration.decorationactivityrecord WHERE type=0 GROUP BY daiid) r ON r.daiid=x.daiId
WHERE x.aId=3556 AND x.type=20 AND x.no IS NULL AND COALESCE(r.rc,0) = 0;

UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0')) WHERE aId=3556 AND type=20 AND no IS NULL;
