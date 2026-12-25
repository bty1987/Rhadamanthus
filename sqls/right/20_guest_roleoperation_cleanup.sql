-- 用途: 游客角色(rid=82)对"装修资源删除"操作(oid=29, write=1删除类)的授权删除——先修该删除类操作
-- 背景: fillOperation影子补授已停(system jar 132,255B, f8954b420后续066a57e87, 必须先于本SQL部署, 未部署则删除后被逐步还原);
--       oid=29现有6行配置(公司1/16/29/31/50/0, 各公司管理员经角色权限页勾选, 10-14~12-04)
-- 回滚: 无(配置数据, 需要时由角色权限管理页重新勾选)
-- 验证: SELECT COUNT(*) FROM communion.roleoperation WHERE rid = 82 AND oid = 29;  -- 预期 0
DELETE FROM communion.roleoperation WHERE rid = 82 AND oid = 29;
