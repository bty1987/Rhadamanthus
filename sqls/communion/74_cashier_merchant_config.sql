-- =====================================================================
-- 74号: 收银台商户公钥配置——方林生态2026年11月账单 4 户(济南×2/爱林济南/北京)
-- =====================================================================
-- 用途:
--   communion.systemconfig(group='payment')按"收银台商户号→收银台公钥"惯例登记 4 户新商户,
--   全部 company=0(沿 company=0 payment 行既有家法, key=收银台商户号, value=收银台公钥);
--   新一代收单商户号不入 systemconfig, 按既有惯例记 comment(公司名-收单商户号)。
--
--   4 户清单(文档《方林生态账单2026年11月(方林集团4户)》):
--     ① 方林家居装饰有限公司济南分公司  9994220220B21AO  syfh-fljjzsyxgsjnfgs
--     ② 方林家居装饰有限公司济南分公司  9994220220B21XB  syfh-fljjzsyxgsjnfgs-2
--     ③ 辽宁爱林装饰装修有限公司济南分公司 9994220220B2268 syfh-lnalzszxyxgsjnfgs
--     ④ 北京方林家居装饰有限公司        9994220220B252S  syfh-bjfljjzsyxgs
--
--   ⚠️ 已实测生产(2026-12-05): 既有 payment 行只有 njfgs(南京)系列, jnfgs(济南)与
--   裸 bjfljjzsyxgs 四个 key 全部不存在, 纯新增无换钥冲突。
--
-- 前置条件:
--   - 无 DDL 依赖; 与发版无先后约束(配置表即插即生效)。
--
-- 幂等性: INSERT...SELECT...FROM DUAL + NOT EXISTS(key) 守卫(MySQL5.6 无 FROM DUAL 会 5030, 沿71号教训), 可重跑。
--
-- 回滚方式:
--   DELETE FROM communion.systemconfig WHERE `group`='payment'
--     AND `key` IN ('syfh-fljjzsyxgsjnfgs','syfh-fljjzsyxgsjnfgs-2','syfh-lnalzszxyxgsjnfgs','syfh-bjfljjzsyxgs');
--
-- 验证语句:
--   SELECT scid, `key`, LEFT(`value`,40), `comment`, company FROM communion.systemconfig
--    WHERE `key` IN ('syfh-fljjzsyxgsjnfgs','syfh-fljjzsyxgsjnfgs-2','syfh-lnalzszxyxgsjnfgs','syfh-bjfljjzsyxgs');
--   -- 应 4 行, company=0
-- =====================================================================

-- ---------- 段1: 方林家居济南分公司 收银台 syfh-fljjzsyxgsjnfgs(收单 9994220220B21AO) ----------
INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'payment', 'syfh-fljjzsyxgsjnfgs',
       'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEUtPvOdZ1dcmUYBqHn2j1qSDxeH7pzNA6cAeSSidzlff/CcwpYhpJtin5++910HN3l9CAtcxAjlfEuFiKpCaKMQ==',
       34, '方林家居装饰有限公司济南分公司-9994220220B21AO', 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'syfh-fljjzsyxgsjnfgs');

-- ---------- 段2: 方林家居济南分公司 收银台 syfh-fljjzsyxgsjnfgs-2(收单 9994220220B21XB) ----------
INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'payment', 'syfh-fljjzsyxgsjnfgs-2',
       'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEsNBCiUSBB5Y44YK9eJ0+zSwBBqML0jbNZQvSy65I6d+bk/KCw7+Xz1ZrG7F/z+ReGUDFg3pVEbr6xtItkOr7FQ==',
       34, '方林家居装饰有限公司济南分公司-9994220220B21XB', 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'syfh-fljjzsyxgsjnfgs-2');

-- ---------- 段3: 爱林装饰济南分公司 收银台 syfh-lnalzszxyxgsjnfgs(收单 9994220220B2268) ----------
INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'payment', 'syfh-lnalzszxyxgsjnfgs',
       'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEaPs0fuFslU3ETVWzA02LsTh4JZ3F7m6bJ9YBvhJcKGNgOzKv7qi7EjwJAdqPPZg7zMbPXYKRlOlgmuyqoe3sMg==',
       34, '辽宁爱林装饰装修有限公司济南分公司-9994220220B2268', 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'syfh-lnalzszxyxgsjnfgs');

-- ---------- 段4: 北京方林家居 收银台 syfh-bjfljjzsyxgs(收单 9994220220B252S) ----------
INSERT INTO communion.systemconfig (`group`, `key`, `value`, cuid, `comment`, company)
SELECT 'payment', 'syfh-bjfljjzsyxgs',
       'MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAEuQm2R58hpE3FvXHM+BYwDK1g9U2vFeQAin0bNQpKxVxDP1g4UZgipe4ECVn4M9mZ9AekNpDh8OnbwbazuSKNFQ==',
       34, '北京方林家居装饰有限公司-9994220220B252S', 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'syfh-bjfljjzsyxgs');

-- ---------- 验证 ----------
SELECT scid, `key`, LEFT(`value`,40) AS pubkey_head, `comment`, company
FROM communion.systemconfig
WHERE `key` IN ('syfh-fljjzsyxgsjnfgs','syfh-fljjzsyxgsjnfgs-2','syfh-lnalzszxyxgsjnfgs','syfh-bjfljjzsyxgs');
