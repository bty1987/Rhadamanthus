-- =====================================================================
-- 65号: 菜单"共享项"改名"项目库" + 新增"规格库"菜单(quotationformat分页页)
-- =====================================================================
-- 用途:
--   1. communion.module mid=725(共享项, /views/quotation/quotationCtem.html) 名称/别名改为"项目库";
--   2. 新增 L3 菜单"规格库"(father=36 报价, url=/views/quotation/quotationFormat.html, order=9,
--      与 mid=59 报价项-预算 order=9 重复, 同层已有 order 6/7 重复先例, 仅影响排序不冲突);
--      页面为 quotationFormat 双模式改造的独立模式, 走 pageQuotationFormat 分页接口(jar data-8.3.031 eaa9cfbcd);
--   3. rolemodule 授权: 规格库菜单授权 = 复制 mid=725 当前授权行全量(rid/company/link/access 对齐,
--      即能看到"项目库"的角色同步看到"规格库"); mid=725 实测 499 行(6 角色×公司), 授权含重复行属历史现状,
--      本脚本 NOT EXISTS(rid,mid,company) 守卫不再制造新重复;
--   4. 层级铁律核验: father=36(level=2)→新行 level=3, 层级=父+1 成立; 引用 725 的角色必已持有祖先 36,
--      无需补祖先授权。
--
-- 前置条件:
--   - 生产 communion.module 中 mid=725 存在且 name='共享项'(如已改名则段1幂等跳过);
--   - 后端 pageQuotationFormat 接口已部署(data-8.3.031, 737179B), 前端 quotationFormat.html/js 已更新,
--     且 js/api/quotation.js 已含 pageQuotationFormat 条目;
--   - 接口 pageQuotationFormat.do 未登记 operation = 放行, 无需配 roleoperation。
--
-- 幂等性: 段1 WHERE name='共享项' 守卫; 段2 NOT EXISTS(url+father) 守卫; 段3 NOT EXISTS(rid,mid,company) 守卫, 可重跑。
--
-- 回滚方式:
--   SET @mid = (SELECT mid FROM communion.module WHERE url='/views/quotation/quotationFormat.html' AND fatherModuleId=36 LIMIT 1);
--   DELETE FROM communion.rolemodule WHERE mid = @mid;
--   DELETE FROM communion.module WHERE mid = @mid;
--   UPDATE communion.module SET name='共享项', alias='共享项' WHERE mid=725;
--
-- 验证语句:
--   SELECT mid,name,url,level,`order` FROM communion.module WHERE fatherModuleId=36 ORDER BY `order`;  -- 725=项目库, 新行=规格库
--   SELECT COUNT(*) FROM communion.rolemodule WHERE mid=(SELECT mid FROM communion.module WHERE name='规格库' AND fatherModuleId=36);  -- 应=725授权行数
-- =====================================================================

-- ---------- 段1: 共享项 → 项目库 ----------
UPDATE communion.module SET name = '项目库', alias = '项目库' WHERE mid = 725 AND name = '共享项';

-- ---------- 段2: 新增"规格库"菜单 ----------
INSERT INTO communion.module (fatherModuleId, name, alias, module, icon, url, level, system, `order`, helpKey)
SELECT 36, '规格库', '规格库', NULL, NULL, '/views/quotation/quotationFormat.html', 3, 1, 9, NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM communion.module
    WHERE fatherModuleId = 36 AND url = '/views/quotation/quotationFormat.html'
);

SET @format_mid = (SELECT mid FROM communion.module WHERE fatherModuleId = 36 AND url = '/views/quotation/quotationFormat.html' LIMIT 1);

-- ---------- 段3: 授权复制(mid=725 全量授权行 → 规格库) ----------
INSERT INTO communion.rolemodule (rid, mid, link, access, cuid, company)
SELECT rm.rid, @format_mid, rm.link, rm.access, 0, rm.company
FROM communion.rolemodule rm
WHERE rm.mid = 725
  AND NOT EXISTS (
    SELECT 1 FROM communion.rolemodule x
    WHERE x.rid = rm.rid AND x.mid = @format_mid AND x.company <=> rm.company
);

-- ---------- 验证 ----------
SELECT m.mid, m.name, m.url, m.level, m.`order` FROM communion.module m WHERE m.fatherModuleId = 36 ORDER BY m.`order`, m.mid;
SELECT COUNT(*) AS granted FROM communion.rolemodule WHERE mid = @format_mid;
