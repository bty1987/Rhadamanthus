-- ============================================================================
-- 115_salary_mq_indexes.sql
-- ============================================================================
-- 用途: 12-09 慢日志全量盘点(生产主库 rm-2zex3w4837e422i8x, DescribeSlowLogs/Records)
--       后续两大惯犯的索引修复(第一大惯犯 deliveryitem 已在 114 号+dfc0855a2 根治)。
--
-- 慢日志实锤数据(2026-12-02~09):
--   【A】salary.workersalary 节点工费分页(queryWorkerSalary(userId,csid), 工人查节点工费,
--       高频调用): 每天最高 11,608 次, 1.2~1.4秒/次, 每次全表扫 workersalary≈184万行,
--       峰值单日烧 MySQL≈4.5小时。WHERE user.userId=? AND this_.csid=?——workersalary.csid
--       无索引致全扫。
--   【B】information.messagequeuing MQ 消费轮询(scripts/crond/crond_message_queue_processor.py,
--       每分钟 1 次): 1440 次/天, 1.2秒/次, 每次扫 messagequeuing≈104万行, 日烧≈0.5小时。
--       WHERE status=0 AND finishtime IS NULL ORDER BY createtime DESC LIMIT 100——无索引。
--
-- 列名依据: WorkerSalaryPO @Column(name="csid")(:347); messagequeuing 列名取自慢日志
-- 原生 SQL 全小写形态(mqid/status/finishtime/createtime)。
--
-- ⚠️ 执行注意:
--   ① MySQL 5.6 无 ADD INDEX IF NOT EXISTS——报 1061 Duplicate key name = 已存在, 跳过继续;
--   ② workersalary≈184万行/messagequeuing≈百万行, 在线 DDL 不锁写, 建议低峰逐条执行;
--   ③ 本文件可独立于 114 号执行, 无先后依赖。
--
-- 回滚方式: 段3 DROP INDEX
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段0: 现状预检(可选) ----------
-- SHOW INDEX FROM salary.workersalary;
-- SHOW INDEX FROM information.messagequeuing;

-- ---------- 段2: 加索引(逐条执行, 1061=已存在跳过) ----------
-- A: 节点工费分页(csid 等值, 高频 1.2s→毫秒)
ALTER TABLE salary.workersalary ADD INDEX idx_ws_csid (csid);
-- B: MQ 消费轮询(组合索引覆盖 WHERE status+finishtime IS NULL + ORDER BY createtime, 1.2s→毫秒)
ALTER TABLE information.messagequeuing ADD INDEX idx_mq_status_ftime_ctime (status, finishtime, createtime);

-- ---------- 段3: 回滚(仅需要时) ----------
-- ALTER TABLE salary.workersalary DROP INDEX idx_ws_csid;
-- ALTER TABLE information.messagequeuing DROP INDEX idx_mq_status_ftime_ctime;

-- ---------- 段4: 验证 ----------
-- SHOW INDEX FROM salary.workersalary;             -- 应见 idx_ws_csid
-- SHOW INDEX FROM information.messagequeuing;      -- 应见 idx_mq_status_ftime_ctime
-- ============================================================================
-- 【C】第三惯犯待拍板(本文件不处理): 工费导出类任务每分钟全表轮询
--   (7 表逗号 JOIN, ws.isappr=1 ... ORDER BY ws.wuid LIMIT 50, 1440次/天,
--    5.3秒/次扫≈324万行, 日烧≈2.1小时)——宿主在生产服务器 cronbin(py1/py3),
--    对应 task 表定时任务(与 112 号清单"导出工人工费(审核时间)"同族)。
--   处置选项: ①task 表降频(每分钟→每天, 需业务确认导出时效要求)
--            ②服务器侧脚本 SQL 优化(结构性, 工程大)
--   定位方法: 执行 112 号段0 预检时顺带查 task 表 name/filepath,
--            或 DNS 恢复后实勘。拍板后再动。
-- ============================================================================
