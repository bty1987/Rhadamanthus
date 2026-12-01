-- ============================================================================
-- 文件: 53_lottery_beijing_rejoin_backfill.sql (v2 极简版 2026-12-01)
-- 库表: information.activity
-- 用途: 双人海外玩翻天——北京三公司重新参与: 仅启用活动(仅此一条 UPDATE, 补券走引擎零SQL)
--       44号(2026-11-04)曾将北京三活动停用(41号按名称LIKE误带入), 现按新拍板重新参与:
--       aid 3613(91 北京方林装饰)/3614(92 北京方林整装)/3615(93 北京方林大宅)
--       status 1→0(窗 2026-11-01~12-31 18:00 仍在窗), 即回滚 44号段2.1; 规则行 6 条健在未动
--       (ruleType=1 签约赠1张/单 + ruleType=2 主材预存每满30000元赠1张, asid=12672 全局奖品)
-- 🔴 v1(2026-12-01 首版)的 SQL 补发段(签约赠72张+每满89张, 共161张)整段作废:
--    预签适配 jar(decoration-8.3.031 = 338862B, baa207792)部署后, 补发统一走引擎批量接口
--    issueDecorationActivityItem.do(传 activity.aid, 逐在窗活动调用), 引擎按差额机制
--    (应得−已发)自动精确补发: 签约赠/预签适配/每满差额/全国窗内预签未发单一次对齐,
--    手写 SQL 补发不再需要(29号范式已被引擎差额+遍历源预签分支取代)
-- 执行前置条件: 三活动 status=1 且窗内(干跑 2026-12-01: 3行 status=1)
-- 回滚方式: UPDATE information.activity SET status=1 WHERE aid IN (3613,3614,3615) AND status=0;
-- 幂等性: 状态守卫, 重复执行影响0行
-- ============================================================================

UPDATE information.activity SET status = 0
WHERE aid IN (3613,3614,3615) AND name='双人海外玩翻天' AND status=1;

-- ============ 验证 ============

-- 期望3行 status=0
SELECT aid, company, status FROM information.activity
WHERE aid IN (3613,3614,3615) AND name='双人海外玩翻天';

-- ============ 补券操作(零SQL, 部署 jar 后逐在窗活动调批量接口) ============
-- POST issueDecorationActivityItem.do  参数: activity.aid = <在窗活动aid>
-- 在窗活动清单(期望69行=66家+北京3家):
--   SELECT aid, company FROM information.activity WHERE type = 20 AND status = 0;
-- 引擎按差额自动补: 北京签约赠72张/预签单27张(92整装26零券+1每满差签约赠)/每满差额;
-- 全国窗内预签未发单688张(19家, 西安爱林148/长春爱林79/大连方林68...)同批对齐;
-- 接口幂等, 重复调用 diff=0 零副作用
