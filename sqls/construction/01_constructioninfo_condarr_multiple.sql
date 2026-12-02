-- =====================================================================
-- 01号: constructionInfo页 condArr 配置升级——装修状态/工程状态多选(searcher selectMultiple)
-- =====================================================================
-- 用途:
--   工程信息列表页(constructionInfo)条件集由配置表驱动(constructionPage.getConfig,
--   pageConfig.condArr 有配置行时覆盖代码缺省数组), 代码侧缺省数组改动对生产无效;
--   本脚本在生产配置上激活两个多选条件(配套 searcher.js selectMultiple 控件 + decoration.js
--   规则 decoration-statuses/decoration-projectStatuses + DecorationDaoImpl statuses/projectStatuses 分支):
--     段1: cfid=328 原单选"工程状态"(decoration-projectStatus)行复用替换为多选"装修状态"(decoration-statuses),
--          sort 8 位不变, right授权行(cfrid=310, company=0)自动继承零操作;
--     段2: 新增多选"工程状态"(decoration-projectStatuses)行(sort=9);
--     段3: 新行 right 授权(company=0 全局哨兵, 与该页现有授权口径一致)。
--
-- 生效后页面条件: ...设计状态(7) | 装修状态多选(8) | 工程状态多选(9) | keyTime...
--
-- 前置条件:
--   - 前端件已部署(searcher.js selectMultiple + condition/decoration.js 规则, version.js .029),
--     后端 decoration jar(statuses/projectStatuses 分支)已部署——配置先行不报错(条件键渲染依赖规则库,
--     规则未到则该条件不渲染), 但要看到多选须前后端齐;
--   - cfid=328 存在且 value='decoration-projectStatus'(生产实测 321-328 八行, 段1 WHERE 守卫);
--   - 该页 right 授权现状=company 0 全局(实测39行), 各公司无独立行。
--
-- 幂等性: 段1 WHERE value 守卫; 段2/段3 NOT EXISTS 守卫, 可重跑。
--
-- 回滚方式:
--   UPDATE construction.constructionfunction SET value='decoration-projectStatus' WHERE cfid=328;
--   DELETE FROM platform.constructionfunctionright WHERE cfid=(SELECT cfid FROM construction.constructionfunction WHERE name='constructionInfo' AND `key`='condArr' AND value='decoration-projectStatuses');
--   DELETE FROM construction.constructionfunction WHERE name='constructionInfo' AND `key`='condArr' AND value='decoration-projectStatuses';
--
-- 验证语句:
--   SELECT cfid, value, sort FROM construction.constructionfunction WHERE name='constructionInfo' AND `key`='condArr' ORDER BY sort;  -- 9行, 8=decoration-statuses, 9=decoration-projectStatuses
--   SELECT r.cfrrid, r.company, r.cfid FROM platform.constructionfunctionright r JOIN construction.constructionfunction f ON r.cfid=f.cfid WHERE f.name='constructionInfo' AND f.`key`='condArr' ORDER BY f.sort;  -- 9行全有授权
-- =====================================================================

-- ---------- 段1: cfid=328 复用替换(单选工程状态 → 多选装修状态, right继承) ----------
UPDATE construction.constructionfunction
SET value = 'decoration-statuses', comment = '装修状态多选(selectMultiple), 2026-12替换原单选工程状态'
WHERE cfid = 328 AND value = 'decoration-projectStatus';

-- ---------- 段2: 新增多选工程状态行 ----------
INSERT INTO construction.constructionfunction (name, `key`, value, type, subtype, comment, sort)
SELECT 'constructionInfo', 'condArr', 'decoration-projectStatuses', 0, 1, '工程状态多选(selectMultiple)', 9
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM construction.constructionfunction
    WHERE name = 'constructionInfo' AND `key` = 'condArr' AND value = 'decoration-projectStatuses'
);

-- ---------- 段3: 新行 right 授权(company=0 全局) ----------
INSERT INTO platform.constructionfunctionright (name, company, cfid)
SELECT 'constructionInfo', 0,
       (SELECT cfid FROM construction.constructionfunction WHERE name = 'constructionInfo' AND `key` = 'condArr' AND value = 'decoration-projectStatuses' LIMIT 1)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM platform.constructionfunctionright r
    JOIN construction.constructionfunction f ON r.cfid = f.cfid
    WHERE r.name = 'constructionInfo' AND f.`key` = 'condArr' AND f.value = 'decoration-projectStatuses'
);

-- ---------- 验证 ----------
SELECT cfid, value, subtype, sort FROM construction.constructionfunction WHERE name = 'constructionInfo' AND `key` = 'condArr' ORDER BY sort;
SELECT r.cfrrid, r.company, f.value FROM platform.constructionfunctionright r JOIN construction.constructionfunction f ON r.cfid = f.cfid WHERE f.name = 'constructionInfo' AND f.`key` = 'condArr' ORDER BY f.sort;
