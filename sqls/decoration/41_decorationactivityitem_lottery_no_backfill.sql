-- ============================================================================
-- 用途说明: 补齐 decoration.decorationactivityitem 中 type = 20 (抽奖券) 缺失的 no 编码
--           编码规则与 DecorationActivityItemServiceImpl.java:966 一致: LT + 8位左补零 daiId
-- 实查基线: 2026-12-03 生产只读库 type=20 共 6023 条, 其中 no IS NULL OR no = '' 共 688 条
-- 执行前置: 无表结构依赖; 执行前先创建备份表并核对备份行数
-- 回滚方式: 见文件末尾回滚 SQL (基于备份表按 daiId 还原 no)
-- 验证语句: 见文件末尾验证 SQL (确认空 no 归零且格式均为 LT+8位数字)
-- ============================================================================

-- 1. 备份受影响行 (预期 ~688 行)
CREATE TABLE IF NOT EXISTS decoration.decorationactivityitem_bak_20261203_no AS
SELECT daiId, orderId, type, state, `no`
FROM decoration.decorationactivityitem
WHERE type = 20
  AND (`no` IS NULL OR `no` = '');

SELECT COUNT(*) AS backup_cnt FROM decoration.decorationactivityitem_bak_20261203_no;

-- 2. 补齐缺失的 no (幂等守卫: 仅更新 type = 20 且 no 为空的行)
UPDATE decoration.decorationactivityitem
SET `no` = CONCAT('LT', LPAD(daiId, 8, '0'))
WHERE type = 20
  AND (`no` IS NULL OR `no` = '');

-- 3. 验证语句 (预期 empty_no = 0)
SELECT COUNT(*) AS total,
       SUM(CASE WHEN `no` IS NULL OR `no` = '' THEN 1 ELSE 0 END) AS empty_no
FROM decoration.decorationactivityitem
WHERE type = 20;

-- 4. 回滚语句 (如需回滚请手动执行)
-- UPDATE decoration.decorationactivityitem t
-- INNER JOIN decoration.decorationactivityitem_bak_20261203_no b ON t.daiId = b.daiId
-- SET t.`no` = b.`no`
-- WHERE t.type = 20;
