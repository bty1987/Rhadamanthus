-- ============================================================================
-- 121_lottery_backfill_20261211.sql
-- ============================================================================
-- 用途: 抽奖券外销增量补数据(2026-12-11用户三点确认口径)——仅补"外销款增量导致应得变化"的单:
--       ①活动必须配置ruleType=4场外并入行(29/69活动在围) ②外销收款锚26-11-01后(窗口内) ③新口径应得(oales.total)>旧口径应得(实收referMoney)且>已发。
--       全量扫描 785,086 单(69活动)后, 47 单符合, 共补 89 张; 纯主材预存缺口单不在本批(与外销口径调整无关)。
--       规则口径=各公司现行 type=20 活动规则(签约赠/每满3万赠1/场外并入), 与引擎
--       issueDecorationActivityItemByOrderId 完全一致(幂等对齐)。
--
-- 券行复刻引擎字段: type=20/state=0/atttype=0/num=1/money=0/isPrefor=1/isStock=1/isPayment=1
--                   no=LT+daiId补齐/creater=cuid 34(白添宇)/content=活动名+规则段+净额读数+外销说明
--       外销说明: 与引擎尾部摘要同款 "(含外销款X元)", 并列出计入的外销单号, 形如
--                 "…；活动期内主材预存净额63588元(含外销款40000元：外销单2611210010)"
--                 X/单号 在段2插入时按引擎 amountOalesPaymentForLottery 同口径实时求得:
--                 sales.oales 归属本装修单, 且在活动窗口(information.activity.startTime~endTime)内有已付/已确认(1,2)收款记录
-- 轨迹: decorationactivityrecord 每券一行 comment='抽奖券自动发放'
-- 幂等: 映射表+守卫(当前有效券数<应得才插), 重跑只补缺口
-- 回滚: 段0b bak表(bak_dai_20261211_lottery) + 删除 daiId>@maxDai 的新增券行与轨迹
-- 执行前置: ①新口径 jar(payment+decoration 8.3.032)已部署 ②低峰执行
-- ============================================================================

-- ---------- 段0: 基线 ----------
SET @maxDai = (SELECT COALESCE(MAX(daiId),0) FROM decoration.decorationactivityitem);

-- ---------- 段0b: bak ----------
DROP TABLE IF EXISTS decoration.bak_dai_20261211_lottery;
CREATE TABLE decoration.bak_dai_20261211_lottery AS
SELECT dai.* FROM decoration.decorationactivityitem dai
WHERE dai.orderId IN ('2106300139','2108050044','2406190075','2408290077','2412070186','2503010198','2507260077','2509140260','2509290194','2510120255','2511040169','2511190047','2512100138','2512270127','2512280222','2602280325','2602250082','2603140254','2603170219','2604240207','2604290169','2605240264','2605240082','2605240233','2605140288','2607080208','2607110333','2607210274','2607220093','2608080089','2608020008','2608160365','2608300200','2610060049','2610100004','2610100239','2610160279','2610190090','2610280170','2610290249','2611070256','2611070058','2611070156','2611080615','2611120073','2611180109','2611290536') AND dai.asid = 12672;

-- ---------- 段1: 应得映射表 ----------
DROP TABLE IF EXISTS decoration.tmp_lottery_ent_20261211;
CREATE TABLE decoration.tmp_lottery_ent_20261211 (orderId VARCHAR(20), aid INT, ent INT, content TEXT);
INSERT INTO decoration.tmp_lottery_ent_20261211 (orderId, aid, ent, content) VALUES
('2106300139', 3553, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额64000元(含外销款50000元)'),
('2108050044', 3552, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额84977元(含外销款100000元)'),
('2406190075', 3553, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额50000元(含外销款50000元)'),
('2408290077', 3553, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额30000元(含外销款30000元)'),
('2412070186', 3553, 14, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额430000元(含外销款30000元)'),
('2503010198', 3583, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额58000元(含外销款58000元)'),
('2507260077', 3577, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额50000元(含外销款50000元)'),
('2509140260', 3552, 4, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额149538元(含外销款149538元)'),
('2509290194', 3576, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额50000元(含外销款50000元)'),
('2510120255', 3583, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额30000元(含外销款30000元)'),
('2511040169', 3577, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额56000元(含外销款56000元)'),
('2511190047', 3553, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额32182元(含外销款6000元)'),
('2512100138', 3576, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额53080元(含外销款53080元)'),
('2512270127', 3577, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额30000元(含外销款30000元)'),
('2512280222', 3579, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额76267元(含外销款76267元)'),
('2602280325', 3553, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额40000元(含外销款40000元)'),
('2602250082', 3578, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额30000元(含外销款30000元)'),
('2603140254', 3592, 6, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额150000元(含外销款150000元)'),
('2603170219', 3573, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额60000元(含外销款60000元)'),
('2604240207', 3579, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额67000元(含外销款67000元)'),
('2604290169', 3558, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额40280元(含外销款35000元)'),
('2605240264', 3553, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额70000元(含外销款70000元)'),
('2605240082', 3578, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额50000元(含外销款50000元)'),
('2605240233', 3579, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额56667元(含外销款56667元)'),
('2605140288', 3573, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额48000元(含外销款48000元)'),
('2607080208', 3553, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额40000元(含外销款40000元)'),
('2607110333', 3611, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额33600元(含外销款33600元)'),
('2607210274', 3576, 3, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额94500元(含外销款94500元)'),
('2607220093', 3578, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额83300元(含外销款83300元)'),
('2608080089', 3611, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额65000元(含外销款65000元)'),
('2608020008', 3576, 3, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额92307元(含外销款92307元)'),
('2608160365', 3553, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额41000元(含外销款41000元)'),
('2608300200', 3611, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额65000元(含外销款65000元)'),
('2610060049', 3578, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额71700元(含外销款71700元)'),
('2610100004', 3576, 2, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额38461元(含外销款38461元)'),
('2610100239', 3576, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额63588元(含外销款63588元)'),
('2610160279', 3610, 4, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额127700元(含外销款127700元)'),
('2610190090', 3578, 5, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额169000元(含外销款169000元)'),
('2610280170', 3616, 2, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额60000元(含外销款60000元)'),
('2610290249', 3553, 1, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额44698元(含外销款138393元)'),
('2611070256', 3578, 2, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额35953元(含外销款35953元)'),
('2611070058', 3578, 3, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额70154元(含外销款70154元)'),
('2611070156', 3578, 2, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额51450元(含外销款51450元)'),
('2611080615', 3577, 2, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额33800元(含外销款33800元)'),
('2611120073', 3578, 3, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额81700元(含外销款81700元)'),
('2611180109', 3577, 3, '双人海外玩翻天：预存主材款每满30000元赠1张；活动期内主材预存净额100000元(含外销款100000元)'),
('2611290536', 3578, 4, '双人海外玩翻天：签约赠1张;预存主材款每满30000元赠1张；活动期内主材预存净额99000元(含外销款99000元)');

-- ---------- 段1b: 外销说明预览(只读, 执行段2前核对; 跨库JOIN若报字符集/排序规则冲突会在此暴露, 不会写入) ----------
SELECT t.orderId, t.ent, SUM(o.total) DIV 1000 AS oalesYuan, GROUP_CONCAT(o.no ORDER BY o.oid SEPARATOR '/') AS oalesNos
FROM decoration.tmp_lottery_ent_20261211 t
JOIN information.activity a ON a.aid = t.aid
LEFT JOIN sales.oales o ON o.orderId = t.orderId
     AND EXISTS (SELECT 1 FROM payment.oalespayment op, payment.oalesreceipt r
                 WHERE op.oid = o.oid AND op.status IN (1, 2) AND op.orid = r.orid
                   AND r.collectTime >= a.startTime AND r.collectTime <= a.endTime)
GROUP BY t.orderId, t.ent
ORDER BY t.orderId;

-- ---------- 段2: 补发券行(守卫=有效券数<应得) ----------
INSERT INTO decoration.decorationactivityitem
  (aId, asid, orderId, activityName, activityItemName, type, state, atttype, num, money, expendPrice, discountPrice, isPrefor, isStock, isPayment, cuid, content, createTime)
SELECT e.aid, 12672, e.orderId, '双人海外玩翻天', '双人海外玩翻天抽奖券', 20, 0, 0, 1, 0, 0, 0, 1, 1, 1, 34,
       CONCAT(e.content, IFNULL(CONCAT('(含外销款', ox.oalesTotal DIV 1000, '元：外销单', ox.oalesNos, ')'), '')),
       NOW()
FROM decoration.tmp_lottery_ent_20261211 e
LEFT JOIN (
    -- 外销说明: 与引擎 amountOalesPaymentForLottery 同口径(窗口内已付/已确认收款判定参与, 计 oales.total 应收)
    SELECT t.orderId, t.aid, SUM(o.total) AS oalesTotal, GROUP_CONCAT(o.no ORDER BY o.oid SEPARATOR '/') AS oalesNos
    FROM decoration.tmp_lottery_ent_20261211 t
    JOIN information.activity a ON a.aid = t.aid
    JOIN sales.oales o ON o.orderId = t.orderId
    WHERE EXISTS (SELECT 1 FROM payment.oalespayment op, payment.oalesreceipt r
                  WHERE op.oid = o.oid AND op.status IN (1, 2) AND op.orid = r.orid
                    AND r.collectTime >= a.startTime AND r.collectTime <= a.endTime)
    GROUP BY t.orderId, t.aid
) ox ON ox.orderId = e.orderId AND ox.aid = e.aid
WHERE (SELECT COUNT(*) FROM decoration.decorationactivityitem dai
       WHERE dai.orderId = e.orderId AND dai.type = 20 AND dai.asid = 12672 AND dai.state NOT IN (1,3)) < e.ent;

-- ---------- 段3: no 补齐(LT+daiId) ----------
UPDATE decoration.decorationactivityitem
SET no = CONCAT('LT', LPAD(daiId, 8, '0'))
WHERE daiId > @maxDai AND (no IS NULL OR no = '');

-- ---------- 段4: 轨迹行 ----------
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, comment)
SELECT dai.aId, dai.daiId, 34, NOW(), 0, '抽奖券自动发放'
FROM decoration.decorationactivityitem dai
WHERE dai.daiId > @maxDai
  AND NOT EXISTS (SELECT 1 FROM decoration.decorationactivityrecord r WHERE r.daiid = dai.daiId AND r.comment = '抽奖券自动发放');

-- ---------- 段5: 清理映射表 ----------
DROP TABLE IF EXISTS decoration.tmp_lottery_ent_20261211;

-- ---------- 段6: 验证 ----------
SELECT COUNT(*) AS inserted_rows FROM decoration.decorationactivityitem WHERE daiId > @maxDai;
SELECT COUNT(DISTINCT orderId) AS touched_orders FROM decoration.decorationactivityitem WHERE daiId > @maxDai;
SELECT COUNT(*) AS record_rows FROM decoration.decorationactivityrecord WHERE daiid > @maxDai;
SELECT orderId, COUNT(*) AS cnt, GROUP_CONCAT(no ORDER BY daiId) AS nos FROM decoration.decorationactivityitem
WHERE daiId > @maxDai GROUP BY orderId ORDER BY cnt DESC LIMIT 10;
