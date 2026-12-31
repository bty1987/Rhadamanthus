-- 用途: activityrule 加签单类型分档列——抽奖发券规则行可按 decoration.type 区分门槛(专用优先,通用兜底)
-- 前置: 无; 回滚: ALTER TABLE information.activityrule DROP COLUMN atttype; 兼容性: 存量行全NULL=行为不变
ALTER TABLE information.activityrule ADD COLUMN atttype SMALLINT NULL COMMENT '签单类型分档: NULL=通用不限, 值=仅该decoration.type的单适用(专用优先,通用兜底)';
