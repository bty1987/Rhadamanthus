-- ============================================================================
-- 91_token_passcode_baitianyu.sql
-- ============================================================================
-- 用途: 为 requestAuthCode 免登换票预置通行码(factory.token)——
--       白添宇(FL-00479, uid=34) 一人一码, 应用持 (userId, code, secret) 即可换出本人票
--
-- 🔴 执行前必改: 把 <code> 替换为桌面《免登换票凭证20261207-白添宇.txt》中的 code 明文
--    (code 不随本文件入仓库; secret 由 code 经 AuthKey AES 加密生成, 与 code 成对交付)
--
-- 参数说明:
--   key     = code 明文(requestAuthCode 的 code 参数)
--   status  = 0 启用(queryTokenByKey 只认 status=0; 停码置 1)
--   buid    = 34(白添宇 uid; >0 即一人一码绑定, 其他 userId 用此码换票被 110008 拒)
--   timeout = -1 出永久票(authentication.setTimout(TIMEOUT_INT));
--             0 出正常超时票; 开关 authcodeNoPermanent(sysconfig, 缺省关)开启后 -1 也按正常超时
--
-- 前置条件: factory 库可写; uid=34 在库在职(记忆实锤, 执行后段4 复核)
-- 幂等性:   NOT EXISTS by key, 可重跑
-- 回滚方式: 段3(DELETE 该码; 立即失效, 已换出的存量票不受影响——老 AES 串无服务端吊销,
--           急停需另行处理该用户令牌)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 预检(确认 uid 与在职) ----------
-- SELECT uid, userId, currentName, status, roleId, companyId
-- FROM communion.user WHERE userId = 'FL-00479';

-- ---------- 段2: 发码(NOT EXISTS 幂等) ----------
INSERT INTO factory.token (`key`, status, buid, timeout)
SELECT '<code>', 0, 34, -1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM factory.token WHERE `key` = '<code>');

-- ---------- 段3: 回滚/停码(仅需要时执行) ----------
-- DELETE FROM factory.token WHERE `key` = '<code>';            -- 删码
-- UPDATE factory.token SET status = 1 WHERE `key` = '<code>';  -- 停码(保留记录)

-- ---------- 段4: 验证 ----------
-- SELECT tid, `key`, status, buid, timeout FROM factory.token WHERE `key` = '<code>';
-- 期望: status=0, buid=34, timeout=-1;
-- 换票冒烟见桌面清单 curl.
