-- ============================================================
-- 双人海外玩翻天抽奖券 终验四件套（2026-12-31 开奖日）
-- 口径: 确认口径 status IN(1,2) + 品牌门槛(方林/屿林3万/恩林/爱林2万/1918别墅6万) + 外销落款(28家)
-- 使用: 每条单独执行; ①③为重查询(1~2分钟); 输出超~300行须分批(云助手~24KB静默截断)
-- ============================================================

-- ① 池纯净度: state=0 超出确认应得 → 期望 0 行
SELECT t.aid, MAX(t.company_name) AS cn, COUNT(*) AS pollute_orders, SUM(t.s0 - t.ent12) AS pool_excess FROM (
  SELECT x.*,
    ((x.sgn + IF(x.net12 >= (CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(x.net12/(CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0) + IF(x.o4=1 AND x.oalesNet >= (CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(x.oalesNet/(CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0))) AS ent12
  FROM (
  SELECT d.orderId, a.aid, cn.name AS company_name,
    COALESCE(c.net12,0) AS net12, COALESCE(oal.oalesNet,0) AS oalesNet,
    CASE WHEN d.status NOT IN (4,5,6) AND ((d.contractTime >= a.startTime AND d.contractTime <= a.endTime) OR (d.precontractTime IS NOT NULL AND d.precontractTime >= a.startTime AND d.precontractTime <= a.endTime)) THEN 1 ELSE 0 END AS sgn,
    COALESCE(iss.cnt,0) AS issued, COALESCE(s0.s0,0) AS s0,
    IF(o4.aid IS NULL,0,1) AS o4
  FROM decoration.decoration d
  JOIN information.activity a ON a.company=d.company AND a.type=20 AND a.status=0
    AND (a.startTime IS NULL OR a.startTime <= '2026-12-31 23:59:59') AND (a.endTime IS NULL OR a.endTime >= '2026-11-01 00:00:00')
  JOIN communion.company cn ON cn.cid=a.company
  LEFT JOIN (SELECT aid FROM information.activityrule WHERE ruleType=4 AND status=0 GROUP BY aid) o4 ON o4.aid=a.aid
  LEFT JOIN (
    SELECT dd.orderId, aa.aid AS aid, SUM(CASE WHEN p.type=1 THEN p.recharge WHEN p.type=0 THEN -p.recharge ELSE 0 END) AS net12
    FROM payment.payment p
    JOIN decoration.decoration dd ON dd.orderId=p.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE p.paymentType=2 AND p.status IN (1,2) AND p.createTime >= aa.startTime AND p.createTime <= aa.endTime
    GROUP BY dd.orderId, aa.aid
  ) c ON c.orderId=d.orderId AND c.aid=a.aid
  LEFT JOIN (
    SELECT o.orderId, aa.aid AS aid, SUM(o.total) AS oalesNet
    FROM sales.oales o
    JOIN payment.oalespayment op2 ON op2.oid=o.oid AND op2.status IN (1,2)
    JOIN payment.oalesreceipt r ON r.orid=op2.orid
    JOIN decoration.decoration dd ON dd.orderId=o.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE o.status != 6 AND r.collectTime >= aa.startTime AND r.collectTime <= aa.endTime
    GROUP BY o.orderId, aa.aid
  ) oal ON oal.orderId=d.orderId AND oal.aid=a.aid
  LEFT JOIN (
    SELECT i.orderId, i.aId AS aid, COUNT(*) AS cnt
    FROM decoration.decorationactivityitem i
    JOIN (SELECT aid, asid FROM information.activityrule WHERE status=0 GROUP BY aid, asid) ir ON ir.aid=i.aId AND ir.asid=i.asid
    WHERE i.type=20 AND i.state NOT IN (1,3) AND IFNULL(i.uniqueId, '') <> 'MANUAL'
    GROUP BY i.orderId, i.aId
  ) iss ON iss.orderId=d.orderId AND iss.aid=a.aid
  LEFT JOIN (
    SELECT i2.orderId, i2.aId AS aid, COUNT(*) AS s0
    FROM decoration.decorationactivityitem i2
    WHERE i2.type=20 AND i2.state=0 AND IFNULL(i2.uniqueId, '') <> 'MANUAL'
    GROUP BY i2.orderId, i2.aId
  ) s0 ON s0.orderId=d.orderId AND s0.aid=a.aid
  WHERE d.status NOT IN (4,6)
    AND ( (d.contractTime >= a.startTime AND d.contractTime <= a.endTime)
       OR (d.precontractTime IS NOT NULL AND d.precontractTime >= a.startTime AND d.precontractTime <= a.endTime)
       OR c.orderId IS NOT NULL OR oal.orderId IS NOT NULL )

  ) x
) t WHERE t.s0 > t.ent12 GROUP BY t.aid ORDER BY pool_excess DESC LIMIT 60;
-- ② 精确游离: 废单/重签/资金已退单上的 state=0 券(按引擎口径 sign=0 重算应得) → 期望 0 行
SELECT t.orderId, t.aid, t.dstatus, t.s0, t.net12, t.oalesNet,
  (IF(t.dstatus IN (4,5,6), 0, t.sgn) + IF(t.net12 >= (CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(t.net12/(CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0) + IF(t.o4=1 AND t.oalesNet >= (CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(t.oalesNet/(CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0)) AS ent_engine
FROM (
  SELECT d.orderId, a.aid, d.status AS dstatus, COALESCE(c.net12,0) AS net12, COALESCE(oal.oalesNet,0) AS oalesNet,
    CASE WHEN d.status NOT IN (4,5,6) AND ((d.contractTime >= a.startTime AND d.contractTime <= a.endTime) OR (d.precontractTime IS NOT NULL AND d.precontractTime >= a.startTime AND d.precontractTime <= a.endTime)) THEN 1 ELSE 0 END AS sgn,
    IF(o4.aid IS NULL,0,1) AS o4, COALESCE(s0.s0,0) AS s0
  FROM decoration.decoration d
  JOIN information.activity a ON a.company=d.company AND a.type=20 AND a.status=0
  JOIN communion.company cn ON cn.cid=a.company
  LEFT JOIN (SELECT aid FROM information.activityrule WHERE ruleType=4 AND status=0 GROUP BY aid) o4 ON o4.aid=a.aid
  LEFT JOIN (
    SELECT dd.orderId, aa.aid AS aid, SUM(CASE WHEN p.type=1 THEN p.recharge WHEN p.type=0 THEN -p.recharge ELSE 0 END) AS net12
    FROM payment.payment p
    JOIN decoration.decoration dd ON dd.orderId=p.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE p.paymentType=2 AND p.status IN (1,2) AND p.createTime >= aa.startTime AND p.createTime <= aa.endTime
    GROUP BY dd.orderId, aa.aid
  ) c ON c.orderId=d.orderId AND c.aid=a.aid
  LEFT JOIN (
    SELECT o.orderId, aa.aid AS aid, SUM(o.total) AS oalesNet
    FROM sales.oales o
    JOIN payment.oalespayment op2 ON op2.oid=o.oid AND op2.status IN (1,2)
    JOIN payment.oalesreceipt r ON r.orid=op2.orid
    JOIN decoration.decoration dd ON dd.orderId=o.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE o.status != 6 AND r.collectTime >= aa.startTime AND r.collectTime <= aa.endTime
    GROUP BY o.orderId, aa.aid
  ) oal ON oal.orderId=d.orderId AND oal.aid=a.aid
  LEFT JOIN (
    SELECT i2.orderId, i2.aId AS aid, COUNT(*) AS s0
    FROM decoration.decorationactivityitem i2
    WHERE i2.type=20 AND i2.state=0 AND IFNULL(i2.uniqueId, '') <> 'MANUAL'
    GROUP BY i2.orderId, i2.aId
  ) s0 ON s0.orderId=d.orderId AND s0.aid=a.aid
  WHERE d.status NOT IN (4,6) OR EXISTS (SELECT 1 FROM decoration.decorationactivityitem i3 WHERE i3.orderId=d.orderId AND i3.type=20 AND i3.state=0)
) t
WHERE t.s0 > 0 AND ((IF(t.dstatus IN (4,5,6), 0, t.sgn) + IF(t.net12 >= (CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(t.net12/(CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0) + IF(t.o4=1 AND t.oalesNet >= (CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(t.oalesNet/(CASE WHEN t.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN t.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0)) < t.s0)
ORDER BY t.aid, t.orderId
LIMIT 400;

-- ③ 全量偏差(按aid聚合): over_tk=超发 miss_tk=漏发 → 期望全aid 0(miss允许关窗前新确认收款漂移)
SELECT t.aid, MAX(t.company_name) AS cn, SUM(t.issued > t.ent12) AS over_orders, SUM(GREATEST(t.issued - t.ent12,0)) AS over_tk, SUM(t.ent12 > t.issued) AS miss_orders, SUM(GREATEST(t.ent12 - t.issued,0)) AS miss_tk FROM (
  SELECT x.*,
    ((x.sgn + IF(x.net12 >= (CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(x.net12/(CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0) + IF(x.o4=1 AND x.oalesNet >= (CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END), FLOOR(x.oalesNet/(CASE WHEN x.aid IN (3553,3575,3580,3581,3583,3593,3603,3606,3615) THEN 60000000 WHEN x.aid IN (3557,3558,3563,3564,3565,3566,3567,3568,3569,3570,3572,3585,3587,3588,3590,3591,3592,3594,3596,3602,3605,3608,3614,3618,3620) THEN 20000000 ELSE 30000000 END)), 0))) AS ent12
  FROM (
  SELECT d.orderId, a.aid, cn.name AS company_name,
    COALESCE(c.net12,0) AS net12, COALESCE(oal.oalesNet,0) AS oalesNet,
    CASE WHEN d.status NOT IN (4,5,6) AND ((d.contractTime >= a.startTime AND d.contractTime <= a.endTime) OR (d.precontractTime IS NOT NULL AND d.precontractTime >= a.startTime AND d.precontractTime <= a.endTime)) THEN 1 ELSE 0 END AS sgn,
    COALESCE(iss.cnt,0) AS issued, COALESCE(s0.s0,0) AS s0,
    IF(o4.aid IS NULL,0,1) AS o4
  FROM decoration.decoration d
  JOIN information.activity a ON a.company=d.company AND a.type=20 AND a.status=0
    AND (a.startTime IS NULL OR a.startTime <= '2026-12-31 23:59:59') AND (a.endTime IS NULL OR a.endTime >= '2026-11-01 00:00:00')
  JOIN communion.company cn ON cn.cid=a.company
  LEFT JOIN (SELECT aid FROM information.activityrule WHERE ruleType=4 AND status=0 GROUP BY aid) o4 ON o4.aid=a.aid
  LEFT JOIN (
    SELECT dd.orderId, aa.aid AS aid, SUM(CASE WHEN p.type=1 THEN p.recharge WHEN p.type=0 THEN -p.recharge ELSE 0 END) AS net12
    FROM payment.payment p
    JOIN decoration.decoration dd ON dd.orderId=p.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE p.paymentType=2 AND p.status IN (1,2) AND p.createTime >= aa.startTime AND p.createTime <= aa.endTime
    GROUP BY dd.orderId, aa.aid
  ) c ON c.orderId=d.orderId AND c.aid=a.aid
  LEFT JOIN (
    SELECT o.orderId, aa.aid AS aid, SUM(o.total) AS oalesNet
    FROM sales.oales o
    JOIN payment.oalespayment op2 ON op2.oid=o.oid AND op2.status IN (1,2)
    JOIN payment.oalesreceipt r ON r.orid=op2.orid
    JOIN decoration.decoration dd ON dd.orderId=o.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE o.status != 6 AND r.collectTime >= aa.startTime AND r.collectTime <= aa.endTime
    GROUP BY o.orderId, aa.aid
  ) oal ON oal.orderId=d.orderId AND oal.aid=a.aid
  LEFT JOIN (
    SELECT i.orderId, i.aId AS aid, COUNT(*) AS cnt
    FROM decoration.decorationactivityitem i
    JOIN (SELECT aid, asid FROM information.activityrule WHERE status=0 GROUP BY aid, asid) ir ON ir.aid=i.aId AND ir.asid=i.asid
    WHERE i.type=20 AND i.state NOT IN (1,3) AND IFNULL(i.uniqueId, '') <> 'MANUAL'
    GROUP BY i.orderId, i.aId
  ) iss ON iss.orderId=d.orderId AND iss.aid=a.aid
  LEFT JOIN (
    SELECT i2.orderId, i2.aId AS aid, COUNT(*) AS s0
    FROM decoration.decorationactivityitem i2
    WHERE i2.type=20 AND i2.state=0 AND IFNULL(i2.uniqueId, '') <> 'MANUAL'
    GROUP BY i2.orderId, i2.aId
  ) s0 ON s0.orderId=d.orderId AND s0.aid=a.aid
  WHERE d.status NOT IN (4,6)
    AND ( (d.contractTime >= a.startTime AND d.contractTime <= a.endTime)
       OR (d.precontractTime IS NOT NULL AND d.precontractTime >= a.startTime AND d.precontractTime <= a.endTime)
       OR c.orderId IS NOT NULL OR oal.orderId IS NOT NULL )

  ) x
) t GROUP BY t.aid HAVING over_orders > 0 OR miss_orders > 0 ORDER BY over_tk DESC LIMIT 60;
-- ④ 开奖池规模: state=0 各 aid 计数, 含手动添加的券(开奖读取口径=type=20 AND state=0)
SELECT aId, COUNT(*) AS pool FROM decoration.decorationactivityitem WHERE type=20 AND state=0 GROUP BY aId ORDER BY pool DESC LIMIT 12;
