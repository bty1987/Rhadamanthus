-- =====================================================================
-- 46号: 30限量券存量 num 1→1000(毫口径, 1张=1000), 并核对奖品金额/业绩标识
-- =====================================================================
-- 背景: 审批发放/积分商城同步的30限量券原写 num=1, 金额合计(money*num)只有面值的1/1000; 新代码已改写1000
-- 顺序: 先看①②, 确认标识无误后再部署新 jar, 部署后执行③, 执行后看④
-- 幂等: 可重跑(只处理 num=1)

-- ① 预览: 待修正行数(isPayment=0 的行修正后按面值计入 couponCut, 需重点核对)
SELECT isPayment, isPrefor, state, atttype, COUNT(*) AS total
  FROM decoration.decorationactivityitem
 WHERE type = 30 AND num = 1
 GROUP BY isPayment, isPrefor, state, atttype;

-- ② 核对: 30限量券对应奖品的标识(0计入/1不计入), 新 jar 审批发放时按此落行
SELECT DISTINCT s.asId, s.name, s.company, s.isPayment, s.isPrefor
  FROM information.activityitem ai
  JOIN information.awardstock s ON s.asId = ai.asid
 WHERE ai.type = 30
 ORDER BY s.isPayment, s.asId;

-- ③ 修正 num
UPDATE decoration.decorationactivityitem SET num = 1000 WHERE type = 30 AND num = 1;

-- ④ 验证: 应为 0
SELECT COUNT(*) AS remain FROM decoration.decorationactivityitem WHERE type = 30 AND num = 1;
