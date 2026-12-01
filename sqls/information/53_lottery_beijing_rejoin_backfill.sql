-- ============================================================================
-- 文件: 53_lottery_beijing_rejoin_backfill.sql
-- 库表: information.activity / decoration.decorationactivityitem
-- 用途: 双人海外玩翻天——北京三公司重新参与 + 存量补券(2026-12-01, 用户拍板):
--       44号(2026-11-04)曾将北京三活动停用(41号按名称LIKE误带入, 用户当时拍板退出),
--       现按新拍板重新参与: 北京三家规则行完整健在(44号只停活动未动规则)
--       ① 段1 活动重新启用: aid 3613(91 北京方林装饰)/3614(92 北京方林整装)/3615(93 北京方林大宅)
--          status 1→0(窗 2026-11-01~12-31 18:00 仍在窗), 即回滚 44号段2.1
--       ② 段2/段3 存量补券(引擎粒度, 按单计算):
--          签约赠 72 张 = 窗内签约单(91:16 + 92:56, 93:0), 命中 ruleType=1(签约赠1张/单)
--          每满赠 89 张 = 主材预付单粒度净额≥30000元 达标单(91:37单/92:9单)按 floor(net/30000元)
--                       逐单计张(91:75张 + 92:14张), 命中 ruleType=2(每满30000元赠1张, maxTickets=0不封顶)
--          合计应发 161 张; 引擎口径实证 = payment.payment type=1收正/0提现负, status IN(1,2),
--          createTime 落窗, paymentType=2(主材预付), 按单 SUM(recharge) —— 不含场外款(北京无 ruleType=4 行)
--       ③ 段4 no 回填(LT+daiId, 引擎同款)
--       补发后北京新签约/新收款走既有插桩(DecorationContractServiceImpl/PaymentServiceImpl)自动发放
-- 券行严格仿引擎产物: type=20/atttype=0/state=0/stateType=0/num=1/isPrefor=1/isStock=1/isPayment=1/
--       isAffirm=0/content 发放说明/expireTime=+60天(29号范式); 引擎 countDecorationActivityItemForLottery
--       按 type=20 计数认账, 部署新 jar 后重触发不重复补
-- 执行前置条件(生产干跑 2026-12-01):
--       ① 三活动 status=1 且窗内; ② 残留券=0张(44号已删净); ③ 规则行 6 条健在(asid=12672 全局奖品);
--       ④ 达标单 46 单/应发每满 89 张 + 签约单 72 张 = 161
-- 回滚方式: UPDATE activity status=1 WHERE aid IN(...) + DELETE 券 WHERE aid IN(...) AND no LIKE 'LT%'
-- 幂等性: NOT EXISTS 按单+content 类别判重, 重跑零效果; 段1 状态守卫
-- ============================================================================

-- ============ 段0、自检(只读) ============

-- 0.1 三活动存在且停用中(期望3行 status=1)
SELECT aid, company, status FROM information.activity
WHERE aid IN (3613,3614,3615) AND name='双人海外玩翻天';

-- 0.2 残留券(期望0行; >0 行则段3判重仍安全但需人工核对来源)
SELECT COUNT(*) AS leftover_expect0 FROM decoration.decorationactivityitem WHERE aid IN (3613,3614,3615);

-- ============ 段1、活动重新启用(影响行数必须=3; 回滚=同句status改回1) ============

UPDATE information.activity SET status = 0
WHERE aid IN (3613,3614,3615) AND name='双人海外玩翻天' AND status=1;

-- ============ 段2、签约赠补发(期望影响72行; 16+56+0) ============

INSERT INTO decoration.decorationactivityitem
    (aid, asid, orderId, activityName, activityItemName, type, atttype, state, stateType,
     num, money, expendPrice, discountPrice, isPrefor, isStock, isPayment, isAffirm,
     cuid, createTime, content, expireTime)
SELECT a.aid, 12672, d.orderId, '双人海外玩翻天', '双人海外玩翻天抽奖券', 20, 0, 0, 0,
       1, 0, 0, 0, 1, 1, 1, 0,
       34, NOW(), '双人海外玩翻天：签约赠1张（北京重新参与补发: 窗内签约, 2026-12-01）',
       DATE_ADD(NOW(), INTERVAL 60 DAY)
FROM decoration.decoration d
JOIN information.activity a ON a.company = d.company AND a.name = '双人海外玩翻天' AND a.aid IN (3613,3614,3615)
WHERE d.company IN (91,92,93)
  AND d.contractTime IS NOT NULL
  AND d.contractTime >= '2026-11-01 00:00:00' AND d.contractTime <= '2026-12-31 18:00:00'
  AND NOT EXISTS (
    SELECT 1 FROM decoration.decorationactivityitem dai
    WHERE dai.orderId = d.orderId AND dai.type = 20 AND dai.content LIKE '%签约赠%'
  );

-- ============ 段3、预存每满补发(期望影响89行; 75+14+0; 数字序列1~12=单最大应发12张封顶) ============

INSERT INTO decoration.decorationactivityitem
    (aid, asid, orderId, activityName, activityItemName, type, atttype, state, stateType,
     num, money, expendPrice, discountPrice, isPrefor, isStock, isPayment, isAffirm,
     cuid, createTime, content, expireTime)
SELECT a.aid, 12672, t.orderId, '双人海外玩翻天', '双人海外玩翻天抽奖券', 20, 0, 0, 0,
       1, 0, 0, 0, 1, 1, 1, 0,
       34, NOW(), CONCAT('双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额', t.net DIV 1000, '元（北京重新参与补发: 第', s.n, '张, 2026-12-01）'),
       DATE_ADD(NOW(), INTERVAL 60 DAY)
FROM (
    SELECT p.company, p.orderId,
           SUM(CASE WHEN p.type = 1 THEN p.recharge WHEN p.type = 0 THEN -p.recharge ELSE 0 END) AS net,
           FLOOR(SUM(CASE WHEN p.type = 1 THEN p.recharge WHEN p.type = 0 THEN -p.recharge ELSE 0 END) / 30000000) AS due
    FROM payment.payment p
    WHERE p.company IN (91,92,93) AND p.paymentType = 2 AND p.status IN (1,2)
      AND p.createTime >= '2026-11-01 00:00:00' AND p.createTime <= '2026-12-31 18:00:00'
    GROUP BY p.company, p.orderId
    HAVING net >= 30000000
) t
JOIN information.activity a ON a.company = t.company AND a.name = '双人海外玩翻天' AND a.aid IN (3613,3614,3615)
JOIN (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
      UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12) s
  ON s.n <= t.due
WHERE NOT EXISTS (
    SELECT 1 FROM decoration.decorationactivityitem dai
    WHERE dai.orderId = t.orderId AND dai.type = 20 AND dai.content LIKE '%每满%' AND dai.content LIKE CONCAT('%第', s.n, '张%')
);

-- ============ 段4、no 回填(LT+daiId, 引擎同款; 段2/段3 的 INSERT 未带 no, 此句统一回填) ============

UPDATE decoration.decorationactivityitem
SET no = CONCAT('LT', LPAD(daiId, 8, '0'))
WHERE aid IN (3613,3614,3615) AND no IS NULL AND type = 20;

-- ============ 验证段 ============

-- 1. 活动已启用(期望3行 status=0)
SELECT aid, company, status FROM information.activity WHERE aid IN (3613,3614,3615);

-- 2. 补发总量(期望=161; 签约赠72 + 每满89)
SELECT SUM(content LIKE '%签约赠%') AS signCoupons_expect72,
       SUM(content LIKE '%每满%') AS perAmountCoupons_expect89,
       COUNT(*) AS total_expect161
FROM decoration.decorationactivityitem WHERE aid IN (3613,3614,3615);

-- 3. no 序列完整(期望 total=161 且无 NULL no)
SELECT COUNT(*) AS noNull_expect0 FROM decoration.decorationactivityitem
WHERE aid IN (3613,3614,3615) AND (no IS NULL OR no NOT LIKE 'LT%');

-- 回滚: UPDATE information.activity SET status=1 WHERE aid IN (3613,3614,3615);
--       DELETE FROM decoration.decorationactivityitem WHERE aid IN (3613,3614,3615) AND no LIKE 'LT%';
