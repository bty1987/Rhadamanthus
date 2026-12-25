-- 用途: 游客角色(rid=82)roleoperation清理——保留%预算%相关operation, 其余删除
-- 背景: fillOperation影子补授已停(system jar 132,255B/f8954b420后续066a57e87, 必须先于本SQL部署, 未部署则清理后被逐步还原)
--       游客现状: 34,108条×100公司(写删类13,605), 持有用户43,648; 此前人工清理保留%预算%口径, 本次对齐
-- 回滚: 无(配置数据, 需要时由角色权限管理页重新勾选)
-- 验证: SELECT COUNT(*) FROM communion.roleoperation ro JOIN communion.operation o ON o.oid=ro.oid
--       WHERE ro.rid=82 AND o.name NOT LIKE '%预算%';  -- 预期 0
DELETE ro
FROM communion.roleoperation ro JOIN communion.operation o ON o.oid = ro.oid
WHERE ro.rid = 82 AND o.name NOT LIKE '%预算%';
