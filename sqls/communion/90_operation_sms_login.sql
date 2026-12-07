-- ============================================================================
-- 90_operation_sms_login.sql
-- ============================================================================
-- 用途: Office 办公小程序免密短信登录两接口登记 communion.operation -> through=1(放行) + type=1(组标签)
--       背景: 用户拍板两种登录方式并存 —— ①账号密码直达(87 号 loginSmsVerify=off) ②手机号+短信验证码免密登录(新通道)。
--       免密登录发码/验码发生在登录之前(无任何令牌), 须显式登记 through=1 否则被拦截器 110005 拦截。
--
-- 接口  : sendSmsCodeForLogin / loginBySmsCode(communion LoginAction, jar=common+information+personel 同批)
-- 防线声明(免检不等于裸奔, 与 sendSmsCode/verifySmsCode 二验族同级防护):
--   发码口 = 图形验证码前置(verifyKey 域解密 + usedSecurityCode 一次性消费防重放)
--            + 同 IP 10min 发码 >=5 次限速(IpRateLimiter)
--            + 同手机号 60s 频控 / 24h 上限(sms.dailyLimit, 码表共用)
--            + 手机号须唯一绑定在职且允许登录用户, 统一 110004 防手机号枚举;
--   验码口 = 同 IP / 同手机号 10min 失败 >=10 次拒绝 + 单码错 5 次作废 + 恒时比较 + 条件更新消费(防并发重放);
--   登录口 = doLogin 同款 IP 失败限速(AUTH_FAIL_LOG) + 登录日志(LoginLog OPERATETYPE=AUTHCODE)
--            + 默认密码/pwdreset=1 照样签发受限令牌(仅限改密) + isLogin FIP 位校验。
--
-- 🔴 与 84 号白名单的关系: 84 号已追加 sendSmsCodeForLogin/loginBySmsCode 进免检白名单(2026-12-07 同批修订),
--   因此本批与 84 号执行顺序无关, 任意顺序执行终态一致(84 不会把本批两行降回 2)。
--
-- type=1 语义: 86 号 Applet 组并入的组标签, 本批两行并入 type=1, 整组关闸/回滚时一并作用。
--
-- 前置条件: 90 号配套 jar(common+information+personel)部署前后皆可(operation 先行不报错, 接口未部署时调用 404);
--           无需重启(AccessInterceptor 每请求实时读 operation, 即时生效)
-- 幂等性:   段2/段3 天然幂等(重复执行第二遍 0 行)
-- 回滚方式: 段4(删 bak 快照命中的新增行; 若存量行被段2 拉齐过, 先按 bak 恢复)
-- 验证语句: 段5
-- ============================================================================

-- ---------- 段1: 备份(值级快照, 本批名单命中的存量行; 新接口正常为空表) ----------
CREATE TABLE IF NOT EXISTS bak_operation_smslogin_20261207_90 AS
SELECT *
FROM communion.operation
WHERE operation IN ('sendSmsCodeForLogin', 'loginBySmsCode');

-- ---------- 段2: 存量拉齐(若同名行已存在, 统一到目标档位/标签) ----------
UPDATE communion.operation
SET through = 1, type = 1, system = 1, status = 0
WHERE operation IN ('sendSmsCodeForLogin', 'loginBySmsCode')
  AND (through <> 1 OR type <> 1 OR system <> 1 OR status <> 0);

-- ---------- 段3: 未登记幂等 INSERT(照 86 号口径: system=1/status=0/name=NULL) ----------
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'sendSmsCodeForLogin', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'sendSmsCodeForLogin');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'loginBySmsCode', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'loginBySmsCode');

-- ---------- 段4: 回滚(仅需要时执行) ----------
-- 恢复存量行(按 bak 快照精确恢复, 含本批未建表前的原值):
-- UPDATE communion.operation o
-- JOIN bak_operation_smslogin_20261207_90 b ON b.oid = o.oid
-- SET o.through = b.through, o.type = b.type, o.system = b.system, o.status = b.status;
-- 删除本批新增行(仅回滚登记, 不影响 jar 接口本身——回滚后接口被拦截器 110005 拦截, 免密登录即停用):
-- DELETE FROM communion.operation
-- WHERE operation IN ('sendSmsCodeForLogin', 'loginBySmsCode')
--   AND oid NOT IN (SELECT oid FROM bak_operation_smslogin_20261207_90);

-- ---------- 段5: 验证 ----------
-- 5a. 两行应为 through=1/type=1/system=1/status=0(期望 2 行):
-- SELECT operation, name, system, status, through, type, `write`, logFlag
-- FROM communion.operation
-- WHERE operation IN ('sendSmsCodeForLogin', 'loginBySmsCode');
-- 5b. 全表仅应剩白名单 + 各放行批次的 through=1(不应出现其他业务行混入 through=1):
-- SELECT COUNT(*) FROM communion.operation WHERE through = 1;
-- 5c. 紧急停用免密短信登录(改库即生效, 无需回滚 jar):
-- UPDATE communion.operation SET through = 2 WHERE operation = 'loginBySmsCode' AND through = 1;
-- UPDATE communion.operation SET through = 2 WHERE operation = 'sendSmsCodeForLogin' AND through = 1;
