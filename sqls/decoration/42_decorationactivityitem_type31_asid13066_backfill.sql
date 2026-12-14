-- 用途: 9个装修单补集团-舒达床垫限量物品行(decorationactivityitem, type=31, asid=13066)
--       aid/activityName 取该单公司在窗(status=0)且配置了 asid=13066 的活动; num=1000(1件, 毫口径);
--       money=awardstock.unitPrice; state=0初始(走物品领取链); isStock=1不计(防领取/退货双扣);
--       isPrefor/isPayment 取 13066 库存行配置; stateType=0必带(NOT NULL无默认)
-- 前置: 各单公司在窗活动已配置 asid=13066; 幂等(NOT EXISTS 同单同asid同type), 可重跑
-- 回滚: DELETE FROM decoration.decorationactivityitem WHERE asid=13066 AND type=31
--        AND orderId IN ('2611190225','2612060382','2612100401','2612110110','2612120129','2612120227','2612010110','2612080128','2612090036');
-- 验证: SELECT daiId, orderId, aId, activityName, type, state, num, money FROM decoration.decorationactivityitem
--        WHERE asid=13066 AND type=31 AND orderId IN (同上9单);  -- 应9行

INSERT INTO decoration.decorationactivityitem
  (aId, orderId, asid, activityName, activityItemName, type, atttype, num, money, stateType, isStock, isPrefor, isPayment, isAffirm, state, cuid, content, createTime)
SELECT h.aid, h.orderId, 13066, h.activity, s.name, 31, 0, 1000, s.unitPrice, 0, 1, s.isPrefor, s.isPayment, 0, 0, NULL, '集团-舒达床垫限量物品补录(2026-12-14)', NOW()
  FROM (
    SELECT d.orderId, MIN(ai.aid) AS aid, MIN(a2.name) AS activity
      FROM decoration.decoration d
      JOIN information.activity a2 ON a2.company = d.company AND a2.status = 0
      JOIN information.activityitem ai ON ai.aid = a2.aid AND ai.asid = 13066
     WHERE d.orderId IN ('2611190225', '2612060382', '2612100401', '2612110110', '2612120129', '2612120227', '2612010110', '2612080128', '2612090036')
     GROUP BY d.orderId
  ) h
  JOIN information.awardstock s ON s.asId = 13066
 WHERE NOT EXISTS (SELECT 1 FROM decoration.decorationactivityitem x
                    WHERE x.orderId = h.orderId AND x.asid = 13066 AND x.type = 31);
