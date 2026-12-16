-- 用途: 工程计划模板(constructionpace)增加签单类型维度(decoration.type), 支持类型精确匹配+通用(-1)兜底两段匹配
-- 前置: 无(只加列不删改, 幂等可重复执行性由加列语句天然保证; 重跑报 Duplicate column 即已执行)
-- 回滚: ALTER TABLE data.constructionpace DROP COLUMN type;
-- 验证: SHOW COLUMNS FROM data.constructionpace LIKE 'type';  期望 type smallint DEFAULT -1
ALTER TABLE data.constructionpace ADD COLUMN type smallint DEFAULT -1 COMMENT '签单类型(decoration.type): -1通用兜底, 0半包/1整装/2满减';
