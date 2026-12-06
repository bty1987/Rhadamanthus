-- =====================================================================
-- 81号: 收银台商户公钥换钥 UPDATE——方林生态济南/北京 4 户(74号同批商户, 公钥全部轮换)
-- =====================================================================
-- 用途:
--   74号已执行的 4 条 payment 配置(scid 3200~3203)公钥轮换: 生产实测现值=74号旧钥
--   (逐字一致), 本脚本按新账单公钥就地 UPDATE, key/company/comment 均不动。
--
--   新旧对照(现值 → 新值均为完整公钥, 见各 UPDATE 的 WHERE 守卫与 SET):
--     syfh-fljjzsyxgsjnfgs     方林家居济南(UtPv...KMQ== → A1sd...9fw==)
--     syfh-fljjzsyxgsjnfgs-2   方林家居济南(sNBC...7FQ== → g9QK.../Tw==)
--     syfh-lnalzszxyxgsjnfgs   爱林济南(aPs0...3sMg== → CoOd...zxA==)
--     syfh-bjfljjzsyxgs        北京方林家居(uQm2...KNFQ== → FmLo...+lw==)
--
--   ⚠️ 换钥生效口径: 支付回调验签使用库中公钥, UPDATE 即生效无需重启;
--      若收银台侧已先行切新钥, 未执行本脚本期间回调验签将失败(签名对不上)。
--
-- 前置条件:
--   - 74号已执行(4行已存在, 实测 scid 3200~3203);
--   - 值级守卫: WHERE value = 旧钥 —— 若现值已非旧钥(他人手动换过/已换新钥),
--     该条 UPDATE 命中 0 行跳过, 不会破坏现场; 执行后核对验证段行数, 不足4行人工介入。
--
-- 幂等性: UPDATE 带旧钥值级守卫, 重复执行第二次命中 0 行(值已是新钥), 天然幂等。
--
-- 回滚方式:
--   UPDATE communion.systemconfig s, communion.bak_systemconfig_pubkey_20261206_81 b
--   SET s.`value` = b.`value`
--   WHERE s.scid = b.scid;
--   (旧钥即74号INSERT字面值, bak表另存一份供追溯)
--
-- 验证语句:
--   SELECT scid, `key`, `value`, company FROM communion.systemconfig
--   WHERE `key` IN ('syfh-fljjzsyxgsjnfgs','syfh-fljjzsyxgsjnfgs-2','syfh-lnalzszxyxgsjnfgs','syfh-bjfljjzsyxgs');
--   -- 4行 value 应全部等于本脚本新钥字面值
-- =====================================================================

-- ---------- 段1: 旧钥备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_systemconfig_pubkey_20261206_81 AS
SELECT scid, `group`, `key`, `value`, cuid, createTime, `comment`, company
FROM communion.systemconfig
WHERE `key` IN ('syfh-fljjzsyxgsjnfgs','syfh-fljjzsyxgsjnfgs-2','syfh-lnalzszxyxgsjnfgs','syfh-bjfljjzsyxgs');

SELECT COUNT(*) AS bak_rows FROM communion.bak_systemconfig_pubkey_20261206_81;  -- 应=4

-- ---------- 段2: 换钥UPDATE(4条, 各带旧钥值级守卫) ----------
UPDATE communion.systemconfig
SET `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEA1sdcl1xp6pDcHwQbakPFflNXMmh3U0S+ieW77VsSZ482r+QXnG7UbVmfaw205Kyv6r1aHYL4fUP/x28vEW9fw=='
WHERE `key` = 'syfh-fljjzsyxgsjnfgs'
  AND `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEUtPvOdZ1dcmUYBqHn2j1qSDxeH7pzNA6cAeSSidzlff/CcwpYhpJtin5++910HN3l9CAtcxAjlfEuFiKpCaKMQ==';

UPDATE communion.systemconfig
SET `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEg9QKKbdEeu3Up7NnG6EnC75GcMMNVJRQ9Qkzn3Ser76bQv3wYeyVu/RMQdBDtMGa7I3I6941WoKtLq3mmTF/Tw=='
WHERE `key` = 'syfh-fljjzsyxgsjnfgs-2'
  AND `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEsNBCiUSBB5Y44YK9eJ0+zSwBBqML0jbNZQvSy65I6d+bk/KCw7+Xz1ZrG7F/z+ReGUDFg3pVEbr6xtItkOr7FQ==';

UPDATE communion.systemconfig
SET `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAECoOddbW0AapZFdZ6RQUHhyCKavbxw0wMUEaWWDARGG3e05DMIS5Kx6DXC+lordPhzqC/4zJgCrE9m1AGkZnzxA=='
WHERE `key` = 'syfh-lnalzszxyxgsjnfgs'
  AND `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEaPs0fuFslU3ETVWzA02LsTh4JZ3F7m6bJ9YBvhJcKGNgOzKv7qi7EjwJAdqPPZg7zMbPXYKRlOlgmuyqoe3sMg==';

UPDATE communion.systemconfig
SET `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEFmLoUgK5dAqte4XNUDYSD8BlVzyFt2Fh8bs+GIBekrPrLjNAEZe84cAjy3mpCvzQK1bCSmtFMnVPSKJYBv/+lw=='
WHERE `key` = 'syfh-bjfljjzsyxgs'
  AND `value` = 'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEuQm2R58hpE3FvXHM+BYwDK1g9U2vFeQAin0bNQpKxVxDP1g4UZgipe4ECVn4M9mZ9AekNpDh8OnbwbazuSKNFQ==';

SELECT ROW_COUNT() AS last_updated;  -- 最后一条影响行数(逐条执行时各自核对=1)

-- ---------- 验证 ----------
SELECT scid, `key`, `value`, company FROM communion.systemconfig
WHERE `key` IN ('syfh-fljjzsyxgsjnfgs','syfh-fljjzsyxgsjnfgs-2','syfh-lnalzszxyxgsjnfgs','syfh-bjfljjzsyxgs');
-- 4行 value 应全部等于本脚本新钥字面值(任一行不符=该行现值非旧钥被守卫跳过, 人工介入)
