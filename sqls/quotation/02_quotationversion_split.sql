-- 用途: 报价版本(quotationVersion)增加拆单标识, 版本配置拆单后生成/同步定额单时置定额单拆单锁定(走拆单口径)
-- 前置: 无(只加列, 存量默认0=不拆单, 上线零行为变化)
-- 回滚: ALTER TABLE quotation.quotationVersion DROP COLUMN split;
-- 验证: SHOW COLUMNS FROM quotation.quotationVersion LIKE 'split';  期望 split smallint NOT NULL DEFAULT 0
ALTER TABLE quotation.quotationVersion ADD COLUMN split smallint NOT NULL DEFAULT 0 COMMENT '拆单标识: 1=该版本走拆单口径(生成/同步定额单时置定额单拆单锁定)';
