-- ============================================================================
-- 89_serviceapp_five_apps.sql
-- ============================================================================
-- 用途: 五应用接入 ERP 服务令牌通道登记(communion.serviceapp 五行):
--       platform(装企) / supplier(供应链) / construction(工程) / crm / finance(财务)
--       接入方式 = POST /issueServiceToken.do (appId+appSecret) → 短时 T1- 令牌 →
--       放 authentication 参数或 X-Auth-Token 头调业务接口(推荐接入方式, 替代长期固定凭证/裸串)
--
-- 🔴 前置条件:
--   1. 76 号 SQL 已执行(serviceapp 表 + authtoken.appId + operation issueServiceToken 登记);
--      若报 1146 表不存在 = 76 号未执行, 先执行 76 号再执行本批。
--   2. 🔴 五个绑定专用账号须先在 ERP 创建并保证在职+有角色(否则换 token 报 110041"集成方凭证无效"):
--      uid = svcplatform / svcsupplier / svcconstruction / svccrm / svcfinance
--      账号命名约定: 前缀 svc + 应用名, 仅作服务令牌身份, 不发人工密码(或仅内部保管);
--      INSERT 本身无外键约束可先落, 换 token 前账号必须存在。
--   3. operations 为起步白名单(保守最小集), 业务确认各应用实际调用面后 UPDATE 扩展;
--      🔴 through=0 的接口另需绑定账号有对应 roleoperation 授权行, 否则 110043/无操作权限。
--
-- secret 口径: openssl rand -hex 32 等价 CSPRNG 生成, 库存 SHA-256 小写 hex(不存原文);
--             明文凭证串仅线下交付(桌面: 集成方凭证20261207-五应用.txt), 不入仓库。
--
-- ipWhitelist: 起步阶段留空(空=不限, 76号口径不推荐长留), 各应用出口 IP 稳定后补登记。
-- tokenTtl:    7200 秒(默认, 代码护栏 300~43200)。
--
-- 前置条件汇总见上; 幂等性: NOT EXISTS by appId, 可重跑(重复执行 0 行)
-- 回滚方式: 段3(DELETE 五行; 已签发令牌随自然过期失效, 急停用停用模板见段3)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 原值备份(若五 appId 已有旧登记) ----------
CREATE TABLE IF NOT EXISTS bak_serviceapp_20261207_89 AS
SELECT *
FROM communion.serviceapp
WHERE appId IN ('platform','supplier','construction','crm','finance');

-- ---------- 段2: 五应用登记(NOT EXISTS 幂等) ----------

INSERT INTO communion.serviceapp (appId, name, secretHash, uid, operations, ipWhitelist, tokenTtl, status)
SELECT 'platform', '装企(platform)', '989083d87c74bbc48db63ae527d6eff8ad6791ca9e2cede18893bc62d65655a2', 'svcplatform',
       'current,queryDecorationByOrderId,queryDecorationSchedule', '', 7200, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.serviceapp WHERE appId = 'platform');

INSERT INTO communion.serviceapp (appId, name, secretHash, uid, operations, ipWhitelist, tokenTtl, status)
SELECT 'supplier', '供应链(supplier)', '8906ebd042ba34cfd929596e1d6ba70db099973c587037b15edc7b65cdf648e1', 'svcsupplier',
       'current,queryStorehouseForSelf', '', 7200, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.serviceapp WHERE appId = 'supplier');

INSERT INTO communion.serviceapp (appId, name, secretHash, uid, operations, ipWhitelist, tokenTtl, status)
SELECT 'construction', '工程(construction)', 'fe8ad79c6d3d2cac3b6080203df08354810f1da0254af9a84e5812f06b0767f3', 'svcconstruction',
       'current,queryConstructionNode,queryConstructionPlanByOrderId,queryConstructionSchedule', '', 7200, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.serviceapp WHERE appId = 'construction');

INSERT INTO communion.serviceapp (appId, name, secretHash, uid, operations, ipWhitelist, tokenTtl, status)
SELECT 'crm', 'CRM(crm)', '334420040c0da9d8a7011f39bdccb7bd1c52fbd6cd4483d3c47f44424921ac46', 'svccrm',
       'current,queryCustomerChanceByCcid,queryCustomerOriginByCsid', '', 7200, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.serviceapp WHERE appId = 'crm');

INSERT INTO communion.serviceapp (appId, name, secretHash, uid, operations, ipWhitelist, tokenTtl, status)
SELECT 'finance', '财务(finance)', '21be3a31659b54c18fa0e13e547160297f8acf08e044bf53d9042ac74b4f97f1', 'svcfinance',
       'current,queryReceiptType,queryPaytranByPtid,queryPaymentByPid', '', 7200, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.serviceapp WHERE appId = 'finance');

-- ---------- 段3: 运维模板(仅需要时执行) ----------
-- 3a. 回滚(删除本批登记):
-- DELETE FROM communion.serviceapp WHERE appId IN ('platform','supplier','construction','crm','finance');
-- 3b. 停用某应用(已签发令牌 ≤60s 全失效):
-- UPDATE communion.serviceapp SET status = 1, updateTime = NOW() WHERE appId = '<appId>';
-- 3c. 轮换 secret(老令牌到期自然失效; 需立即作废见 76 号模板 authtoken revokeFlag):
-- UPDATE communion.serviceapp SET secretHash = SHA2('<新secret>', 256), updateTime = NOW() WHERE appId = '<appId>';
-- 3d. 扩展接口白名单(业务确认后):
-- UPDATE communion.serviceapp SET operations = '<action名,逗号分隔,不支持通配>', updateTime = NOW() WHERE appId = '<appId>';
-- 3e. 补出口 IP 白名单:
-- UPDATE communion.serviceapp SET ipWhitelist = '<IP,逗号分隔>', updateTime = NOW() WHERE appId = '<appId>';

-- ---------- 段4: 验证 ----------
-- SELECT appId, name, uid, operations, ipWhitelist, tokenTtl, status
-- FROM communion.serviceapp WHERE appId IN ('platform','supplier','construction','crm','finance');
-- 期望: 5 行, status=0, uid=svc* 五账号;
-- 换 token 冒烟(任一应用, 账号建好后):
--   curl -X POST https://<erp域名>/issueServiceToken.do -d "appId=platform&appSecret=<secret>"
--   期望: {"token":"T1-...","expiresIn":"7200"}
-- 绑定账号核验:
-- SELECT userId, currentName, status, companyId FROM communion.user WHERE userId IN
-- ('svcplatform','svcsupplier','svcconstruction','svccrm','svcfinance');
