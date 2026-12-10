-- ============================================================================
-- 84_operation_pass_gate_through1_to2.sql
-- ============================================================================
-- 用途: Operation PASS 档(through=1)收口 · 非免检白名单接口全部降档到 through=2(仅登录)
--       背景: 2026-12-07 夜间值守实锤"香港地址无任何令牌从用户列表/角色/审批/操作日志取数"——
--       AccessInterceptor through=1 分支口径为"不因凭证问题拦截", 无凭证照样执行业务返回数据
--       (12-04 空auth拖库 pageCustomer/pageApprovalCustomerOrigin 与 12-06 香港取数同通道)。
--
-- 为什么降档到 2 而不是 0(强校验):
--   through=2 仅验证有效凭证(T1 令牌/老串/AES(userId) 裸串), 不依赖 roleoperation 授权行,
--   员工登录即可用, 零配套零感知; 0 需要逐接口补 roleoperation 授权(28号批1模式的先自检+分波),
--   作为终态另行分批治理, 本批先把"无凭证可调"这一层堵死。
--   残余风险声明: through=2 仍接受 AES(userId) 裸串, 持有 encryptKey 者可自签(sysconfig 整表泄露
--   已定性)——该风险由 authBareCredentialReject 开关与 issueServiceToken HMAC 迁移(P3)另行处置。
--
-- 免检白名单(NOT IN, 保持 through=1 不动):
--   登录/上下文: doLogin, logout, ping, current
--   验证码族:    verifyCode, queryVode, wmCode, phoneAuthCode, sendSmsCode, verifySmsCode,
--                sendSmsCodeForLogin(免密短信登录发码, 2026-12-07 追加, 与 90 号配套)
--   免登换票(自带code/secret自认证): exchangeAuthCode, requestAuthCode, issueServiceToken,
--                issueUserToken(集成方代用户出票, 2026-12-07 追加, 与 93 号配套),
--                loginByWeChatCode, loginBySmsCode(免密短信登录, 2026-12-07 追加, 与 90 号配套),
--                makeSession, makeWeChatAppSession
--   第三方回调:  callback, callbackSwiftpass, callbackPostar, dingcallback, dingTalkCallback,
--                esignAuthCallback, phoneCallback, divisionCallback
--   客户端检查:  queryServer, checkMacontrol, checkLicense
--   NERP 同步:   syncVillageData
--   集成接口防御性兜底(through=2 本不命中, 防误改): syncAoods, syncStorehouse, syncStorehouseStock,
--                syncSupplier, syncInstorer
--   登录前/无凭证调用面(2026-12-10 实勘补充, AuthResolver 取值=Header(X-Auth-Token)→parameter(authentication)
--   →Cookie→attribute, 以下接口的调用方在该顺序下取不到凭证, 降 through=2 必断链):
--                queryLoginInfoByLoginFlag(PC 全员心跳, ~1.4万次/天空 auth 调用, 长期正解=前端带凭证后降2),
--                updateLoginInfoForAuthentication(免登换票: redirect.html 把 T1 票放 loginInfo.authentication
--                参数名, getParameter("authentication") 取不到 → 降2拦死免登入口),
--                socialAuthCode, QRCode(扫码登录链, 登录前调用),
--                queryDDUserInfo, requestDDConfig(钉钉 JSAPI 免登链, Ding 仓调用, 无 ERP 凭证),
--                syncUser, syncDepartment, syncDuty(NERP 同步三兄弟, 与 syncVillageData 同族, 原白名单漏列),
--                redirectDecorationContract, signateCustomer(合同/签约微信短信外链, 无会话)
--
-- 前置条件: 无(纯 UPDATE, 即时生效无需重启; AccessInterceptor 每请求实时读 operation)
-- 幂等性:   天然幂等(重复执行第二遍 0 行)
-- 回滚方式: 段3(从 bak 表恢复)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 备份(值级快照, 全部 through=1 行) ----------
CREATE TABLE IF NOT EXISTS bak_operation_through_20261207_84 AS
SELECT oid, operation, name, moduleId, type, through, status, system, logFlag
FROM communion.operation
WHERE through = 1;

-- ---------- 段2: 收口(through 1→2, 白名单外全部) ----------
UPDATE communion.operation
SET through = 2
WHERE through = 1
  AND operation NOT IN (
    'doLogin', 'logout', 'ping', 'current',
    'verifyCode', 'queryVode', 'wmCode', 'phoneAuthCode', 'sendSmsCode', 'verifySmsCode', 'sendSmsCodeForLogin',
    'exchangeAuthCode', 'requestAuthCode', 'issueServiceToken', 'issueUserToken', 'loginByWeChatCode', 'loginBySmsCode', 'makeSession', 'makeWeChatAppSession',
    'callback', 'callbackSwiftpass', 'callbackPostar', 'dingcallback', 'dingTalkCallback', 'esignAuthCallback', 'phoneCallback', 'divisionCallback',
    'queryServer', 'checkMacontrol', 'checkLicense',
    'syncVillageData',
    'syncAoods', 'syncStorehouse', 'syncStorehouseStock', 'syncSupplier', 'syncInstorer',
    'queryLoginInfoByLoginFlag', 'updateLoginInfoForAuthentication', 'socialAuthCode', 'QRCode',
    'queryDDUserInfo', 'requestDDConfig', 'syncUser', 'syncDepartment', 'syncDuty',
    'redirectDecorationContract', 'signateCustomer'
  );

-- ---------- 段3: 回滚(仅需要时执行; 按备份行精确恢复 through=1) ----------
-- UPDATE communion.operation o
-- JOIN bak_operation_through_20261207_84 b ON b.oid = o.oid
-- SET o.through = 1;

-- ---------- 段4: 验证 ----------
-- 4a. 剩余 through=1 应全部在白名单内(期望 0 行):
-- SELECT oid, operation FROM communion.operation WHERE through = 1
--   AND operation NOT IN ('doLogin','logout','ping','current','verifyCode','queryVode','wmCode',
--     'phoneAuthCode','sendSmsCode','verifySmsCode','sendSmsCodeForLogin','exchangeAuthCode','requestAuthCode',
--     'issueServiceToken','issueUserToken','loginByWeChatCode','loginBySmsCode','makeSession','makeWeChatAppSession',
--     'callback','callbackSwiftpass','callbackPostar','dingcallback','dingTalkCallback','esignAuthCallback',
--     'phoneCallback','divisionCallback','queryServer','checkMacontrol','checkLicense',
--     'syncVillageData','syncAoods','syncStorehouse','syncStorehouseStock','syncSupplier','syncInstorer',
--     'queryLoginInfoByLoginFlag','updateLoginInfoForAuthentication','socialAuthCode','QRCode',
--     'queryDDUserInfo','requestDDConfig','syncUser','syncDepartment','syncDuty',
--     'redirectDecorationContract','signateCustomer');
-- 4b. 本批降档行数(期望 = 段1 备份行数 - 白名单命中数):
-- SELECT COUNT(*) FROM communion.operation WHERE through = 2
--   AND oid IN (SELECT oid FROM bak_operation_through_20261207_84);
-- 4c. 抽查夜间报告涉及的接口已不在 through=1:
-- SELECT operation, through FROM communion.operation
--   WHERE operation IN ('queryUser','queryRole','pageApproval','queryOperationLog','pageCustomer','pageApprovalCustomerOrigin');
