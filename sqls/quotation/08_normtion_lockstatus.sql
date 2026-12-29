-- 用途: 定额单(quotation.normtion)新增锁定状态列 lockStatus(0=未锁定/1=已锁定), 配合定额单锁定/解锁功能
-- 执行前置: 🔴必须先于新 fanglin-quotation jar 部署执行(NormtionPO 映射 lockStatus 列后, 旧表结构会导致 normtion 全链 Unknown column 炸)
-- 回滚方式: ALTER TABLE quotation.normtion DROP COLUMN lockStatus; (回滚前须先回退 jar)
-- 验证语句: SHOW COLUMNS FROM quotation.normtion LIKE 'lockStatus';

ALTER TABLE quotation.normtion ADD COLUMN lockStatus tinyint(4) NOT NULL DEFAULT 0;
