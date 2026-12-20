-- ============================================================
-- 用途: 人资招聘模块闭环改造——状态机扩展(新增待面试/待复试/待入职/已淘汰)+审计字段(登记时间/登记人)+应聘公司/岗位+流转类型
-- 执行前置条件: 无依赖, 可独立执行; fanglin-personel-8.3.032.jar(281,642B+)需与本DDL同窗部署(后端读写新列)
-- 回滚方式: ALTER TABLE communion.recruitment DROP COLUMN createTime, DROP COLUMN createUser, DROP COLUMN companyId, DROP COLUMN duty;
--           ALTER TABLE communion.recruitmentoperation DROP COLUMN type;
--           DELETE FROM communion.constant WHERE module='personel' AND clazz='recruitment' AND type='status' AND `key` IN ('3','4','5','6');
-- 验证语句: SHOW COLUMNS FROM communion.recruitment LIKE 'createTime';
--           SELECT `key`, value FROM communion.constant WHERE clazz='recruitment' AND type='status' ORDER BY CAST(`key` AS SIGNED);  -- 应含0~6共7行
-- ============================================================

-- 1. 候选人表: 审计字段 + 应聘公司/岗位(存量23行createTime保持NULL, 前端显示'-'即可)
ALTER TABLE communion.recruitment ADD COLUMN createTime timestamp NULL COMMENT '登记时间';
ALTER TABLE communion.recruitment ADD COLUMN createUser varchar(20) NULL COMMENT '登记人';
ALTER TABLE communion.recruitment ADD COLUMN companyId int NULL COMMENT '应聘公司(cid)';
ALTER TABLE communion.recruitment ADD COLUMN duty varchar(64) NULL COMMENT '应聘岗位';

-- 2. 经历表: 类型区分(0工作经历[存量默认]/1面试记录/2流转备注)
ALTER TABLE communion.recruitmentoperation ADD COLUMN type tinyint NULL DEFAULT 0 COMMENT '类型:0工作经历/1面试记录/2流转备注';

-- 3. 状态字典扩展(保号: 0初始/1入职/2作废语义不变, 新增3~6; 前端constant数据源自动生效)
INSERT INTO communion.constant (module, clazz, type, `key`, value, status)
SELECT 'personel', 'recruitment', 'status', '3', '待面试', 0
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module = 'personel' AND clazz = 'recruitment' AND type = 'status' AND `key` = '3');

INSERT INTO communion.constant (module, clazz, type, `key`, value, status)
SELECT 'personel', 'recruitment', 'status', '4', '待复试', 0
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module = 'personel' AND clazz = 'recruitment' AND type = 'status' AND `key` = '4');

INSERT INTO communion.constant (module, clazz, type, `key`, value, status)
SELECT 'personel', 'recruitment', 'status', '5', '待入职', 0
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module = 'personel' AND clazz = 'recruitment' AND type = 'status' AND `key` = '5');

INSERT INTO communion.constant (module, clazz, type, `key`, value, status)
SELECT 'personel', 'recruitment', 'status', '6', '已淘汰', 0
WHERE NOT EXISTS (SELECT 1 FROM communion.constant WHERE module = 'personel' AND clazz = 'recruitment' AND type = 'status' AND `key` = '6');
