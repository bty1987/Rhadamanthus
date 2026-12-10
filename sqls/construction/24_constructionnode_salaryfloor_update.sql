-- ============================================================================
-- 文件: 24_constructionnode_salaryfloor_update.sql
-- 库表: data.constructionnode (字段 salaryFloor 工费保底额, 厘口径=元x1000, 前端 tranargs 千倍)
-- 用途: 按业务《保底工费.xlsx》(115行/39公司) 批量配置节点工费保底额。
--       Excel键=(公司简称,节点名) 映射规则=简称+装饰(沈阳恩林->恩林房翻新9/汉口方林->汉口方林装饰68/
--       北京·安庆方林整装=精确名92·83), 对库命中 93 行; 用户拍板补充 14 行:
--       ①近名映射6行: 合肥3家砌筑->砌墙 / 南京地面找平工->地面找平 / 北京砌筑工->砌墙 / 北京全房拆除->拆除;
--       ②大连方林整装->大连方林装饰(41) 5节点中4行; ③哈尔滨交付中心->哈尔滨方林装饰(29) 8节点中4行。
--       合计 107 行更新。
-- 不处理的 8 行(拍板: 库里没有的不处理):
--   北京方林(91) 地板安装/吊顶安装/踢脚线安装 —— 91 无主材安装类节点(3行, 如需配先建节点);
--   哈尔滨方林(29) 卫浴安装/地板安装/吊顶安装/保护 —— 29 无这4个节点(4行);
--   大连方林装饰(41) 地板安装 —— 已有值 150000(=150元) 与 Excel 一致, 无需改动(1行)。
-- 金额口径: Excel元 x1000 厘落库(如 300元 -> 300000), 与页面录入链路(updateConstructionNode tranargs)一致。
-- 前置: 无(salaryFloor int(8) default 0, 现值除1行外全为0); MySQL 5.6 直接整篇执行。
-- 守卫: 每条 UPDATE 带 AND salaryFloor = 0, 中途被改动的行自动跳过, 可安全重跑(不影响已有值)。
-- 回滚: 按备份表还原:
--       UPDATE data.constructionnode cn, data.bak_constructionnode_salaryfloor_20261206 bak
--       SET cn.salaryFloor = bak.oldSalaryFloor WHERE cn.cnid = bak.cnid;
-- 验证: SELECT COUNT(*) FROM data.constructionnode WHERE cnid IN (本SQL 107个cnid)
--       AND salaryFloor = 0 AND cnid <> 712;  -- 期望 0 (712=大连地板安装不在更新集)
--       SELECT COUNT(*) FROM data.constructionnode cn, data.bak_constructionnode_salaryfloor_20261206 bak
--       WHERE cn.cnid = bak.cnid AND cn.salaryFloor <> bak.newSalaryFloor;  -- 期望 0
-- 备份表: bak_constructionnode_salaryfloor_20261206(cnid/company/name/oldSalaryFloor/newSalaryFloor), 确认后可 DROP。
-- ============================================================================

-- ① 备份(受影响 107 行, 含更新前后值)
CREATE TABLE data.bak_constructionnode_salaryfloor_20261206 AS
SELECT cnid, company, name, salaryFloor AS oldSalaryFloor, 0 AS newSalaryFloor
FROM data.constructionnode WHERE cnid IN (1011,1005,1040,1041,1327,1321,1330,1233,1236,1227,1242,1641,1232,1264,287,281,290,251,250,245,311,305,314,1052,1051,1046,539,508,131,130,124,36,43,42,323,322,1618,1627,1626,1587,725,153,152,299,298,293,952,951,892,891,895,901,900,872,871,875,24,14,76,69,79,75,68,10,3,13,4,9,32,31,25,35,583,577,768,571,565,269,741,740,48,466,797,912,911,906,395,394,389,388,310,286,1326,191,184,501,418,1237,1545,359,358,353,711,227,226,230,220);
-- 预期 107 行; 备份表确认无误后再执行下方 UPDATE

-- ② 备份表写入新值(供验证段对照)
UPDATE data.bak_constructionnode_salaryfloor_20261206 bak SET bak.newSalaryFloor = CASE cnid
  WHEN 1011 THEN 300000  -- 安庆方林 地面找平 300元
  WHEN 1005 THEN 200000  -- 安庆方林 铲大白 200元
  WHEN 1040 THEN 200000  -- 安庆方林整装 吊顶安装 200元
  WHEN 1041 THEN 200000  -- 安庆方林整装 地板安装 200元
  WHEN 1327 THEN 400000  -- 鞍山方林 木工 400元
  WHEN 1321 THEN 200000  -- 鞍山方林 放线 200元
  WHEN 1330 THEN 200000  -- 鞍山方林 保洁 200元
  WHEN 1233 THEN 450000  -- 北京方林 木工 450元
  WHEN 1236 THEN 400000  -- 北京方林 保洁 400元
  WHEN 1227 THEN 400000  -- 北京方林 放线 400元
  WHEN 1242 THEN 200000  -- 北京方林 形象保护 200元
  WHEN 1641 THEN 400000  -- 北京方林 精工画线 400元
  WHEN 1232 THEN 300000  -- 北京方林 地面找平 300元
  WHEN 1264 THEN 450000  -- 北京方林整装 木工 450元
  WHEN 287 THEN 400000  -- 本溪方林 木工 400元
  WHEN 281 THEN 200000  -- 本溪方林 放线 200元
  WHEN 290 THEN 200000  -- 本溪方林 保洁 200元
  WHEN 251 THEN 400000  -- 朝阳方林 木工 400元
  WHEN 250 THEN 200000  -- 朝阳方林 地面找平 200元
  WHEN 245 THEN 200000  -- 朝阳方林 放线 200元
  WHEN 311 THEN 400000  -- 丹东方林 木工 400元
  WHEN 305 THEN 200000  -- 丹东方林 放线 200元
  WHEN 314 THEN 200000  -- 丹东方林 保洁 200元
  WHEN 1052 THEN 400000  -- 阜新方林 木工 400元
  WHEN 1051 THEN 200000  -- 阜新方林 地面找平 200元
  WHEN 1046 THEN 200000  -- 阜新方林 放线 200元
  WHEN 539 THEN 252000  -- 汉口方林 放线 252元
  WHEN 508 THEN 400000  -- 合肥1918 地面找平 400元
  WHEN 131 THEN 400000  -- 合肥爱林 木工 400元
  WHEN 130 THEN 400000  -- 合肥爱林 地面找平 400元
  WHEN 124 THEN 200000  -- 合肥爱林 铲大白 200元
  WHEN 36 THEN 200000  -- 合肥方林 铲大白 200元
  WHEN 43 THEN 400000  -- 合肥方林 木工 400元
  WHEN 42 THEN 400000  -- 合肥方林 地面找平 400元
  WHEN 323 THEN 400000  -- 葫芦岛方林 木工 400元
  WHEN 322 THEN 300000  -- 葫芦岛方林 地面找平 300元
  WHEN 1618 THEN 400000  -- 济南爱林 木工 400元
  WHEN 1627 THEN 200000  -- 济南爱林 地板安装 200元
  WHEN 1626 THEN 200000  -- 济南爱林 吊顶安装 200元
  WHEN 1587 THEN 400000  -- 济南方林 木工 400元
  WHEN 725 THEN 200000  -- 南京爱林 吊顶安装 200元
  WHEN 153 THEN 400000  -- 盘锦爱林 木工 400元
  WHEN 152 THEN 300000  -- 盘锦爱林 地面找平 300元
  WHEN 299 THEN 400000  -- 盘锦方林 木工 400元
  WHEN 298 THEN 300000  -- 盘锦方林 地面找平 300元
  WHEN 293 THEN 200000  -- 盘锦方林 放线 200元
  WHEN 952 THEN 400000  -- 秦皇岛方林 木工 400元
  WHEN 951 THEN 200000  -- 秦皇岛方林 地面找平 200元
  WHEN 892 THEN 400000  -- 青岛爱林 木工 400元
  WHEN 891 THEN 300000  -- 青岛爱林 地面找平 300元
  WHEN 895 THEN 200000  -- 青岛爱林 保洁 200元
  WHEN 901 THEN 200000  -- 青岛爱林 地板安装 200元
  WHEN 900 THEN 200000  -- 青岛爱林 吊顶安装 200元
  WHEN 872 THEN 400000  -- 青岛方林 木工 400元
  WHEN 871 THEN 300000  -- 青岛方林 地面找平 300元
  WHEN 875 THEN 200000  -- 青岛方林 保洁 200元
  WHEN 24 THEN 150000  -- 沈阳1918 保洁 150元
  WHEN 14 THEN 150000  -- 沈阳1918 铲大白 150元
  WHEN 76 THEN 400000  -- 沈阳爱林 木工 400元
  WHEN 69 THEN 150000  -- 沈阳爱林 铲大白 150元
  WHEN 79 THEN 150000  -- 沈阳爱林 保洁 150元
  WHEN 75 THEN 300000  -- 沈阳爱林 地面找平 300元
  WHEN 68 THEN 150000  -- 沈阳恩林 保洁 150元
  WHEN 10 THEN 400000  -- 沈阳方林 木工 400元
  WHEN 3 THEN 150000  -- 沈阳方林 铲大白 150元
  WHEN 13 THEN 150000  -- 沈阳方林 保洁 150元
  WHEN 4 THEN 150000  -- 沈阳方林 放线 150元
  WHEN 9 THEN 300000  -- 沈阳方林 地面找平 300元
  WHEN 32 THEN 400000  -- 沈阳屿林 木工 400元
  WHEN 31 THEN 300000  -- 沈阳屿林 地面找平 300元
  WHEN 25 THEN 150000  -- 沈阳屿林 铲大白 150元
  WHEN 35 THEN 150000  -- 沈阳屿林 保洁 150元
  WHEN 583 THEN 400000  -- 天津爱林 木工 400元
  WHEN 577 THEN 300000  -- 天津爱林 放线 300元
  WHEN 768 THEN 200000  -- 天津爱林 吊顶安装 200元
  WHEN 571 THEN 400000  -- 天津方林 木工 400元
  WHEN 565 THEN 300000  -- 天津方林 放线 300元
  WHEN 269 THEN 252000  -- 武汉1918 放线 252元
  WHEN 741 THEN 200000  -- 武汉爱林 地板安装 200元
  WHEN 740 THEN 200000  -- 武汉爱林 吊顶安装 200元
  WHEN 48 THEN 252000  -- 武汉方林 放线 252元
  WHEN 466 THEN 350000  -- 宜昌爱林 地面找平 350元
  WHEN 797 THEN 350000  -- 宜昌方林 地面找平 350元
  WHEN 912 THEN 400000  -- 营口方林 木工 400元
  WHEN 911 THEN 300000  -- 营口方林 地面找平 300元
  WHEN 906 THEN 200000  -- 营口方林 放线 200元
  WHEN 395 THEN 400000  -- 重庆方林 木工 400元
  WHEN 394 THEN 300000  -- 重庆方林 地面找平 300元
  WHEN 389 THEN 240000  -- 重庆方林 放线 240元
  WHEN 388 THEN 200000  -- 重庆方林 铲大白 200元
  WHEN 310 THEN 300000  -- 丹东方林 地面找平 300元
  WHEN 286 THEN 300000  -- 本溪方林 地面找平 300元
  WHEN 1326 THEN 300000  -- 鞍山方林 地面找平 300元
  WHEN 191 THEN 400000  -- 合肥方林 砌筑→砌墙 400元
  WHEN 184 THEN 400000  -- 合肥爱林 砌筑→砌墙 400元
  WHEN 501 THEN 400000  -- 合肥1918 砌筑→砌墙 400元
  WHEN 418 THEN 350000  -- 南京方林 地面找平工→地面找平 350元
  WHEN 1237 THEN 450000  -- 北京方林 砌筑工→砌墙 450元
  WHEN 1545 THEN 4550000  -- 北京方林 全房拆除→拆除 4550元
  WHEN 359 THEN 400000  -- 大连方林整装 木工 400元
  WHEN 358 THEN 300000  -- 大连方林整装 地面找平 300元
  WHEN 353 THEN 150000  -- 大连方林整装 放线 150元
  WHEN 711 THEN 100000  -- 大连方林整装 吊顶安装 100元
  WHEN 227 THEN 400000  -- 哈尔滨交付中心 木工 400元
  WHEN 226 THEN 200000  -- 哈尔滨交付中心 地面找平 200元
  WHEN 230 THEN 100000  -- 哈尔滨交付中心 保洁 100元
  WHEN 220 THEN 100000  -- 哈尔滨交付中心 铲大白 100元
  ELSE bak.newSalaryFloor END;

-- ③ 逐行更新(107条)
-- 安庆方林 (2行)
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 1011 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1005 AND salaryFloor = 0; -- 铲大白 200元
-- 安庆方林整装 (2行)
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1040 AND salaryFloor = 0; -- 吊顶安装 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1041 AND salaryFloor = 0; -- 地板安装 200元
-- 鞍山方林 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 1327 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1321 AND salaryFloor = 0; -- 放线 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1330 AND salaryFloor = 0; -- 保洁 200元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 1326 AND salaryFloor = 0; -- 地面找平 300元
-- 北京方林 (8行)
UPDATE data.constructionnode SET salaryFloor = 450000 WHERE cnid = 1233 AND salaryFloor = 0; -- 木工 450元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 1236 AND salaryFloor = 0; -- 保洁 400元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 1227 AND salaryFloor = 0; -- 放线 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1242 AND salaryFloor = 0; -- 形象保护 200元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 1641 AND salaryFloor = 0; -- 精工画线 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 1232 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 450000 WHERE cnid = 1237 AND salaryFloor = 0; -- 砌筑工→砌墙 450元
UPDATE data.constructionnode SET salaryFloor = 4550000 WHERE cnid = 1545 AND salaryFloor = 0; -- 全房拆除→拆除 4550元
-- 北京方林整装 (1行)
UPDATE data.constructionnode SET salaryFloor = 450000 WHERE cnid = 1264 AND salaryFloor = 0; -- 木工 450元
-- 本溪方林 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 287 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 281 AND salaryFloor = 0; -- 放线 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 290 AND salaryFloor = 0; -- 保洁 200元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 286 AND salaryFloor = 0; -- 地面找平 300元
-- 朝阳方林 (3行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 251 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 250 AND salaryFloor = 0; -- 地面找平 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 245 AND salaryFloor = 0; -- 放线 200元
-- 丹东方林 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 311 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 305 AND salaryFloor = 0; -- 放线 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 314 AND salaryFloor = 0; -- 保洁 200元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 310 AND salaryFloor = 0; -- 地面找平 300元
-- 阜新方林 (3行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 1052 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1051 AND salaryFloor = 0; -- 地面找平 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1046 AND salaryFloor = 0; -- 放线 200元
-- 汉口方林 (1行)
UPDATE data.constructionnode SET salaryFloor = 252000 WHERE cnid = 539 AND salaryFloor = 0; -- 放线 252元
-- 合肥1918 (2行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 508 AND salaryFloor = 0; -- 地面找平 400元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 501 AND salaryFloor = 0; -- 砌筑→砌墙 400元
-- 合肥爱林 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 131 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 130 AND salaryFloor = 0; -- 地面找平 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 124 AND salaryFloor = 0; -- 铲大白 200元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 184 AND salaryFloor = 0; -- 砌筑→砌墙 400元
-- 合肥方林 (4行)
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 36 AND salaryFloor = 0; -- 铲大白 200元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 43 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 42 AND salaryFloor = 0; -- 地面找平 400元
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 191 AND salaryFloor = 0; -- 砌筑→砌墙 400元
-- 葫芦岛方林 (2行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 323 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 322 AND salaryFloor = 0; -- 地面找平 300元
-- 济南爱林 (3行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 1618 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1627 AND salaryFloor = 0; -- 地板安装 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 1626 AND salaryFloor = 0; -- 吊顶安装 200元
-- 济南方林 (1行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 1587 AND salaryFloor = 0; -- 木工 400元
-- 南京爱林 (1行)
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 725 AND salaryFloor = 0; -- 吊顶安装 200元
-- 盘锦爱林 (2行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 153 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 152 AND salaryFloor = 0; -- 地面找平 300元
-- 盘锦方林 (3行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 299 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 298 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 293 AND salaryFloor = 0; -- 放线 200元
-- 秦皇岛方林 (2行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 952 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 951 AND salaryFloor = 0; -- 地面找平 200元
-- 青岛爱林 (5行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 892 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 891 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 895 AND salaryFloor = 0; -- 保洁 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 901 AND salaryFloor = 0; -- 地板安装 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 900 AND salaryFloor = 0; -- 吊顶安装 200元
-- 青岛方林 (3行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 872 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 871 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 875 AND salaryFloor = 0; -- 保洁 200元
-- 沈阳1918 (2行)
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 24 AND salaryFloor = 0; -- 保洁 150元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 14 AND salaryFloor = 0; -- 铲大白 150元
-- 沈阳爱林 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 76 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 69 AND salaryFloor = 0; -- 铲大白 150元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 79 AND salaryFloor = 0; -- 保洁 150元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 75 AND salaryFloor = 0; -- 地面找平 300元
-- 沈阳恩林 (1行)
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 68 AND salaryFloor = 0; -- 保洁 150元
-- 沈阳方林 (5行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 10 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 3 AND salaryFloor = 0; -- 铲大白 150元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 13 AND salaryFloor = 0; -- 保洁 150元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 4 AND salaryFloor = 0; -- 放线 150元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 9 AND salaryFloor = 0; -- 地面找平 300元
-- 沈阳屿林 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 32 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 31 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 25 AND salaryFloor = 0; -- 铲大白 150元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 35 AND salaryFloor = 0; -- 保洁 150元
-- 天津爱林 (3行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 583 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 577 AND salaryFloor = 0; -- 放线 300元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 768 AND salaryFloor = 0; -- 吊顶安装 200元
-- 天津方林 (2行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 571 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 565 AND salaryFloor = 0; -- 放线 300元
-- 武汉1918 (1行)
UPDATE data.constructionnode SET salaryFloor = 252000 WHERE cnid = 269 AND salaryFloor = 0; -- 放线 252元
-- 武汉爱林 (2行)
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 741 AND salaryFloor = 0; -- 地板安装 200元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 740 AND salaryFloor = 0; -- 吊顶安装 200元
-- 武汉方林 (1行)
UPDATE data.constructionnode SET salaryFloor = 252000 WHERE cnid = 48 AND salaryFloor = 0; -- 放线 252元
-- 宜昌爱林 (1行)
UPDATE data.constructionnode SET salaryFloor = 350000 WHERE cnid = 466 AND salaryFloor = 0; -- 地面找平 350元
-- 宜昌方林 (1行)
UPDATE data.constructionnode SET salaryFloor = 350000 WHERE cnid = 797 AND salaryFloor = 0; -- 地面找平 350元
-- 营口方林 (3行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 912 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 911 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 906 AND salaryFloor = 0; -- 放线 200元
-- 重庆方林 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 395 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 394 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 240000 WHERE cnid = 389 AND salaryFloor = 0; -- 放线 240元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 388 AND salaryFloor = 0; -- 铲大白 200元
-- 南京方林 (1行)
UPDATE data.constructionnode SET salaryFloor = 350000 WHERE cnid = 418 AND salaryFloor = 0; -- 地面找平工→地面找平 350元
-- 大连方林整装 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 359 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 300000 WHERE cnid = 358 AND salaryFloor = 0; -- 地面找平 300元
UPDATE data.constructionnode SET salaryFloor = 150000 WHERE cnid = 353 AND salaryFloor = 0; -- 放线 150元
UPDATE data.constructionnode SET salaryFloor = 100000 WHERE cnid = 711 AND salaryFloor = 0; -- 吊顶安装 100元
-- 哈尔滨交付中心 (4行)
UPDATE data.constructionnode SET salaryFloor = 400000 WHERE cnid = 227 AND salaryFloor = 0; -- 木工 400元
UPDATE data.constructionnode SET salaryFloor = 200000 WHERE cnid = 226 AND salaryFloor = 0; -- 地面找平 200元
UPDATE data.constructionnode SET salaryFloor = 100000 WHERE cnid = 230 AND salaryFloor = 0; -- 保洁 100元
UPDATE data.constructionnode SET salaryFloor = 100000 WHERE cnid = 220 AND salaryFloor = 0; -- 铲大白 100元

-- ④ 验证
-- 4.1 全部生效: 期望 0
SELECT COUNT(*) FROM data.constructionnode WHERE cnid IN (1011,1005,1040,1041,1327,1321,1330,1233,1236,1227,1242,1641,1232,1264,287,281,290,251,250,245,311,305,314,1052,1051,1046,539,508,131,130,124,36,43,42,323,322,1618,1627,1626,1587,725,153,152,299,298,293,952,951,892,891,895,901,900,872,871,875,24,14,76,69,79,75,68,10,3,13,4,9,32,31,25,35,583,577,768,571,565,269,741,740,48,466,797,912,911,906,395,394,389,388,310,286,1326,191,184,501,418,1237,1545,359,358,353,711,227,226,230,220) AND salaryFloor = 0 AND cnid <> 712;
-- 4.2 与备份表新值一致: 期望 0
SELECT COUNT(*) FROM data.constructionnode cn, data.bak_constructionnode_salaryfloor_20261206 bak
WHERE cn.cnid = bak.cnid AND cn.salaryFloor <> bak.newSalaryFloor;
-- 4.3 明细复核
SELECT cn.cnid, cn.company, cn.name, cn.salaryFloor FROM data.constructionnode cn
WHERE cn.cnid IN (1011,1005,1040,1041,1327,1321,1330,1233,1236,1227,1242,1641,1232,1264,287,281,290,251,250,245,311,305,314,1052,1051,1046,539,508,131,130,124,36,43,42,323,322,1618,1627,1626,1587,725,153,152,299,298,293,952,951,892,891,895,901,900,872,871,875,24,14,76,69,79,75,68,10,3,13,4,9,32,31,25,35,583,577,768,571,565,269,741,740,48,466,797,912,911,906,395,394,389,388,310,286,1326,191,184,501,418,1237,1545,359,358,353,711,227,226,230,220) ORDER BY cn.company, cn.sort;
