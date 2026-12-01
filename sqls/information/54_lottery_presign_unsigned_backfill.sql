-- ============================================================================
-- 文件: 54_lottery_presign_unsigned_backfill.sql
-- 库表: decoration.decorationactivityitem
-- 用途: 双人海外玩翻天——预签未签约单签约赠补发(2026-12-01, 用户要求先SQL补发不等jar):
--       口径 = 窗内(2026-11-01~12-31 18:00)预签(precontractTime落窗)且未签约(contractTime空)
--       且状态非废单(5)/重签(4)/终止(6) 的装修单, 每单补签约赠1张(规则ruleType=1, tickets=1);
--       主材预存净额写入content供对账(净额达标单的每满差额不在本脚本——等jar部署后批量接口补增量)
-- 生产干跑(2026-12-01): 19家公司/688单
--       (西安爱林148[92零券+56有每满]/长春爱林79[24+55]/大连方林68[67+1]/武汉爱林65[63+2]/
--        天津爱林52[25+27]/重庆爱林48[46+2]/合肥爱林46[28+18]/成都爱林41[32+9]/北京方林整装27[26+1]/
--        沈阳爱林21[21+0]/青岛爱林20[18+2]/南京爱林17[10+7]/哈尔滨爱林15[5+10]/沈北爱林13[12+1]/
--        宜昌爱林12[11+1]/安庆方林整装6[4+2]/沈阳方林整装5[5+0]/济南爱林4[4+0]/盘锦爱林1[1+0])
-- 券行严格仿引擎产物: type=20/atttype=0/state=0/stateType=0/num=1/isPrefor=1/isStock=1/isPayment=1/
--       isAffirm=0/cuid=34(信息化)/content含净额读数/expireTime=+60天; no=LT+daiId回填(引擎同款);
--       引擎countDecorationActivityItemForLottery按type=20计数认账, jar部署后批量接口差额对齐不重复
-- 与53号关系: 53号v2(启用北京三活动, 1行UPDATE)建议先于本脚本执行(顺序无强依赖, 本脚本活动JOIN不卡status);
--       jar部署后的批量接口(issueDecorationActivityItem.do逐活动aid)再跑一遍=差额对齐(含每满增量), 幂等零副作用
-- 执行前置条件: 段0清单行数=688(与干跑一致; 若有新增单随清单一并补发, 幂等安全)
-- 回滚方式: DELETE FROM decoration.decorationactivityitem WHERE content LIKE '%(补发: 预签未签约, 2026-12-01)%';
-- 幂等性: NOT EXISTS按单+签约赠判重, 重跑零效果
-- ============================================================================

-- ============ 段0、补发清单(执行前核对, 期望688行; 亦可先跑此段人工核对名单) ============

SELECT d.orderId, d.company, c.name AS companyName, d.precontractTime,
       IFNULL(t.net, 0) DIV 1000 AS netYuan
FROM decoration.decoration d
LEFT JOIN communion.company c ON c.cid = d.company
LEFT JOIN (SELECT p.orderId, SUM(CASE WHEN p.type = 1 THEN p.recharge WHEN p.type = 0 THEN -p.recharge ELSE 0 END) AS net
           FROM payment.payment p
           WHERE p.paymentType = 2 AND p.status IN (1,2)
             AND p.createTime >= '2026-11-01 00:00:00' AND p.createTime <= '2026-12-31 18:00:00'
           GROUP BY p.orderId) t ON t.orderId = d.orderId
WHERE d.precontractTime >= '2026-11-01 00:00:00' AND d.precontractTime <= '2026-12-31 18:00:00'
  AND d.contractTime IS NULL
  AND d.status NOT IN (4, 6)
ORDER BY d.company, d.orderId;

-- ============ 段1、批量补发签约赠(影响行数期望=688) ============

INSERT INTO decoration.decorationactivityitem
    (aid, asid, orderId, activityName, activityItemName, type, atttype, state, stateType,
     num, money, expendPrice, discountPrice, isPrefor, isStock, isPayment, isAffirm,
     cuid, createTime, content, expireTime)
SELECT a.aid, 12672, d.orderId, '双人海外玩翻天', '双人海外玩翻天抽奖券', 20, 0, 0, 0,
       1, 0, 0, 0, 1, 1, 1, 0,
       34, NOW(), CONCAT('双人海外玩翻天：签约赠1张；活动期内主材预存净额', IFNULL(t.net, 0) DIV 1000, '元（补发: 预签未签约, 2026-12-01）'),
       DATE_ADD(NOW(), INTERVAL 60 DAY)
FROM decoration.decoration d
LEFT JOIN (SELECT p.orderId, SUM(CASE WHEN p.type = 1 THEN p.recharge WHEN p.type = 0 THEN -p.recharge ELSE 0 END) AS net
           FROM payment.payment p
           WHERE p.paymentType = 2 AND p.status IN (1,2)
             AND p.createTime >= '2026-11-01 00:00:00' AND p.createTime <= '2026-12-31 18:00:00'
           GROUP BY p.orderId) t ON t.orderId = d.orderId
JOIN information.activity a ON a.company = d.company AND a.name = '双人海外玩翻天' AND a.type = 20
WHERE d.precontractTime >= '2026-11-01 00:00:00' AND d.precontractTime <= '2026-12-31 18:00:00'
  AND d.contractTime IS NULL
  AND d.status NOT IN (4, 6)
  AND NOT EXISTS (
    SELECT 1 FROM decoration.decorationactivityitem dai
    WHERE dai.orderId = d.orderId AND dai.type = 20 AND dai.content LIKE '%签约赠%'
  );

-- ============ 段2、no回填(LT+daiId, 引擎同款; 只回填本次补发行) ============

UPDATE decoration.decorationactivityitem
SET no = CONCAT('LT', LPAD(daiId, 8, '0'))
WHERE no IS NULL AND type = 20
  AND content LIKE '%(补发: 预签未签约, 2026-12-01)%';

-- ============ 验证段 ============

-- 1. 补发总量(期望=688)
SELECT COUNT(*) AS backfilled_expect688 FROM decoration.decorationactivityitem
WHERE content LIKE '%(补发: 预签未签约, 2026-12-01)%';

-- 2. 按公司分布(对照头部19家清单)
SELECT c.name, COUNT(*) AS cnt FROM decoration.decorationactivityitem dai
JOIN decoration.decoration d ON d.orderId = dai.orderId
LEFT JOIN communion.company c ON c.cid = d.company
WHERE dai.content LIKE '%(补发: 预签未签约, 2026-12-01)%'
GROUP BY c.name ORDER BY cnt DESC;

-- 3. no序列完整(期望0行)
SELECT COUNT(*) AS noNull_expect0 FROM decoration.decorationactivityitem
WHERE content LIKE '%(补发: 预签未签约, 2026-12-01)%' AND (no IS NULL OR no NOT LIKE 'LT%');

-- ============ 回滚 ============
-- DELETE FROM decoration.decorationactivityitem WHERE content LIKE '%(补发: 预签未签约, 2026-12-01)%';
