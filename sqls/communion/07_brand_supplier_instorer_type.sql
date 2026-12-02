-- =====================================================================
-- 07号: 厂商关联人员(brandSupplier绑定)且职位=驻店导购 用户 type 更新为 4(驻店员)
-- =====================================================================
-- 用途:
--   厂商绑定人员(brandSupplier.uid)与用户(user.type=4 驻店员 TYPE_INSTORER_INT)
--   语义对齐: 通过职位(communion.duty.name='驻店导购', did=92)筛选出的
--   厂商已绑定在职用户, type 统一更新为 4。
--
-- 口径(干跑实测 2026-12-02):
--   - 筛选链: user.did=92(驻店导购, departmentType=6主材部) AND user.status=0(在职)
--             AND EXISTS brandSupplier.uid 绑定(厂商关联=供给侧存在依据)
--   - 命中: 在职驻店导购 3,358 人, 其中已绑厂商 663 人
--   - 这 663 人现 type 分布: 0(员工)=多数 / 1(供应商)=少数 / 2=3人
--   - 未绑定的 2,695 名驻店导购不属于"厂商关联人员", 不动
--   - 663 人中已为 type=4 的行 UPDATE 自动跳过(WHERE type<>4), 幂等
--
-- ⚠️type 影响面(执行前知悉): user.type 是登录/鉴权/人员筛选的全局语义位
--   (0员工/1供应商/2商户/3绿通/4驻店员/5工人), 改 0/1/2→4 会改变这些用户在
--   全系统的人员类型口径(如按 type=1 供应商统计的报表将不再计入)。
--   如需回滚按备份表恢复。
--
-- 前置条件:
--   - 663 人明细已由业务确认(可先跑段1核对清单);
--   - 备份表先建(段0), 回滚有据。
--
-- 幂等性: WHERE type <> 4 守卫, 可重跑(重复执行影响行数=0)。
--
-- 回滚方式:
--   UPDATE communion.user u JOIN communion.user_bak_07_20261202 b ON u.uid = b.uid
--   SET u.type = b.type WHERE u.type = 4 AND b.type <> 4;
--   (DROP TABLE communion.user_bak_07_20261202;)
--
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user u
--   WHERE u.did = 92 AND u.status = 0
--     AND EXISTS (SELECT 1 FROM communion.brandSupplier bs WHERE bs.uid = u.uid)
--     AND u.type <> 4;  -- 期望 0
--   SELECT u.type, COUNT(*) FROM communion.user u
--   WHERE u.did = 92 AND u.status = 0
--     AND EXISTS (SELECT 1 FROM communion.brandSupplier bs WHERE bs.uid = u.uid)
--   GROUP BY u.type;  -- 期望仅 4
-- =====================================================================

-- ---------- 段0: 备份 ----------
CREATE TABLE IF NOT EXISTS communion.user_bak_07_20261202 AS
SELECT u.uid, u.userId, u.userName, u.type, u.did, u.status
FROM communion.user u
WHERE u.did = 92 AND u.status = 0
  AND EXISTS (SELECT 1 FROM communion.brandSupplier bs WHERE bs.uid = u.uid);

-- ---------- 段1: 核对清单(只读, 执行段2前业务过目) ----------
SELECT u.uid, u.userId, u.userName, u.type AS old_type, u.company,
       (SELECT COUNT(DISTINCT bs.bid) FROM communion.brandSupplier bs WHERE bs.uid = u.uid) AS bound_brand_count
FROM communion.user u
WHERE u.did = 92 AND u.status = 0
  AND EXISTS (SELECT 1 FROM communion.brandSupplier bs WHERE bs.uid = u.uid)
ORDER BY u.company, u.uid;

-- ---------- 段2: 更新 type=4 ----------
UPDATE communion.user u
SET u.type = 4
WHERE u.did = 92 AND u.status = 0
  AND EXISTS (SELECT 1 FROM communion.brandSupplier bs WHERE bs.uid = u.uid)
  AND u.type <> 4;

-- ---------- 验证 ----------
SELECT COUNT(*) AS not_yet_4 FROM communion.user u
WHERE u.did = 92 AND u.status = 0
  AND EXISTS (SELECT 1 FROM communion.brandSupplier bs WHERE bs.uid = u.uid)
  AND u.type <> 4;  -- 期望 0
SELECT u.type, COUNT(*) AS cnt FROM communion.user u
WHERE u.did = 92 AND u.status = 0
  AND EXISTS (SELECT 1 FROM communion.brandSupplier bs WHERE bs.uid = u.uid)
GROUP BY u.type;  -- 期望仅一行 type=4 计 663
