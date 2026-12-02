-- ============================================================================
-- 61_normtion_split.sql
-- ============================================================================
-- 用途: 定额单拆单锁定。进入拆单页(normtionSplit)即把 normtion.split 置 1,
--   锁定后不再按基础数据覆盖已有定额行:
--     · 定额明细页"生成定额"(makeNormtion 整单重算) → 拒绝, 报 200139
--     · 施工流程等自动入口的报价项重算 → 静默跳过
--     · 已生成过定额的拓展单/增减单再次触发 → 跳过(保留手改数量)
--     · 新的拓展单/增减单 → 照常生成新行
--   回退拆单(unsplitNormtion)把 split 置回 0, 之后可重新按基础数据生成(手改数量会被覆盖)。
-- 内容:
--   段1 quotation.normtion 加列 split(默认 0 = 存量全部未拆单, 行为与现状一致)
--   段2 communion.operation 登记两个接口:
--       splitNormtion   through=1(免检, 与 norm 族一致; 进入拆单页自动调用)
--       unsplitNormtion through=0(强权限; 暂不配 roleoperation = 暂时谁也不给)
-- 执行前置/部署顺序: 🔴 先执行本 SQL, 再发 quotation jar
--   (新 jar 的 NormtionPO/NormtionDO 映射 split 列, 列不存在会导致定额单查询报错)
-- 幂等性: 段1 加列需先确认列不存在(MySQL 5.6 无 ADD COLUMN IF NOT EXISTS), 重复执行会报
--   Duplicate column, 可忽略; 段2 NOT EXISTS 守卫, 可重复执行。
-- 回滚方式:
--   ALTER TABLE quotation.normtion DROP COLUMN split;
--   DELETE FROM communion.operation WHERE operation IN ('splitNormtion', 'unsplitNormtion');
--   (回滚前须先回退 quotation jar)
-- 授权(以后需要开放回退时):
--   INSERT INTO communion.roleoperation (rid, oid, cuid, company)
--   SELECT <rid>, oid, <cuid>, <company> FROM communion.operation WHERE operation = 'unsplitNormtion';
-- ============================================================================

-- ---------- 段0: 现状核对 ----------
SHOW COLUMNS FROM quotation.normtion LIKE 'split';   -- 期望 0 行
SELECT operation, through FROM communion.operation WHERE operation IN ('splitNormtion', 'unsplitNormtion');   -- 期望 0 行

-- ---------- 段1: normtion 加拆单标记 ----------
ALTER TABLE quotation.normtion ADD COLUMN split tinyint NOT NULL DEFAULT 0 COMMENT '拆单标记: 0未拆单 1已拆单(不再按基础数据覆盖已有定额行)';

-- ---------- 段2: 接口登记 ----------
INSERT INTO communion.operation (operation, name, through, type, status, system) SELECT 'splitNormtion', '定额单拆单锁定', 1, 0, 0, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'splitNormtion');

INSERT INTO communion.operation (operation, name, through, type, status, system) SELECT 'unsplitNormtion', '定额单回退拆单', 0, 0, 0, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'unsplitNormtion');

-- ---------- 段3: 验证 ----------
SHOW COLUMNS FROM quotation.normtion LIKE 'split';   -- 期望 1 行, Default 0
SELECT split, COUNT(*) FROM quotation.normtion GROUP BY split;   -- 期望全部为 0
SELECT oid, operation, name, through FROM communion.operation WHERE operation IN ('splitNormtion', 'unsplitNormtion');   -- 期望 2 行: through 1 / 0
SELECT COUNT(*) FROM communion.roleoperation ro JOIN communion.operation o ON ro.oid = o.oid WHERE o.operation = 'unsplitNormtion';   -- 期望 0(暂不授权)
