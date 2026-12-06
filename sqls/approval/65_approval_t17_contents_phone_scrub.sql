-- =====================================================================
-- 65: approval type=17(客源初审) contents 清除电话号信息(密文+掩码明文)
-- =====================================================================
-- 库: approval(approval.approval.contents, varchar(256))
-- 用途:
--   审批文本一律不携带敏感字段(安全规范), type=17 contents 现存两形态电话尾缀, 全部截除:
--     形态1(471行, 近期): `...楼盘:xxx ENC(V1:base64==)`  —— 密文电话(encryptPhone 回显拼入)
--     形态2(1080行, 存量): `...楼盘:xxx,电话:152****4463` —— 前三后四掩码明文
--   两形态均实测位于 contents 最尾部(ENC 行 `)` 即末字符, HEX 实锤; 电话段长恒 15 字符,
--   LOCATE 定位 + LEFT 截尾即精确删除, 无中间形态(multi_enc=0, seg_len 变体=0, 全号明文=0)
-- 执行前置条件:
--   ① 生产主库执行(MySQL 5.6, 无 REGEXP_REPLACE 故用 LOCATE+LEFT), 全部幂等可重跑
--   ② Step1 先建备份表并回报行数(预期 1551; 若两形态有交集则略少, 两 UPDATE 互不影响)
--   ③ 预期影响行数: Step2=471, Step3=1080; 重跑均 0 行
-- 🔴 遗留(代码侧, 本 SQL 不解决):
--   客源初审提交链仍在把电话(现为 ENC 密文)拼进 contents, 清完存量后新单会继续产生密文尾缀,
--   需另行改 content 拼装逻辑(去掉电话段)堵源头
-- 回滚方式:
--   UPDATE approval.approval a
--   JOIN approval.bak_approval_t17_contents_20261204 b ON b.aid = a.aid
--   SET a.contents = b.contents;
-- =====================================================================

-- ---------- Step1: 备份待清理行(执行后回报行数, 预期 1551) ----------
CREATE TABLE approval.bak_approval_t17_contents_20261204 AS
SELECT aid, contents
FROM approval.approval
WHERE type = 17
  AND (contents LIKE '% ENC(V1:%' OR contents LIKE '%,电话:%');

-- ---------- Step2: 截除密文电话尾缀(预期 471 行) ----------
UPDATE approval.approval
SET contents = LEFT(contents, LOCATE(' ENC(V1:', contents) - 1)
WHERE type = 17
  AND contents LIKE '% ENC(V1:%';

-- ---------- Step3: 截除掩码明文电话尾缀(预期 1080 行) ----------
UPDATE approval.approval
SET contents = LEFT(contents, LOCATE(',电话:', contents) - 1)
WHERE type = 17
  AND contents LIKE '%,电话:%';

-- =====================================================================
-- 验证语句
-- =====================================================================
-- 验证1: 清理后应全部为 0
-- SELECT COUNT(*) AS left_enc_or_phone FROM approval.approval
--  WHERE type=17 AND (contents LIKE '% ENC(V1:%' OR contents LIKE '%,电话:%');

-- 验证2: 全库 type=17 再无 11 位手机号形态(应为 0)
-- SELECT COUNT(*) FROM approval.approval
--  WHERE type=17 AND contents REGEXP '1[3-9][0-9]{9}';

-- 验证3: 抽样比对效果(样例 aid: 2145045 密文行 / 2143855 密文行 / 333956 电话行)
-- SELECT aid, contents FROM approval.approval WHERE aid IN (2145045, 2143855, 333956);

-- 验证4: 备份表行数核对
-- SELECT COUNT(*) FROM approval.bak_approval_t17_contents_20261204;
