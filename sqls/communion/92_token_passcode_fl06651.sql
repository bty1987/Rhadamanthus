-- ============================================================================
-- 92_token_passcode_fl06651.sql
-- ============================================================================
-- 用途: 为 FL-06651 发 requestAuthCode 免登换票通行码(照 91 号家法, 一人一码)
--       code = 670cb09b44804d42781ef5f11b1ee0b3 (secret 已按 844dd1 兜底密钥生成, 桌面清单交付)
--
-- 机制说明: requestAuthCode 校验 token.buid>0 时必须等于换票 userId 的 uid ——
--   一个 code 只能服务一个绑定用户; 给其他人用必 110008。开通新用户 = 每人一条本样式 INSERT。
--
-- 前置条件: communion.user 存在 userId='FL-06651'(EXISTS 守卫, 不存在则 0 行受影响, 请回报核拼写)
-- 幂等性:   NOT EXISTS by key, 可重跑
-- 回滚方式: 段3(DELETE 该码)
-- 验证语句: 段4
-- ============================================================================

-- ---------- 段1: 预检(确认此人 uid/在职) ----------
-- SELECT uid, userId, currentName, status, roleId, companyId
-- FROM communion.user WHERE userId = 'FL-06651';

-- ---------- 段2: 发码(buid 子查询定位, EXISTS 守卫防不存在) ----------
INSERT INTO factory.token (`key`, status, buid, timeout)
SELECT '670cb09b44804d42781ef5f11b1ee0b3', 0,
       (SELECT uid FROM communion.user WHERE userId = 'FL-06651' LIMIT 1), -1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM factory.token WHERE `key` = '670cb09b44804d42781ef5f11b1ee0b3')
  AND EXISTS (SELECT 1 FROM communion.user WHERE userId = 'FL-06651' LIMIT 1);

-- ---------- 段3: 回滚/停码(仅需要时执行) ----------
-- DELETE FROM factory.token WHERE `key` = '670cb09b44804d42781ef5f11b1ee0b3';
-- UPDATE factory.token SET status = 1 WHERE `key` = '670cb09b44804d42781ef5f11b1ee0b3';

-- ---------- 段4: 验证 ----------
-- SELECT t.tid, t.`key`, t.status, t.buid, t.timeout, u.userId
-- FROM factory.token t LEFT JOIN communion.user u ON u.uid = t.buid
-- WHERE t.`key` = '670cb09b44804d42781ef5f11b1ee0b3';
-- 期望: status=0, buid=FL-06651 的 uid, timeout=-1;
-- 换票冒烟: https://platform-erp.fanglin.vip/requestAuthCode.do?userId=FL-06651&code=670cb09b44804d42781ef5f11b1ee0b3&secret=<secret>
