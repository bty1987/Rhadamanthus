-- =====================================================================
-- 55: 集团-舒达床垫 批量配置到各公司活动 item (type=31 限量物品, 统一 asid)
-- =====================================================================
-- 库: information(information.activityitem)
-- 用途:
--   Part A: 49 个活动 activityitem 挂接 type=31 限量物品, 全部统一指向集团级奖品库存
--           asid=13066(information.awardstock, name=集团-舒达床垫, company=0, 2026-12-03 建),
--           物品窗 2026-12-05 00:00:00 ~ 2027-01-31 23:59:59, level=0 申领可见,
--           money=7999000毫(=7999元面值, 与既有挂接口径一致), integral=0
--           (不按公司补库存行, 全集团单一库存池)
--   Part B: 西安方林50/西安爱林52 12-03 旧挂接(aiid 45130/45132, type=1 挂各自公司库存行,
--           无窗不限量)level 0→1 管理专用, 消除申领页同名双入口(type=1 可直接添加、
--           不扣库存、绕过量机制)
-- 执行前置条件:
--   ① 生产主库执行(MySQL 5.6), 无 DDL, 幂等可重跑(NOT EXISTS / 等值 UPDATE 守卫)
--   ② 执行前跑文件尾"前置检查①": asid=13066 必须存在且 status=0(应 1 行)
--   ③ aid 已按活动名核对, 与需求原表差异 3 处(原表 aid 陈旧, 已按活动名纠错):
--       长春爱林21: 3695(2026年终大收官11.1-11.30, 已过期) → 3735(2026集团年终大收官12.1-12.31)
--       天津方林66: 2692(无活动占位)+3359(7月收官季已过期) → 3686(2026.11.1-12.31 大大方方收官季)
--       天津爱林67: 2693(无活动占位) → 3685(2026.11.1-12.31 大大方方收官季)
--       鞍山爱林46: 2863(无活动占位) 为需求方有意指定, 保留
--   ④ 预期影响行数: Part A=49 行, Part B=2 行
-- 🔴 风险与口径说明(执行前必读):
--   a) 全集团单一库存池: 49 个活动共用 asid=13066, 审批通过原子扣减(每份1000毫);
--      当前 13066.num=0 → 实发前须给 13066 一行补 num(deductAwardStockNum 要求 num>=1000),
--      否则所有公司申领审批通过时均报 140123 奖品数量不足
--   b) type=31 引擎硬窗口=活动窗(activity.startTime/endTime), 物品窗仅记录: 名单内活动多止于
--      2026-12-31 / 2027-01-01 23:59:59(仅沈北爱林57 至 2027-01-31、本溪方林35/盘锦方林36 至
--      2027-08-01 覆盖物品窗全期), 窗口到点申领报 140116; 若要求可申领至 2027-01-31,
--      需另行同步延长各活动 endTime
--   c) 公司 50/52/69 名下旧库存行(13059/13061/13063)本次不动, 仅被 Part B 转管理专用后的
--      旧挂接引用; 集团补库存只补 13066, 勿补错行; 13066.unitPrice=0 不影响发放链
--      (type=31 发放落 decorationactivityitem.money=0, 面值展示走 activityitem.money)
-- 回滚方式:
--   DELETE FROM information.activityitem
--    WHERE name='集团-舒达床垫' AND type=31 AND startTime='2026-12-05 00:00:00' AND endTime='2027-01-31 23:59:59';
--   UPDATE information.activityitem SET level=0 WHERE aiid IN (45130,45132);
-- =====================================================================

-- ---------- 前置检查①: 库存锚点行必须存在且有效(应 1 行) ----------
-- SELECT asId, company, name, num, status, unitPrice FROM information.awardstock
--  WHERE asId = 13066 AND name = '集团-舒达床垫' AND status = 0;

-- ---------- Part A: 49 个活动挂接 type=31 限量物品(统一 asid=13066, 幂等) ----------
INSERT INTO information.activityitem
  (aid, asid, activity, name, type, money, integral, level, startTime, endTime)
SELECT
  a.aid, 13066, a.name, '集团-舒达床垫', 31, 7999000, 0, 0,
  '2026-12-05 00:00:00', '2027-01-31 23:59:59'
FROM information.activity a
WHERE a.aid IN (
    3684,3690,3703,3723,3542,3536,3708,3732,3696,3735,3548,3691,
    3530,3532,3456,3417,3415,3418,3457,3687,3688,3540,2863,3550,
    3697,3537,3706,3730,3705,3539,3715,3712,3686,3685,3544,3698,
    3731,3689,3538,3682,3683,3718,3719,3420,3419,3459,3729,3728,3725
  )
  AND NOT EXISTS (
    SELECT 1 FROM information.activityitem ai
    WHERE ai.aid = a.aid AND ai.name = '集团-舒达床垫' AND ai.type = 31
  );

-- ---------- Part B: 旧 type=1 挂接转管理专用(西安方林50/西安爱林52) ----------
UPDATE information.activityitem
SET level = 1
WHERE aiid IN (45130, 45132) AND type = 1 AND name = '集团-舒达床垫';

-- =====================================================================
-- 验证语句
-- =====================================================================
-- 验证1: 挂接活动数(应为 49)且库存指针唯一( Distinct asid 应为 1 )
-- SELECT COUNT(DISTINCT aid) AS hooked_aids, COUNT(DISTINCT asid) AS stock_cnt
-- FROM information.activityitem WHERE name='集团-舒达床垫' AND type=31;

-- 验证2: 逐活动明细(应 49 行, asid 全=13066)
-- SELECT ai.aiid, ai.aid, a.company, c.name AS company_name, ai.asid, ai.type,
--        ai.money, ai.level, ai.startTime, ai.endTime
-- FROM information.activityitem ai
-- JOIN information.activity a ON a.aid = ai.aid
-- LEFT JOIN communion.company c ON c.cid = a.company
-- WHERE ai.name='集团-舒达床垫' AND ai.type=31
-- ORDER BY a.company, ai.aid;

-- 验证3: 旧挂接已转管理专用(两行 level 应为 1)
-- SELECT aiid, aid, type, level FROM information.activityitem WHERE aiid IN (45130,45132);
