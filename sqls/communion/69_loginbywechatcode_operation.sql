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
--
-- 回滚方式:
--   DELETE FROM communion.operation WHERE operation = 'loginByWeChatCode';
--
-- 验证语句: 见文件尾
-- ============================================================

INSERT INTO communion.operation (moduleId, name, operation, system, status, through, type, write)
SELECT moduleId, 'loginByWeChatCode', 'loginByWeChatCode', system, status, through, type, 0
FROM communion.operation
WHERE operation = 'queryDDUserInfo'
  AND NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'loginByWeChatCode');

-- 若 queryDDUserInfo 未登记(走未登记放行口径), 则上一条 SELECT 空源不插; 此时显式按免登族口径补插:
-- moduleId 取 system 模块组中操作日志类任一行, through=1(PASS 免检), type=1
INSERT INTO communion.operation (moduleId, name, operation, system, status, through, type, write)
SELECT m.mid, 'loginByWeChatCode', 'loginByWeChatCode', 1, 0, 1, 1, 0
FROM communion.module m
WHERE m.name = 'system'
  AND NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'loginByWeChatCode')
  AND NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDDUserInfo');

-- 验证
SELECT oid, moduleId, name, operation, system, status, through, type, write
  FROM communion.operation
 WHERE operation = 'loginByWeChatCode';
