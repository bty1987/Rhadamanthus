-- ==========================================================================================
-- 63号: 工号串号修正(FL-54748 等 A类7组 + B/C/D/E类) —— ERP 侧
-- ==========================================================================================
-- 用途:
--   10-29 fl-user 新建员工回调 ERP 新增时改写了已存在的工人账号, 造成员工/工人同号(串号)。
--   本脚本按"数据少的一方换号"口径重排 ERP 工号, 并把 ERP 侧【存工号字符串】的数据同步更新;
--   【数字主键】(uId)关联的数据不动, 派工/经历做归属修正迁移。
--   分类: A类=ERP账号被覆盖7组 / E类=陆泽进 company 残留
--   (B/C/D类与新系统 fl-user/fl-pm/fl-sync 侧的换号 SQL 已拍板移出本脚本, 2026-11-28, 另行安排)
--
-- 涉及库:
--   ERP 生产  mysql-erp-prod : communion, construction           → 段0~段4, 段6, 段7
--
-- 执行前置条件:
--   ① 前置业务确认完成(工人通知/台账、5员工改手机号登录已通知、62808与62823头像密码是否清空)
--   ② 非工作时间窗口; 暂停白宗平/刘学君/冯全/王咨贺/吕友平 5 人的派单(派单会按工号写ERP)
--   ③ 发号方式二选一:
--      - 走本脚本段2/段4.1 手工发号(推荐, 动态取 GREATEST(MAX序号,计数器)+1, 不依赖计数器准确)
--      - 走 ERP 后台新增发号 → 跳过段2/段4.1, 新工号自行记录备查
--
-- 只读库实测结论(2026-11-28, rr 只读副本):
--   - 发号计数 communion.counting(date='single',type=6,company=0,count=55515) 与 user 表
--     MAX序号(55515)同步, 尾段 55505→55515 连续无空洞; multicompany=0 全局单序列;
--     FL-55516~55525 空闲; user.userId 有 UNIQUE 索引(重号物理拦截, 不可能再静默串号)
--   - communion.userprefer 7 个号 0 行残留(无界面偏好需要迁移, 段0.4 预检保留防执行日新增)
--   - 13 条派工(crid)/7 条经历(upid) 锚点与方案一致; 员工手机号无 loginId 冲突; 62809 userinfo 模板在
--   - ⚠️ 员工账号 company 实况: 62808=50 / 62810=66 / 62812=66 / 62819=75 / 62821=75 /
--     62822=75 / 62823=49(本脚本不改员工 company, 仅工人恢复段显式 SET company=73, 不冲突)
--
-- 更新/不更新口径(ERP 侧):
--   改: communion.user.userId+oldUserId(换号方账号本身)
--   不改(数字主键): 派工外全部业务表; 例: salary.workersalary.wuid(0行, 迁派工后按 uId 结算自动正确),
--       finance.assistant.userId(实存数字uId, 命名陷阱), communion.userprefer(实测0行)
--   归属修正(改值不改号): construction.constructer.wuid / communion.userexperience.uid 迁到工人新uid
--   🔴 本脚本不动新系统: ERP 手工 INSERT/UPDATE 不经过应用层不会自动推 fl-user,
--      fl-user/fl-pm/fl-sync 侧工号字段(usr_staff.code 等)的同步修正须另行安排, 保持两库一致
--
-- 回滚方式: 段7(REPLACE INTO 备份表 + 删新建账号 + 计数器还原)
-- 验证语句: 段6
-- 遗留风险(不在本脚本范围): 防复发 —— seiya syncUser "code命中即改写"机制仍在
--   (A20260324ServiceImpl:647), fl-user 与 ERP 计数不同步时会再串号, 须另行确认发号同步机制
-- ==========================================================================================


-- ==========================================================================================
-- 段0 备份与预检 (ERP: communion + construction)
-- ==========================================================================================
-- 0.1 备份(重跑场景先 DROP)
DROP TABLE IF EXISTS communion.bak_20261128_codefix_user;
CREATE TABLE communion.bak_20261128_codefix_user
  AS SELECT * FROM communion.user WHERE uid IN (62806,62808,62810,62812,62819,62821,62822,62823);

DROP TABLE IF EXISTS communion.bak_20261128_codefix_userinfo;
CREATE TABLE communion.bak_20261128_codefix_userinfo
  AS SELECT * FROM communion.userinfo WHERE uid IN (62806,62808,62810,62812,62819,62821,62822,62823);

DROP TABLE IF EXISTS communion.bak_20261128_codefix_userexp;
CREATE TABLE communion.bak_20261128_codefix_userexp
  AS SELECT * FROM communion.userexperience WHERE uid IN (62808,62810,62812,62819,62821,62822,62823);

DROP TABLE IF EXISTS construction.bak_20261128_codefix_constructer;
CREATE TABLE construction.bak_20261128_codefix_constructer
  AS SELECT * FROM construction.constructer WHERE wuid IN (62808,62810,62812,62819,62821,62822,62823);

DROP TABLE IF EXISTS communion.bak_20261128_codefix_counting;
CREATE TABLE communion.bak_20261128_codefix_counting
  AS SELECT * FROM communion.counting WHERE type=6 AND `date`='single' AND company=0;

DROP TABLE IF EXISTS communion.bak_20261128_codefix_userprefer;
CREATE TABLE communion.bak_20261128_codefix_userprefer
  AS SELECT * FROM communion.userprefer
  WHERE userId IN ('FL-54748','FL-54750','FL-54751','FL-54756','FL-54758','FL-54759','FL-54760');

-- 0.2 预检1: 员工手机号没有被其他账号用作 loginId(预期 0 行, 有行则中止排查)
SELECT uid, userId, userName, loginId FROM communion.user
WHERE loginId IN ('13679219917','13212878801','18622912132','18384297168','13541778871','19150099607','13940347446');

-- 0.3 预检2: 执行当天的派工(与下列基线对比, 多出来的 crid 并入段3, 少掉的从段3剔除)
--   基线: 62808=1882911,1895876,1914797 | 62810=1883666,1893595 | 62812=1884580,1890299,1901849
--         62819=1906540 | 62822=1883675,1898966,1899388 | 62823=1884141 | 62821 无
SELECT crid, wuid, orderId, createTime, status FROM construction.constructer
WHERE wuid IN (62810,62812,62819,62821,62822) ORDER BY wuid, crid;

-- 0.4 预检3: userprefer 残留(2026-11-28 实测 0 行; 若执行日有行, 老号随号归属, 无需处理)
SELECT userId, module, page, pkey, company FROM communion.userprefer
WHERE userId IN ('FL-54748','FL-54750','FL-54751','FL-54756','FL-54758','FL-54759','FL-54760');

-- 0.5 预检4: 计数器与 MAX 序号关系(两者取大作为发号起点, 供段2/段4动态发号)
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) AS max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` FROM communion.counting WHERE type=6 AND `date`='single' AND company=0;


-- ==========================================================================================
-- 段1 ERP: 5 组在职双方, 原 uid 的 loginId 改回员工本人手机号(腾出工人手机号) + 人事扩展信息
-- 断言: 每条 UPDATE 影响行数=1, 否则 ROLLBACK 排查
-- 员工工号/业务数据全不变, 仅 ERP 登录名换成本人手机号(需提前通知, 前置①)
-- ==========================================================================================
START TRANSACTION;
UPDATE communion.user SET loginId='13212878801' WHERE uid=62810 AND userName='隋俊文' AND loginId='15091709265';
UPDATE communion.user SET loginId='18622912132' WHERE uid=62812 AND userName='王旭琳' AND loginId='15144191972';
UPDATE communion.user SET loginId='18384297168' WHERE uid=62819 AND userName='李婷'   AND loginId='18744543387';
UPDATE communion.user SET loginId='13541778871' WHERE uid=62821 AND userName='张燕'   AND loginId='17128044888';
UPDATE communion.user SET loginId='19150099607' WHERE uid=62822 AND userName='梁辰'   AND loginId='19279476455';

UPDATE communion.userinfo SET hireTime='2026-10-29 14:45:18', tranTime=NULL             WHERE uid=62810;
UPDATE communion.userinfo SET hireTime='2026-10-29 15:22:05', tranTime=NULL             WHERE uid=62812;
UPDATE communion.userinfo SET hireTime='2026-10-29 16:49:02', tranTime=NULL, gender=2   WHERE uid=62819;
UPDATE communion.userinfo SET hireTime='2026-10-29 16:53:21', tranTime=NULL, gender=2   WHERE uid=62821;
UPDATE communion.userinfo SET hireTime='2026-10-29 17:01:06', tranTime=NULL             WHERE uid=62822;
COMMIT;


-- ==========================================================================================
-- 段2 ERP: 给 5 名在职工人新建账号(动态发号, 计数器同步)
--   发号 = GREATEST(全表MAX序号, 计数器) + 1, 同时把 counting 顶到该值, 双保险防撞号
--   userinfo 以同批工人 62809 为模板, 只替换 uid / 入职时间 / 备注
--   📌 每块末尾 SELECT 产出的 @code_Wx / @uid_Wx 必须记录(uid 供段3引用, 新工号备查)
-- ==========================================================================================

-- W1 白宗平 (原uid 62810, 油工, 西安方林油工组)
START TRANSACTION;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) INTO @max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` INTO @cnt FROM communion.counting WHERE type=6 AND `date`='single' AND company=0 FOR UPDATE;
SET @next_no := GREATEST(IFNULL(@max_no,0), IFNULL(@cnt,0)) + 1;
SET @code_W1 := CONCAT('FL-', LPAD(@next_no, 5, '0'));

INSERT INTO communion.user (userId, oldUserId, type, roleId, deptId, company, loginId, userName, pinyin, currentName,
  did, gender, identity, phone, status, isLogin, extranet, freedom, isUpdate, authStatus)
VALUES (@code_W1, 'FL-54750', 0, 82, 3680, 73, '15091709265', '白宗平', 'baizongping', '白宗平',
  36, '男', '610324197207251011', '15091709265', 0, 0, 28, 0, 2, 0);
SET @uid_W1 := LAST_INSERT_ID();

INSERT INTO communion.userinfo
  (uid, ranks, form, employWay, recommendMan, jobYears, employType, entryTime, hireTime, fireTime, tranTime,
   boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
   education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
   hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
   bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
   isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
   formTime, insuranceType, publicNum, palary, comment)
SELECT @uid_W1, ranks, form, employWay, recommendMan, jobYears, employType, entryTime,
       '2026-10-29 09:08:45', NULL, NULL,
       boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
       education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
       hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
       bank, bankCardNum, qq, wechat, email, level, 1, height, weight, nation, hobby, isCarID, isPassID,
       isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
       formTime, insuranceType, publicNum, palary, '原工号 FL-54750 被覆盖, 重建(63号)'
FROM communion.userinfo WHERE uid = 62809;

INSERT INTO communion.counting (`date`, type, company, `count`) VALUES ('single', 6, 0, @next_no)
  ON DUPLICATE KEY UPDATE `count` = @next_no;
SELECT @code_W1 AS new_code_W1, @uid_W1 AS new_uid_W1;   -- 📌 记录
COMMIT;

-- W2 刘学君 (原uid 62812, 油工, 青岛方林油工组)
START TRANSACTION;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) INTO @max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` INTO @cnt FROM communion.counting WHERE type=6 AND `date`='single' AND company=0 FOR UPDATE;
SET @next_no := GREATEST(IFNULL(@max_no,0), IFNULL(@cnt,0)) + 1;
SET @code_W2 := CONCAT('FL-', LPAD(@next_no, 5, '0'));

INSERT INTO communion.user (userId, oldUserId, type, roleId, deptId, company, loginId, userName, pinyin, currentName,
  did, gender, identity, phone, status, isLogin, extranet, freedom, isUpdate, authStatus)
VALUES (@code_W2, 'FL-54751', 0, 82, 4117, 73, '15144191972', '刘学君', 'liuxuejun', '刘学君',
  36, '男', '370126197208224818', '15144191972', 0, 0, 28, 0, 2, 0);
SET @uid_W2 := LAST_INSERT_ID();

INSERT INTO communion.userinfo
  (uid, ranks, form, employWay, recommendMan, jobYears, employType, entryTime, hireTime, fireTime, tranTime,
   boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
   education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
   hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
   bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
   isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
   formTime, insuranceType, publicNum, palary, comment)
SELECT @uid_W2, ranks, form, employWay, recommendMan, jobYears, employType, entryTime,
       '2026-10-29 09:46:12', NULL, NULL,
       boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
       education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
       hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
       bank, bankCardNum, qq, wechat, email, level, 1, height, weight, nation, hobby, isCarID, isPassID,
       isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
       formTime, insuranceType, publicNum, palary, '原工号 FL-54751 被覆盖, 重建(63号)'
FROM communion.userinfo WHERE uid = 62809;

INSERT INTO communion.counting (`date`, type, company, `count`) VALUES ('single', 6, 0, @next_no)
  ON DUPLICATE KEY UPDATE `count` = @next_no;
SELECT @code_W2 AS new_code_W2, @uid_W2 AS new_uid_W2;   -- 📌 记录
COMMIT;

-- W3 冯全 (原uid 62819, 瓦工, 长春方林瓦工组)
START TRANSACTION;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) INTO @max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` INTO @cnt FROM communion.counting WHERE type=6 AND `date`='single' AND company=0 FOR UPDATE;
SET @next_no := GREATEST(IFNULL(@max_no,0), IFNULL(@cnt,0)) + 1;
SET @code_W3 := CONCAT('FL-', LPAD(@next_no, 5, '0'));

INSERT INTO communion.user (userId, oldUserId, type, roleId, deptId, company, loginId, userName, pinyin, currentName,
  did, gender, identity, phone, status, isLogin, extranet, freedom, isUpdate, authStatus)
VALUES (@code_W3, 'FL-54756', 0, 82, 3801, 73, '18744543387', '冯全', 'fengquan', '冯全',
  34, '男', '220523197001303615', '18744543387', 0, 0, 28, 0, 2, 0);
SET @uid_W3 := LAST_INSERT_ID();

INSERT INTO communion.userinfo
  (uid, ranks, form, employWay, recommendMan, jobYears, employType, entryTime, hireTime, fireTime, tranTime,
   boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
   education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
   hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
   bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
   isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
   formTime, insuranceType, publicNum, palary, comment)
SELECT @uid_W3, ranks, form, employWay, recommendMan, jobYears, employType, entryTime,
       '2026-10-29 10:59:47', NULL, NULL,
       boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
       education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
       hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
       bank, bankCardNum, qq, wechat, email, level, 1, height, weight, nation, hobby, isCarID, isPassID,
       isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
       formTime, insuranceType, publicNum, palary, '原工号 FL-54756 被覆盖, 重建(63号)'
FROM communion.userinfo WHERE uid = 62809;

INSERT INTO communion.counting (`date`, type, company, `count`) VALUES ('single', 6, 0, @next_no)
  ON DUPLICATE KEY UPDATE `count` = @next_no;
SELECT @code_W3 AS new_code_W3, @uid_W3 AS new_uid_W3;   -- 📌 记录
COMMIT;

-- W4 王咨贺 (原uid 62821, 卫浴安装工, 长春方林水电组; 无派工)
START TRANSACTION;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) INTO @max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` INTO @cnt FROM communion.counting WHERE type=6 AND `date`='single' AND company=0 FOR UPDATE;
SET @next_no := GREATEST(IFNULL(@max_no,0), IFNULL(@cnt,0)) + 1;
SET @code_W4 := CONCAT('FL-', LPAD(@next_no, 5, '0'));

INSERT INTO communion.user (userId, oldUserId, type, roleId, deptId, company, loginId, userName, pinyin, currentName,
  did, gender, identity, phone, status, isLogin, extranet, freedom, isUpdate, authStatus)
VALUES (@code_W4, 'FL-54758', 0, 82, 3800, 73, '17128044888', '王咨贺', 'wangzihe', '王咨贺',
  896, '男', '220102199308020412', '17128044888', 0, 0, 28, 0, 2, 0);
SET @uid_W4 := LAST_INSERT_ID();

INSERT INTO communion.userinfo
  (uid, ranks, form, employWay, recommendMan, jobYears, employType, entryTime, hireTime, fireTime, tranTime,
   boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
   education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
   hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
   bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
   isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
   formTime, insuranceType, publicNum, palary, comment)
SELECT @uid_W4, ranks, form, employWay, recommendMan, jobYears, employType, entryTime,
       '2026-10-29 11:02:42', NULL, NULL,
       boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
       education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
       hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
       bank, bankCardNum, qq, wechat, email, level, 1, height, weight, nation, hobby, isCarID, isPassID,
       isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
       formTime, insuranceType, publicNum, palary, '原工号 FL-54758 被覆盖, 重建(63号)'
FROM communion.userinfo WHERE uid = 62809;

INSERT INTO communion.counting (`date`, type, company, `count`) VALUES ('single', 6, 0, @next_no)
  ON DUPLICATE KEY UPDATE `count` = @next_no;
SELECT @code_W4 AS new_code_W4, @uid_W4 AS new_uid_W4;   -- 📌 记录
COMMIT;

-- W5 吕友平 (原uid 62822, 油工, 西安方林油工组)
START TRANSACTION;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) INTO @max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` INTO @cnt FROM communion.counting WHERE type=6 AND `date`='single' AND company=0 FOR UPDATE;
SET @next_no := GREATEST(IFNULL(@max_no,0), IFNULL(@cnt,0)) + 1;
SET @code_W5 := CONCAT('FL-', LPAD(@next_no, 5, '0'));

INSERT INTO communion.user (userId, oldUserId, type, roleId, deptId, company, loginId, userName, pinyin, currentName,
  did, gender, identity, phone, status, isLogin, extranet, freedom, isUpdate, authStatus)
VALUES (@code_W5, 'FL-54759', 0, 82, 3680, 73, '19279476455', '吕友平', 'lvyouping', '吕友平',
  36, '男', '610124197404182771', '19279476455', 0, 0, 28, 0, 2, 0);
SET @uid_W5 := LAST_INSERT_ID();

INSERT INTO communion.userinfo
  (uid, ranks, form, employWay, recommendMan, jobYears, employType, entryTime, hireTime, fireTime, tranTime,
   boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
   education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
   hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
   bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
   isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
   formTime, insuranceType, publicNum, palary, comment)
SELECT @uid_W5, ranks, form, employWay, recommendMan, jobYears, employType, entryTime,
       '2026-10-29 15:50:16', NULL, NULL,
       boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
       education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
       hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
       bank, bankCardNum, qq, wechat, email, level, 1, height, weight, nation, hobby, isCarID, isPassID,
       isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
       formTime, insuranceType, publicNum, palary, '原工号 FL-54759 被覆盖, 重建(63号)'
FROM communion.userinfo WHERE uid = 62809;

INSERT INTO communion.counting (`date`, type, company, `count`) VALUES ('single', 6, 0, @next_no)
  ON DUPLICATE KEY UPDATE `count` = @next_no;
SELECT @code_W5 AS new_code_W5, @uid_W5 AS new_uid_W5;   -- 📌 记录
COMMIT;


-- ==========================================================================================
-- 段3 ERP: 工人的派工和入职经历迁到工人新 uid(只改 wuid/uid, 内容不变 = 归属修正)
-- 断言: 每条 UPDATE 影响行数与 crid/upid 个数一致
-- ==========================================================================================
START TRANSACTION;
UPDATE construction.constructer SET wuid=@uid_W1 WHERE wuid=62810 AND crid IN (1883666,1893595);          -- 2行
UPDATE construction.constructer SET wuid=@uid_W2 WHERE wuid=62812 AND crid IN (1884580,1890299,1901849);  -- 3行
UPDATE construction.constructer SET wuid=@uid_W3 WHERE wuid=62819 AND crid IN (1906540);                  -- 1行
UPDATE construction.constructer SET wuid=@uid_W5 WHERE wuid=62822 AND crid IN (1883675,1898966,1899388);  -- 3行
-- 王咨贺(62821)无派工; 0.3 预检多出的 crid 按 crid 一并加入后再执行

UPDATE communion.userexperience SET uid=@uid_W1 WHERE uid=62810 AND upid=209753;   -- 白宗平 入职
UPDATE communion.userexperience SET uid=@uid_W2 WHERE uid=62812 AND upid=209759;   -- 刘学君 入职
UPDATE communion.userexperience SET uid=@uid_W3 WHERE uid=62819 AND upid=209767;   -- 冯全 入职
UPDATE communion.userexperience SET uid=@uid_W4 WHERE uid=62821 AND upid=209769;   -- 王咨贺 入职
UPDATE communion.userexperience SET uid=@uid_W5 WHERE uid=62822 AND upid=209780;   -- 吕友平 入职
COMMIT;


-- ==========================================================================================
-- 段4 ERP: FL-54748 / FL-54760 离职员工换新号, 原 uid 恢复给工人; E类陆泽进纠偏
-- ==========================================================================================

-- 4.1 离职员工建新账号(自原 uid 拷贝本人资料, status=1 离职, 动态发号同段2)
-- N1 巴文凤 (原uid 62808, 西安方林客户顾问, 已离职)
START TRANSACTION;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) INTO @max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` INTO @cnt FROM communion.counting WHERE type=6 AND `date`='single' AND company=0 FOR UPDATE;
SET @next_no := GREATEST(IFNULL(@max_no,0), IFNULL(@cnt,0)) + 1;
SET @code_N1 := CONCAT('FL-', LPAD(@next_no, 5, '0'));

INSERT INTO communion.user (userId, oldUserId, type, roleId, deptId, company, loginId, userName, pinyin, currentName,
  did, gender, identity, phone, status, isLogin, extranet, freedom, isUpdate, authStatus)
SELECT @code_N1, 'FL-54748', 0, roleId, deptId, company, '13679219917', userName, pinyin, currentName,
  did, gender, identity, '13679219917', 1, isLogin, extranet, freedom, isUpdate, authStatus
FROM communion.user WHERE uid=62808;
SET @uid_N1 := LAST_INSERT_ID();

INSERT INTO communion.userinfo
  (uid, ranks, form, employWay, recommendMan, jobYears, employType, entryTime, hireTime, fireTime, tranTime,
   boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
   education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
   hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
   bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
   isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
   formTime, insuranceType, publicNum, palary, comment)
SELECT @uid_N1, ranks, form, employWay, recommendMan, jobYears, employType, entryTime,
       hireTime, fireTime, NULL,
       boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
       education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
       hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
       bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
       isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
       formTime, insuranceType, publicNum, palary, '工号 FL-54748 串号恢复, 重建离职档案(63号)'
FROM communion.userinfo WHERE uid=62808;

INSERT INTO communion.counting (`date`, type, company, `count`) VALUES ('single', 6, 0, @next_no)
  ON DUPLICATE KEY UPDATE `count` = @next_no;
SELECT @code_N1 AS new_code_N1, @uid_N1 AS new_uid_N1;   -- 📌 记录
COMMIT;

-- N2 王海博 (原uid 62823, 已离职; fireTime 取原档现值=其本人离职时间, 4.3 清原档前执行)
START TRANSACTION;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) INTO @max_no FROM communion.user WHERE userId LIKE 'FL-%';
SELECT `count` INTO @cnt FROM communion.counting WHERE type=6 AND `date`='single' AND company=0 FOR UPDATE;
SET @next_no := GREATEST(IFNULL(@max_no,0), IFNULL(@cnt,0)) + 1;
SET @code_N2 := CONCAT('FL-', LPAD(@next_no, 5, '0'));

INSERT INTO communion.user (userId, oldUserId, type, roleId, deptId, company, loginId, userName, pinyin, currentName,
  did, gender, identity, phone, status, isLogin, extranet, freedom, isUpdate, authStatus)
SELECT @code_N2, 'FL-54760', 0, roleId, deptId, company, '13940347446', userName, pinyin, currentName,
  did, gender, identity, '13940347446', 1, isLogin, extranet, freedom, isUpdate, authStatus
FROM communion.user WHERE uid=62823;
SET @uid_N2 := LAST_INSERT_ID();

INSERT INTO communion.userinfo
  (uid, ranks, form, employWay, recommendMan, jobYears, employType, entryTime, hireTime, fireTime, tranTime,
   boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
   education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
   hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
   bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
   isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
   formTime, insuranceType, publicNum, palary, comment)
SELECT @uid_N2, ranks, form, employWay, recommendMan, jobYears, employType, entryTime,
       hireTime, fireTime, NULL,
       boardTime, employTime, political, emergencyMan, emergencyPhone, isPresentGraduate, graduateTime, school,
       education, specialty, isMarried, isBirth, isHouseLoan, isCarLoan, householdType, hometownPlace,
       hometownAddress, address, isContract, isInsurance, insuranceTime, pensionNum, medicalNum, salary, lover,
       bank, bankCardNum, qq, wechat, email, level, gender, height, weight, nation, hobby, isCarID, isPassID,
       isHMID, isTWID, claner, clanerCom, fuid, firstTime, signTime, eignTime, fignTime, signNum, preformNum,
       formTime, insuranceType, publicNum, palary, '工号 FL-54760 串号恢复, 重建离职档案(63号)'
FROM communion.userinfo WHERE uid=62823;

INSERT INTO communion.counting (`date`, type, company, `count`) VALUES ('single', 6, 0, @next_no)
  ON DUPLICATE KEY UPDATE `count` = @next_no;
SELECT @code_N2 AS new_code_N2, @uid_N2 AS new_uid_N2;   -- 📌 记录
COMMIT;

-- 4.2 员工自己的经历迁到新 uid
UPDATE communion.userexperience SET uid=@uid_N1 WHERE uid=62808 AND upid=209778;   -- 巴文凤 调职
UPDATE communion.userexperience SET uid=@uid_N2 WHERE uid=62823 AND upid=210151;   -- 王海博 离职

-- 4.3 原 uid 恢复成工人(派工 1882911/1895876/1914797 与 1884141 保持在原 uid 不动)
-- 断言: 两条约束 UPDATE 各影响 1 行
START TRANSACTION;
UPDATE communion.user
SET userName='朱金奇', pinyin='zhujinqi', currentName='朱金奇', gender='男', identity='340822197402260238',
    phone='19290351189', company=73, deptId=3683, did=34, roleId=82, status=0, token=NULL
WHERE uid=62808 AND userId='FL-54748' AND userName='巴文凤' AND loginId='19290351189';

UPDATE communion.user
SET userName='汪俊亮', pinyin='wangjunliang', currentName='汪俊亮', gender='男', identity='342824197005242831',
    phone='13682197285', company=73, deptId=3662, did=34, roleId=82, status=1, token=NULL
WHERE uid=62823 AND userId='FL-54760' AND userName='王海博' AND loginId='13682197285';

UPDATE communion.userinfo SET tranTime=NULL, fireTime=NULL, gender=1 WHERE uid IN (62808, 62823);

-- E类: 陆泽进公司改回工程公司
UPDATE communion.user SET company=73 WHERE uid=62806 AND userId='FL-54746' AND userName='陆泽进' AND company=44;
COMMIT;

-- 4.4 头像/证件照/密码清空(2026-11-28 已随 4.1 拷贝给员工新账号; 是否清空见前置①, 拍板"清空"后启用)
-- UPDATE communion.user SET password='', identityPathF=NULL, identityPathB=NULL WHERE uid IN (62808, 62823);


-- ==========================================================================================
-- 段6 校验 (ERP)
-- ==========================================================================================
-- 计数器与 MAX 序号一致(预期两值相等, = 段2/段4 最终发号序号)
SELECT `count` FROM communion.counting WHERE type=6 AND `date`='single' AND company=0;
SELECT MAX(CAST(SUBSTRING(userId,4) AS UNSIGNED)) AS max_no FROM communion.user WHERE userId LIKE 'FL-%';

-- 工人新 uid 上的派工数与方案 3.1 一致(📌 将 W1~W5 新 uid 填入)
SELECT wuid, COUNT(*) FROM construction.constructer
WHERE wuid IN (62808,62810,62812,62819,62821,62822,62823 /* , uid_W1~uid_W5 */) GROUP BY wuid;
-- 预期: 62808=3、62823=1、W1=2、W2=3、W3=1、W5=3, 其余 0

-- 员工数据原地未动(抽样王旭琳)
SELECT COUNT(*) FROM decoration.decoration        WHERE dsuid=62812;   -- 预期 9
SELECT COUNT(*) FROM decoration.decorationpicture WHERE cuid=62812;    -- 预期 42

-- 被覆盖特征清零(预期 0 行)
SELECT uid FROM communion.user
WHERE uid IN (62808,62810,62812,62819,62821,62822,62823) AND type=0 AND loginId<>phone;

-- 收尾: 恢复 5 人派单


-- ==========================================================================================
-- 段7 回滚 (ERP)
-- ==========================================================================================
REPLACE INTO communion.user     SELECT * FROM communion.bak_20261128_codefix_user;
REPLACE INTO communion.userinfo SELECT * FROM communion.bak_20261128_codefix_userinfo;
REPLACE INTO communion.userexperience SELECT * FROM communion.bak_20261128_codefix_userexp;
REPLACE INTO construction.constructer SELECT * FROM construction.bak_20261128_codefix_constructer;
REPLACE INTO communion.counting SELECT * FROM communion.bak_20261128_codefix_counting;
-- 删除新建账号(📌 uid 取段2/段4 记录的 new_uid_W1~W5/N1/N2):
DELETE FROM communion.userinfo WHERE uid IN (/* uid_W1,uid_W2,uid_W3,uid_W4,uid_W5,uid_N1,uid_N2 */);
DELETE FROM communion.user     WHERE uid IN (/* 同上 */);
