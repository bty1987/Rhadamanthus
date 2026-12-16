-- 用途: 定材(noods)增加编码列no(ND+6位流水, 全局唯一), 存量按nid回填, counting发号基准行预置(新行从MAX(nid)+1续号防撞)
-- 前置: 无; counting表(communion库)存在
-- 回滚: ALTER TABLE data.noods DROP INDEX uk_noods_no; ALTER TABLE data.noods DROP COLUMN no; DELETE FROM communion.counting WHERE type = 20 AND date = '0000' AND company = 0;
-- 验证: SELECT nid, no FROM data.noods LIMIT 5;  SELECT * FROM communion.counting WHERE type = 20 AND date = '0000' AND company = 0;
ALTER TABLE data.noods ADD COLUMN no varchar(20) DEFAULT NULL COMMENT '定材编码(ND+6位流水, 全局唯一, counting发号)';
UPDATE data.noods SET no = CONCAT('ND', LPAD(nid, 6, '0')) WHERE no IS NULL;
ALTER TABLE data.noods ADD UNIQUE INDEX uk_noods_no (no);
-- counting基准行预置: 目标表counting的引用全部包进派生表, 规避INSERT..SELECT的1093限制
INSERT INTO communion.counting (date, type, company, count)
SELECT '0000', 20, 0, t.mx + 1
FROM (
    SELECT COALESCE((SELECT MAX(nid) FROM data.noods), 0) AS mx,
           (SELECT COUNT(*) FROM communion.counting WHERE type = 20 AND date = '0000' AND company = 0) AS cnt
) t
WHERE t.cnt = 0;
