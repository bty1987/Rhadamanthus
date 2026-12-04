-- ============================================================
-- 69: loginByWeChatCode.do 接口登记(requestAuthCode 平替·微信小程序一步免登)
-- ============================================================
-- 用途:
--   WeChatAppAction.loginByWeChatCode(微信小程序一步免登, wx.login code → unionId → puser 绑定 → T1- 签发)
--   登记进 communion.operation 使其匿名可达(免登入口); write=0 只读
--   登记口径复制 queryDDUserInfo 行(同属免登族, moduleId/through/type 对齐), 仅替换 operation/name/write
--
-- 执行前置条件:
--   1. 无强前置, 但建议随 68 号 DDL + 认证 jar 同批
--   2. 幂等: NOT EXISTS 守卫, 重复执行跳过
--   3. 依赖 68 号 DDL 已加 `write` 列(write 为 MySQL 保留字, 本文件一律反引号)
--
-- 回滚方式:
--   DELETE FROM communion.operation WHERE operation = 'loginByWeChatCode';
--
-- 验证语句: 见文件尾
-- ============================================================

INSERT INTO communion.operation (moduleId, name, operation, system, status, through, type, `write`)
SELECT moduleId, 'loginByWeChatCode', 'loginByWeChatCode', system, status, through, type, 0
FROM communion.operation
WHERE operation = 'queryDDUserInfo'
  AND NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'loginByWeChatCode')
LIMIT 1;

-- 若 queryDDUserInfo 未登记, 上一条空源不插; 此时按仓内惯用口径从 DUAL 补插(不依赖 moduleId):
-- through=1(PASS 免检, 免登入口无凭证), type=0, status=0(启用), system=1, `write`=0(登录族, 守卫开启后不可要求凭证)
INSERT INTO communion.operation (operation, name, through, type, status, system, `write`)
SELECT 'loginByWeChatCode', 'loginByWeChatCode', 1, 0, 0, 1, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'loginByWeChatCode');

-- 验证: 期望 1 行, through=1, write=0
SELECT oid, moduleId, name, operation, system, status, through, type, `write`
  FROM communion.operation
 WHERE operation = 'loginByWeChatCode';
