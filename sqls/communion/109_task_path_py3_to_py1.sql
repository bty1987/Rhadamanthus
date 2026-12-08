-- ============================================================================
-- 109_task_path_py3_to_py1.sql
-- ============================================================================
-- 用途: communion.task 表 path 字段中的 py3 路径全部调整为 py1(2026-12-08 用户点名)。
--
-- ⚠️ 执行前核对(DNS 断未实勘, 三铁律①):
--   SHOW COLUMNS FROM communion.task LIKE 'path';   -- 确认列存在且为字符类型
--   若列名不同(如 path/script_path), 以实际为准替换本文件中的 path。
--
-- 替换口径: REPLACE 全量替换 path 内所有 'py3' 子串 → 'py1'
--   (cronbin 路径形态: /home/fanglin/cronbin/py3/xxx.py → /home/fanglin/cronbin/py1/xxx.py);
--   误伤面评估: 仅当路径含 'py3' 作为其他单词子串(如 apy3/py3x)才会误替, task 表为定时任务
--   路径清单, 该形态概率极低; 如有顾虑可先跑段0 预检查看全部命中行再执行段2。
--
-- 前置条件: task 表存在 path 字段; 幂等性: REPLACE 后 LIKE '%py3%' 不再命中, 可重跑
-- 回滚方式: 段3(按 bak 逐 uid/主键恢复 path 原值)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段0: 预检(强烈建议先跑, 人工过目全部命中行) ----------
-- SELECT * FROM communion.task WHERE path LIKE '%py3%';

-- ---------- 段1: 原值备份(三铁律②, 全列快照) ----------
CREATE TABLE IF NOT EXISTS communion.bak_task_path_20261208_109 AS
SELECT *
FROM communion.task
WHERE path LIKE '%py3%';

-- ---------- 段2: py3 → py1(值守卫) ----------
UPDATE communion.task
SET path = REPLACE(path, 'py3', 'py1')
WHERE path LIKE '%py3%';

-- ---------- 段3: 回滚(仅需要时执行; 按 bak 恢复 path 原值) ----------
-- UPDATE communion.task t, communion.bak_task_path_20261208_109 b
-- SET t.path = b.path
-- WHERE t.uid = b.uid;   -- ⚠️ 若 task 表主键不叫 uid, 以段4 查到的实际主键列替换
-- (如无单列主键可改: UPDATE communion.task t JOIN bak b ON t.path = REPLACE(b.path,'py3','py1') SET t.path=b.path;)

-- ---------- 段4: 验证 ----------
-- SELECT COUNT(*) FROM communion.task WHERE path LIKE '%py3%';    -- 期望 0
-- SELECT COUNT(*) FROM communion.task WHERE path LIKE '%py1%';    -- 期望 = 段1 备份行数
-- SELECT * FROM communion.task WHERE path LIKE '%py1%';           -- 抽样过目
