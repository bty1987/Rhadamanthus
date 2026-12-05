-- ============================================================
-- 75: factory 危险接口收口(2026-12-05 排查)
-- ============================================================
-- 用途:
--   ① 删除后门接口登记: QWQMVERQMVTYU(免检任意解密敏感数据) 及同类 CVLIBHQMVWFSPQWU / KGZPHFBAOKWVMWGW
--      (代码已删; 本段使已部署的旧 jar 即便仍在也落到默认强权限档, 立即止血)
--   ② queryServer / checkMacontrol 改 through=2(只验登录): 调用方均为登录后的首页/桌面客户端, 代码已改为取当前登录用户
--
-- 🔴 执行前置条件 / 配套:
--   1. 本 SQL 可先于 jar 执行(①为止血; ②旧 jar 下调用方本就携带 authentication, 不受影响)
--   2. 各节点 WEB-INF/lib 下若存在 fanglin-secret-*.jar 必须删除并重启(源码删除不会移除已部署的 jar)
--   3. 监控脚本来源 IP 盘点后在 sysconfig 配置 monitorAllowIps(逗号分隔), 未配置前仅记观察日志
--
-- 回滚方式:
--   UPDATE communion.operation SET through = 1 WHERE operation IN ('queryServer', 'checkMacontrol');
--   (① 不回滚)
--
-- 幂等性: 可重放
-- ============================================================

-- ---------- 0. 执行前核查 ----------
SELECT oid, operation, through, status FROM communion.operation
WHERE operation IN ('QWQMVERQMVTYU', 'CVLIBHQMVWFSPQWU', 'KGZPHFBAOKWVMWGW', 'queryServer', 'checkMacontrol');

-- ---------- 1. 删除后门接口登记(先删授权再删接口) ----------
DELETE ro FROM communion.roleoperation ro
JOIN communion.operation o ON o.oid = ro.oid
WHERE o.operation IN ('QWQMVERQMVTYU', 'CVLIBHQMVWFSPQWU', 'KGZPHFBAOKWVMWGW');

DELETE FROM communion.operation WHERE operation IN ('QWQMVERQMVTYU', 'CVLIBHQMVWFSPQWU', 'KGZPHFBAOKWVMWGW');

-- ---------- 2. 登录后接口改只验登录 ----------
UPDATE communion.operation SET through = 2 WHERE operation IN ('queryServer', 'checkMacontrol') AND through = 1;

-- ---------- 验证 ----------
SELECT oid, operation, through, status FROM communion.operation
WHERE operation IN ('QWQMVERQMVTYU', 'CVLIBHQMVWFSPQWU', 'KGZPHFBAOKWVMWGW', 'queryServer', 'checkMacontrol');
-- 期望: 仅剩 queryServer / checkMacontrol 两行, through = 2
