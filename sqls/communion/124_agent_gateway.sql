-- ============================================================================
-- 124_agent_gateway.sql
-- ============================================================================
-- 用途: AI 工具(CLI/agent)网关第一批 —— agentlogin(登录申请) + agentscope(公司级数据授权) + 接口登记 + 总开关(默认关闭)
--       方案见 docs/01-方案设计/Agent网关与CLI接入方案.md
--
-- 执行前置条件:
--   1. 执行库 = communion schema; 先执行本文件再发布 jar(core / factory / log / agent 同批, agent 为新增模块)
--   2. 本文件不授予任何人权限, 也不打开总开关; 执行后对现有功能无影响
--
-- 权限口径(人-角-权-司): 业务命令登记为 through=0, 在"角色管理-操作权限"的"未分类"组内按角色、按公司勾选;
--   网关只认 roleoperation 授权行, 未授权/未登记一律拒绝, 点名账号与超级角色也不放行。
--
-- 幂等性: CREATE IF NOT EXISTS / NOT EXISTS 守卫, 可重复执行
-- 回滚方式: 见第 5 段
-- ============================================================================

-- ---------- 1. 登录申请(只存 deviceSecret 的 SHA-256, 不存令牌; 过期行由新申请顺带清理) ----------
CREATE TABLE IF NOT EXISTS communion.agentlogin (
  alid BIGINT NOT NULL AUTO_INCREMENT,
  userCode VARCHAR(16) NOT NULL COMMENT '授权码, 员工在 ERP 授权页输入',
  secretHash CHAR(64) NOT NULL COMMENT 'SHA-256(deviceSecret), CLI 凭 deviceSecret 领取令牌',
  deviceName VARCHAR(50) NOT NULL DEFAULT '' COMMENT '设备名, 供授权页展示',
  ip VARCHAR(45) NOT NULL DEFAULT '' COMMENT '申请来源IP, 供授权页展示',
  userId VARCHAR(20) NULL DEFAULT NULL COMMENT '确认/拒绝人 user.userId',
  company INT NOT NULL DEFAULT 0 COMMENT '确认时所在公司, 令牌沿用',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0=待确认 1=已确认 2=已领取 3=已拒绝',
  createTime BIGINT NOT NULL COMMENT '创建时间(毫秒)',
  expireTime BIGINT NOT NULL COMMENT '过期时间(毫秒)',
  PRIMARY KEY (alid),
  UNIQUE KEY uk_agentlogin_userCode (userCode),
  UNIQUE KEY uk_agentlogin_secretHash (secretHash),
  KEY idx_agentlogin_expireTime (expireTime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='AI工具登录申请';

-- ---------- 2. 公司级数据授权(默认空表 = 只能看本人参与/部门授权的单) ----------
CREATE TABLE IF NOT EXISTS communion.agentscope (
  asid BIGINT NOT NULL AUTO_INCREMENT,
  targetType TINYINT NOT NULL COMMENT '0=角色 1=人员',
  targetId INT NOT NULL COMMENT '角色 rid 或人员 uid',
  oid INT NOT NULL DEFAULT 0 COMMENT '命令 operation.oid, 0=全部命令',
  company INT NOT NULL COMMENT '可查看的公司, 按角色授权仅对当前登录公司生效, 跨公司只能按人员授权',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0=启用 1=停用',
  cuid INT NULL DEFAULT NULL COMMENT '授权人 user.uid',
  createTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (asid),
  UNIQUE KEY uk_agentscope (targetType, targetId, oid, company)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='AI工具公司级数据授权(人/角×权×司)';

-- ---------- 3. 接口登记 ----------
-- 3.1 登录申请/领取: 登录前调用, through=1; 自带限速、一次性领取与 5 分钟有效期(write=0 与 issueServiceToken 同口径)
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addAgentLogin', 'AI工具-申请登录', 1, 0, 1, 1, 0, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addAgentLogin');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryAgentLogin', 'AI工具-领取令牌', 1, 0, 1, 1, 0, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryAgentLogin');

-- 3.2 员工授权: 需已登录, through=2; 确认/拒绝始终记操作日志
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryAgentLoginForConfirm', 'AI工具-查看授权申请', 1, 0, 2, 1, 0, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryAgentLoginForConfirm');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'confirmAgentLogin', 'AI工具-确认授权', 1, 0, 2, 1, 1, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'confirmAgentLogin');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'rejectAgentLogin', 'AI工具-拒绝授权', 1, 0, 2, 1, 1, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'rejectAgentLogin');

-- 3.3 会话接口: 有 AI 工具令牌即可用, 不需要角色授权
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryAgentSession', 'AI工具-当前会话', 1, 0, 0, 1, 0, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryAgentSession');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'deleteAgentSession', 'AI工具-退出', 1, 0, 0, 1, 0, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'deleteAgentSession');

-- 3.4 业务命令: through=0 + type=0(角色管理页可见可勾选), 始终记操作日志
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryDecorationForAgent', 'AI工具-查询装修单', 1, 0, 0, 0, 0, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryDecorationForAgent');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryConstructionScheduleForAgent', 'AI工具-查询施工进度', 1, 0, 0, 0, 0, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryConstructionScheduleForAgent');

-- ---------- 4. 上线操作模板(按需手工执行, 不随本文件执行) ----------
-- 打开/关闭总开关(改库即生效; 列名以线上 systemconfig 实际结构为准, 也可在系统配置页新增 agentGatewayEnabled=true, 公司=0):
-- UPDATE communion.systemconfig SET value = 'true'  WHERE `key` = 'agentGatewayEnabled' AND company = 0;
-- UPDATE communion.systemconfig SET value = 'false' WHERE `key` = 'agentGatewayEnabled' AND company = 0;
--
-- 公司级授权示例(某角色在某公司查看本公司的单, 全部命令):
-- INSERT INTO communion.agentscope (targetType, targetId, oid, company, cuid) VALUES (0, <rid>, 0, <company>, <授权人uid>);
--
-- 急停某人的 AI 工具令牌(即时生效):
-- UPDATE communion.authtoken SET revokeFlag = 1, revokeReason = 'agent_stop' WHERE uid = '<userId>' AND clientType = 6 AND revokeFlag = 0;

-- ---------- 5. 回滚(仅需要时执行) ----------
-- UPDATE communion.authtoken SET revokeFlag = 1, revokeReason = 'agent_rollback' WHERE clientType = 6 AND revokeFlag = 0;
-- DELETE ro FROM communion.roleoperation ro JOIN communion.operation o ON o.oid = ro.oid WHERE o.operation IN ('queryDecorationForAgent', 'queryConstructionScheduleForAgent');
-- DELETE FROM communion.operation WHERE operation IN ('addAgentLogin','queryAgentLogin','queryAgentLoginForConfirm','confirmAgentLogin','rejectAgentLogin','queryAgentSession','deleteAgentSession','queryDecorationForAgent','queryConstructionScheduleForAgent');
-- DROP TABLE IF EXISTS communion.agentlogin;   (回退 jar 后)
-- DROP TABLE IF EXISTS communion.agentscope;   (回退 jar 后)

-- ---------- 6. 验证 ----------
SHOW COLUMNS FROM communion.agentlogin;
SHOW COLUMNS FROM communion.agentscope;
SELECT oid, operation, name, through, type, `write`, logFlag, status FROM communion.operation WHERE operation LIKE '%Agent%' ORDER BY oid;
