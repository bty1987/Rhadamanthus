-- 用途: 双人海外玩翻天(type=20)失效券(state=1)清理——先备份券行与全部关联轨迹, 再按备份集精确删除
-- 范围: aId 3552~3620(本次活动), type=20, state=1; 实测3,612张(全部创建于2026-11-01后)
-- 影响: 开奖/引擎均不读state=1, 删除零功能影响; daiId自增不复用, LT号段无冲突
-- 回滚: 从两张备份表 INSERT SELECT 回原表即可
-- 🔴四条按顺序一次执行完(备份与删除之间勿停顿, 避免引擎新回收的券漏备份); 勿重复执行(备份表已存在会报错, 属保护)

-- 1. 备份券行
CREATE TABLE decoration.decorationactivityitem_bak_state1_20261230 AS
SELECT i.* FROM decoration.decorationactivityitem i
WHERE i.type = 20 AND i.state = 1 AND i.aId BETWEEN 3552 AND 3620;

-- 2. 备份这些券的全部轨迹(发放+回收)
CREATE TABLE decoration.decorationactivityrecord_bak_state1_20261230 AS
SELECT r.* FROM decoration.decorationactivityrecord r
WHERE r.daiid IN (SELECT daiId FROM decoration.decorationactivityitem_bak_state1_20261230);

-- 3. 删除对应轨迹
DELETE FROM decoration.decorationactivityrecord
WHERE daiid IN (SELECT daiId FROM decoration.decorationactivityitem_bak_state1_20261230);

-- 4. 删除券行(按备份集精确删除)
DELETE FROM decoration.decorationactivityitem
WHERE daiId IN (SELECT daiId FROM decoration.decorationactivityitem_bak_state1_20261230);

-- 5. 执行后验证(期望: 备份>0 / 残留0 / 开奖池不计state=1故不变)
-- SELECT COUNT(*) FROM decoration.decorationactivityitem_bak_state1_20261230;
-- SELECT COUNT(*) FROM decoration.decorationactivityrecord_bak_state1_20261230;
-- SELECT COUNT(*) FROM decoration.decorationactivityitem WHERE type=20 AND state=1 AND aId BETWEEN 3552 AND 3620;
-- SELECT COUNT(*) FROM decoration.decorationactivityitem WHERE type=20 AND state=0;
