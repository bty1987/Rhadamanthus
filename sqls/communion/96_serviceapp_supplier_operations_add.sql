-- ============================================================================
-- 96_serviceapp_supplier_operations_add.sql
-- ============================================================================
-- 用途: supplier 应用 operations 白名单追加 queryConstructionNode(直通方案)——
--   调用方(供应商门户)现用 issueServiceToken 固定身份票调 queryConstructionNode.do,
--   白名单无此接口 → 110043; 本条追加后 ≤60s 生效(resolve 缓存 TTL), 无需重启、调用方零改动。
--
-- 🔴 直通模式的身份代价(拍板知悉): 固定身份票身份=serviceapp.uid(现=FL-00479, 94号),
--   所有门户用户以此身份操作, 审计/数据归属均记 FL-00479;
--   正式形态仍是调用方切 issueUserToken(appId+appSecret+userId, 各用户本人身份, 免白名单),
--   切换后本条白名单条目可保留(仅对固定票生效, 互不干扰)。
--
-- 后续预期: 门户页面对接深入大概率还要调其他施工族接口(ByCnid/PlanByOrderId 等),
--   每个都要再追加本样式 UPDATE; 若追加超过 3-5 个, 建议直接推调用方切 issueUserToken 终结此循环。
--
-- 前置条件: 89 号已执行(supplier 行存在); 幂等性: operations 值级守卫, 可重跑
-- 回滚方式: 段3(移除该接口)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 追加白名单 ----------
UPDATE communion.serviceapp
SET operations = 'current,queryStorehouseForSelf,queryConstructionNode', updateTime = NOW()
WHERE appId = 'supplier'
  AND operations = 'current,queryStorehouseForSelf';

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.serviceapp
-- SET operations = 'current,queryStorehouseForSelf', updateTime = NOW()
-- WHERE appId = 'supplier';

-- ---------- 段4: 验证 ----------
-- SELECT appId, operations, uid, userScope, status FROM communion.serviceapp WHERE appId = 'supplier';
-- 期望: operations 含 queryConstructionNode;
-- 冒烟: 用现有固定身份票重放 queryConstructionNode.do → 期望返回 constructionNodes 数据(≤60s 缓存后)
