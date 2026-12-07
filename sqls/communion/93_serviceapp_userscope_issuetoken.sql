-- ============================================================================
-- 93_serviceapp_userscope_issuetoken.sql
-- ============================================================================
-- 用途: 集成方代用户出票端点 issueUserToken 落地配套——
--   ① serviceapp 加出票范围列 userScope(缺省 COMPANY=仅绑定账号同公司; ALL=不限公司需显式配置)
--   ② operation 登记 issueUserToken(through=1 免检, 照 issueServiceToken 76号段3 同款)
--
-- 机制: POST /issueUserToken.do (appId+appSecret+userId) → 该 userId 本人身份的短时 T1- 令牌;
--   应用凭证管准入, userId 动态出票 = "人员特别多"场景的免登换票正解(替代逐人发码 requestAuthCode);
--   票走 authtoken 体系(appId 标记) → 可吊销/TTL 短时/每次出票结构化审计(catalina grep "service user token issued");
--   调用面仍受 serviceapp.operations 白名单 + ipWhitelist 双闸(checkServiceScope, 越界 110043/110042)。
--
-- 安全闸(代码侧, AuthTokenServiceImpl.issueUser):
--   - 出票范围: userScope 缺省 COMPANY(仅绑定账号同公司在职用户), ALL 需显式配置; 越范围 110049
--   - 特权恒拒: authcodeDenyUsers 名单 + root + 超级角色(不走 authcodeDenyPrivileged 开关, 恒生效) → 110008
--   - 目标用户须在职+有角色 → 110004; 凭证/IP/限速与 issueServiceToken 同口径
--
-- 🔴 执行顺序: 本 DDL 必须先于新 factory jar 部署(ServiceAppPO 已映射 userScope 列, 老库无列则
--   queryServiceApp 查询直接报 Unknown column)! 部署序 = 93号DDL → factory 8.3.032 jar → 冒烟。
--   与 84 号无顺序耦合: 84 号白名单已含 issueUserToken(2026-12-07 追加), 任何顺序执行均保持 through=1。
--
-- 前置条件: 76 号已执行(serviceapp 表存在)
-- 幂等性:   ALTER 重复执行报 1060(列已存在)可跳过; INSERT NOT EXISTS 幂等
-- 回滚方式: 段3(删 operation 行; userScope 列保留不删——PO 已映射, 删列将炸 jar, 回滚 jar 时才可删列)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 出票范围列(存量五行自动填缺省 COMPANY) ----------
ALTER TABLE communion.serviceapp
  ADD COLUMN userScope VARCHAR(16) NOT NULL DEFAULT 'COMPANY' COMMENT 'issueUserToken出票范围: COMPANY=仅绑定账号同公司(缺省)/ALL=不限公司';

-- ---------- 段2: 登记出票端点(through=1 免检, write=0 与 issueServiceToken 同族) ----------
INSERT INTO communion.operation (operation, name, through, type, status, system, `write`)
SELECT 'issueUserToken', '集成方代用户出票', 1, 0, 0, 1, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'issueUserToken');

-- ---------- 段3: 回滚(仅需要时执行; 删 operation 行即时生效) ----------
-- DELETE FROM communion.operation WHERE operation = 'issueUserToken';
-- 急停出票通道: UPDATE communion.serviceapp SET status = 1, updateTime = NOW() WHERE appId IN (...);
-- (回滚 jar 后才可删列: ALTER TABLE communion.serviceapp DROP COLUMN userScope;)

-- ---------- 段4: 验证 ----------
-- SHOW COLUMNS FROM communion.serviceapp LIKE 'userScope';   -- 期望: varchar(16) NOT NULL DEFAULT 'COMPANY'
-- SELECT appId, uid, userScope, status FROM communion.serviceapp;   -- 期望五应用 userScope=COMPANY
-- SELECT oid, operation, through, `write`, status FROM communion.operation WHERE operation = 'issueUserToken';
-- 冒烟(某应用):
--   curl -X POST https://platform-erp.fanglin.vip/issueUserToken.do \
--        -d "appId=platform&appSecret=<secret>&userId=FL-xxxxx"
--   期望: {"token":"T1-...","expiresIn":"7200"}; 用 token 调业务接口验证身份与 operations 白名单
