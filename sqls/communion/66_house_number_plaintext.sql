-- =====================================================================
-- 66号: 楼号明文查询口——查询记录表 + operation 登记
-- =====================================================================
-- 用途:
--   communion.house.housenumber(楼号, 六字段强约束之一)治理三件:
--     ① 展示面维持现状(HousePO.ptv decrypt 明文直出, 业务列表地址刚需不受影响);
--     ② 新增受控明文查询口 queryHouseForNumber(communion HouseAction,
--        入参 house.hid + orderId 可空, decrypt 三层回退, 每次查询落
--        communion.housenumberrecord 留痕: hid/orderId/查询人/时间/company);
--     ③ operation 登记 oid=2311 through=0(强权限: 角色×oid×company 三键, AccessInterceptor 拦截,
--        未配权调用报'无操作权限')——授权由权限页/配权 SQL 按需逐角色授予, 本脚本不批量配权
--        (沿 59 号教训: 避免默认爆量授权)。
--
-- 前置条件:
--   - 后端 jar: communion-8.3.032(查询口三层+记录 PO/DAO);
--   - 前端: 需要查询入口的页面由页面方按需接入(api.data.js 已含条目);
--   - DDL 重复执行报 1050/1060=已存在, 跳过即可。
--
-- 幂等性: 建表 CREATE TABLE 无 IF NOT EXISTS(MySQL5.6); operation INSERT NOT EXISTS 守卫可重跑。
--
-- 授权(按需执行, 不在本脚本): 参照既有 roleoperation 家法
--   INSERT INTO communion.roleoperation (rid, oid, company, ...)
--   SELECT <rid>, 2311, <company> ...  -- 逐角色×公司拍板后执行
--
-- 回滚方式:
--   DROP TABLE communion.housenumberrecord;
--   DELETE FROM communion.operation WHERE oid = 2311;
--   (已配的 roleoperation 行同步清理: DELETE ... WHERE oid = 2311)
--
-- 验证语句:
--   SHOW COLUMNS FROM communion.housenumberrecord;
--   SELECT oid, operation, through FROM communion.operation WHERE oid = 2311;  -- 2311/queryHouseForNumber/0
--   SELECT COUNT(*) FROM communion.housenumberrecord;  -- 上线后随查询增长
-- =====================================================================

-- ---------- 段1: 查询记录表 ----------
CREATE TABLE communion.housenumberrecord (
    hnrid INT(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
    hid INT(11) NOT NULL COMMENT '房源(house.hid)',
    orderId VARCHAR(30) NULL COMMENT '查询上下文装修单号(可空)',
    type TINYINT(1) NOT NULL DEFAULT 0 COMMENT '0=查询',
    operaterUid INT(11) NOT NULL COMMENT '查询人uid',
    operateTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '查询时间',
    company INT(11) NOT NULL DEFAULT 0 COMMENT '查询人公司',
    PRIMARY KEY (hnrid),
    KEY idx_hid (hid),
    KEY idx_operaterUid (operaterUid),
    KEY idx_orderId (orderId)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT = '楼号明文查询记录';

-- ---------- 段2: operation 登记(through=0 强权限) ----------
INSERT INTO communion.operation (oid, moduleId, name, operation, through, type, status, system)
SELECT 2311, NULL, '楼号明文查询', 'queryHouseForNumber', 0, 0, 0, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryHouseForNumber');

-- ---------- 验证 ----------
SHOW COLUMNS FROM communion.housenumberrecord;
SELECT oid, operation, through, status FROM communion.operation WHERE oid = 2311;
