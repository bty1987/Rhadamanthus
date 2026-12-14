-- 用途: 装修单2612100126发放1件集团-潜水艇卫浴组合(asid=13157, type=31限量物品)
--       aid/activityName 取该单公司在窗(status=0)且配置了 asid=13157 的活动; num=1000(1件, 毫口径);
--       money/isPrefor/isPayment 取13157库存行; state=0初始(走物品领取链); isStock=1不计(防领取/退货双扣);
--       stateType=0必带(NOT NULL无默认)
-- 前置: 该单公司在窗活动已配置 asid=13157; 幂等(NOT EXISTS), 可重跑
-- 回滚: DELETE FROM decoration.decorationactivityitem WHERE asid=13157 AND orderId='2612100126';
-- 验证: SELECT daiId, orderId, aId, activityName, activityItemName, type, state, num, money
--         FROM decoration.decorationactivityitem WHERE asid=13157 AND orderId='2612100126';  -- 应1行

INSERT INTO decoration.decorationactivityitem
  (aId, orderId, asid, activityName, activityItemName, type, atttype, num, money, stateType, isStock, isPrefor, isPayment, isAffirm, state, cuid, content, createTime)
SELECT h.aid, h.orderId, 13157, h.activity, s.name, 31, 0, 1000, s.unitPrice, 0, 1, s.isPrefor, s.isPayment, 0, 0, NULL, '集团-潜水艇卫浴组合限量物品发放(2026-12-14)', NOW()
  FROM (
    SELECT d.orderId, MIN(ai.aid) AS aid, MIN(a2.name) AS activity
      FROM decoration.decoration d
      JOIN information.activity a2 ON a2.company = d.company AND a2.status = 0
      JOIN information.activityitem ai ON ai.aid = a2.aid AND ai.asid = 13157
     WHERE d.orderId = '2612100126'
     GROUP BY d.orderId
  ) h
  JOIN information.awardstock s ON s.asId = 13157
 WHERE NOT EXISTS (SELECT 1 FROM decoration.decorationactivityitem x
                    WHERE x.orderId = h.orderId AND x.asid = 13157 AND x.type = 31);
