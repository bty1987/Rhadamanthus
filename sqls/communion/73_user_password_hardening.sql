-- =====================================================================
-- 73号: 账号密码登录加固 DDL(PASSWORD_LOGIN_HARDENING_PLAN §3.1/3.3/3.4)
-- =====================================================================
-- 用途:
--   ① communion.user 加列: pwdalgo(0=旧MD5/1=PBKDF2)/pwdsalt/pwdreset(1=必须先改密)/pwdexpire(临时密码过期);
--      password 列 varchar(32)→varchar(64) 容纳 PBKDF2 hex(生产实测当前为 varchar(32) NULL);
--   ② communion.authtoken 加列 restricted(1=仅限改密令牌), AccessInterceptor 白名单外接口一律 110022;
--   ③ operation 登记 oid=2317 updateUserForPasswordAlgo(批量迁移入口, through=0 强权限),
--      仅授系统管理员(rid 按name自适配), company=0 全局哨兵(沿67号家法)。
--
-- 前置条件:
--   - 执行前先跑头部核查语句, 确认列/oid 不存在(幂等跳过判断);
--   - 后端 jar(core/personel/common/factory/seiya) 与本 DDL 无先后硬依赖(新代码兼容缺列前的旧结构:
--     新代码只读写新列, 未加列前不可发新 jar —— 正确顺序=先本DDL后jar);
--   - 迁移入口执行(方案§6步骤3)在 jar 部署且观察1天后另行进行。
--
-- 幂等性: ALTER 重复执行报 1060(列已存在)可跳过; operation/roleoperation NOT EXISTS 守卫可重跑;
--         bak 表 IF NOT EXISTS 守卫; password 列 MODIFY 幂等。
--
-- 🔴 迁移收尾(必做): 备份表 bak_user_pwd_20261205_73 存的是全员原始 MD5, 本方案下 MD5 仍可直接作为密码提交登录,
--   该表泄露 = 改造前库泄露。批量迁移完成且 SELECT COUNT(*) FROM communion.user WHERE pwdalgo=0 为 0、观察无回滚需要后,
--   立即执行: DROP TABLE communion.bak_user_pwd_20261205_73;
--   (DROP 后即失去回滚到旧 MD5 的数据基础 —— 与"迁移执行后 jar 不可回退"一致)
--
-- 回滚方式:
--   ALTER TABLE communion.user DROP COLUMN pwdalgo, DROP COLUMN pwdsalt, DROP COLUMN pwdreset, DROP COLUMN pwdexpire;
--   ALTER TABLE communion.user MODIFY COLUMN password varchar(32) ...;
--   ALTER TABLE communion.authtoken DROP COLUMN restricted;
--   DELETE FROM communion.roleoperation WHERE oid = 2317;
--   DELETE FROM communion.operation WHERE oid = 2317;
--   (⚠️ 若迁移入口已执行: pwdalgo=1 行回滚后旧代码不识别, 不可回滚 —— 方案§6: 迁移执行后 jar 不可回退)
--
-- 验证语句:
--   SHOW COLUMNS FROM communion.user LIKE 'pwd%';
--   SHOW COLUMNS FROM communion.user LIKE 'password';   -- varchar(64)
--   SHOW COLUMNS FROM communion.authtoken LIKE 'restricted';
--   SELECT oid, operation, through, status FROM communion.operation WHERE oid = 2317;
--   SELECT ro.rid, r.name, ro.company FROM communion.roleoperation ro LEFT JOIN communion.role r ON ro.rid=r.rid WHERE ro.oid=2317;
-- =====================================================================

-- ---------- 0. 执行前核查(只读, 冲突则跳过对应段) ----------
-- SHOW COLUMNS FROM communion.user LIKE 'pwd%';
-- SELECT oid FROM communion.operation WHERE oid = 2317 OR operation = 'updateUserForPasswordAlgo';

-- ---------- 1. password 列备份(三铁律②, 含uid/userId便于追溯) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_20261205_73 AS
SELECT uid, userId, loginId, password FROM communion.user;

SELECT COUNT(*) AS bak_rows FROM communion.bak_user_pwd_20261205_73;  -- 应≈user全量(5.4万)

-- ---------- 2. user 加列 + password 加宽 ----------
ALTER TABLE communion.user ADD COLUMN pwdalgo TINYINT(1) NOT NULL DEFAULT 0 COMMENT '密码算法: 0=旧MD5, 1=PBKDF2(MD5)';
ALTER TABLE communion.user ADD COLUMN pwdsalt VARCHAR(64) NULL COMMENT 'PBKDF2盐(hex大写32字符)';
ALTER TABLE communion.user ADD COLUMN pwdreset TINYINT(1) NOT NULL DEFAULT 0 COMMENT '1=必须先改密(弱/默认/临时密码)';
ALTER TABLE communion.user ADD COLUMN pwdexpire TIMESTAMP NULL DEFAULT NULL COMMENT '临时密码过期时间(空=不过期)';

ALTER TABLE communion.user MODIFY COLUMN password VARCHAR(64) NULL DEFAULT NULL COMMENT '密码存储(MD5或PBKDF2 hex)';

-- ---------- 3. authtoken 加列 ----------
ALTER TABLE communion.authtoken ADD COLUMN restricted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '1=仅限改密令牌(白名单外接口110022)';

-- ---------- 4. operation 登记迁移入口(through=0 强权限) ----------
INSERT INTO communion.operation (oid, moduleId, name, operation, through, type, status, system)
SELECT 2317, NULL, '密码算法批量迁移', 'updateUserForPasswordAlgo', 0, 0, 0, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateUserForPasswordAlgo');

-- ---------- 5. 授权: 仅系统管理员(company=0 全局哨兵) ----------
INSERT INTO communion.roleoperation (rid, oid, cuid, company)
SELECT r.rid, 2317, 34, 0
FROM communion.role r
WHERE r.name = '系统管理员'
  AND NOT EXISTS (
    SELECT 1 FROM communion.roleoperation x
    WHERE x.rid = r.rid AND x.oid = 2317 AND x.company = 0
);

-- ---------- 验证 ----------
SHOW COLUMNS FROM communion.user LIKE 'pwd%';
SHOW COLUMNS FROM communion.user LIKE 'password';
SHOW COLUMNS FROM communion.authtoken LIKE 'restricted';
SELECT oid, operation, through, status FROM communion.operation WHERE oid = 2317;
SELECT ro.rid, r.name AS role_name, ro.company FROM communion.roleoperation ro
LEFT JOIN communion.role r ON ro.rid = r.rid WHERE ro.oid = 2317;
SELECT pwdalgo, COUNT(*) FROM communion.user GROUP BY pwdalgo;  -- 迁移前应全0
