-- ============================================================================
-- 120_serviceapp_appservice.sql
-- ============================================================================
-- 用途: 登记集成方服务令牌 appId=appservice——appId+appSecret 调 issueServiceToken.do
--       换短时 T1- 令牌(默认 2h)作固定 auth 方式(76 号机制)。
--
-- 密钥说明: appSecret 明文不在本文件(勿入库勿进git), 已交付桌面
--           "appservice服务令牌20261211.txt"; 本文件仅含 SHA-256 哈希。
--           轮换 secret = UPDATE 本行 secretHash = SHA2('<新secret>', 256)(无需重启, ≤60s 生效)。
--
-- 绑定账号: FL-00479(照 crm/supplier 惯例, 个人身份; 如需专用服务账号后续变更 uid)。
-- operations: 初始同 platform 行窄名单(current/queryDecorationByOrderId/queryDecorationSchedule),
--             按需 UPDATE 追加接口名(逗号分隔); 未登记接口报 110043。
-- 急停: UPDATE communion.serviceapp SET status=1 WHERE appId='appservice' → 已出票 ≤60s 全失效。
-- 幂等: NOT EXISTS 守卫, 重跑跳过; 回滚: DELETE WHERE appId='appservice'。
-- 前置: 76 号已执行(serviceapp 表+issueServiceToken 登记, 生产/T 均在位)。
-- ============================================================================

INSERT INTO communion.serviceapp (appId, name, secretHash, uid, operations, ipWhitelist, tokenTtl, status)
SELECT 'appservice', '应用服务(appservice)', '3e635365e91cc8db1da6111433cbb926df08c9b66968c539a4681e825488b79d',
       'FL-00479', 'current,queryDecorationByOrderId,queryDecorationSchedule', '', 7200, 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.serviceapp WHERE appId = 'appservice');

-- 验证
SELECT appId, name, uid, tokenTtl, status, ipWhitelist, LEFT(operations,60) AS ops_head
FROM communion.serviceapp WHERE appId = 'appservice';
