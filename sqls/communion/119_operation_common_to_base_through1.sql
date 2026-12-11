-- 119号: common包action迁移base栈后, 6接口operation登记through=1(PASS)免检
-- 用途: ProductionFunctionRightAction/ServiceNodeAction 显式声明 @ParentPackage("base")(119提交同批) 后,
--       原走CommonInterceptor轻鉴权栈的6个接口切到AccessInterceptor栈, 需登记through=1放行;
--       write: 查接口=0(READONLY), 写接口=1(保留PASS档受限令牌写守卫); type=1 对齐86号Applet登记惯例
-- 执行前置: 无(幂等, 可重复执行); 建议低峰执行
-- 回滚: UPDATE communion.operation SET through=0 WHERE operation IN (<6接口名>) AND bak记录存在;
--       或恢复bak表: 见段1
-- 验证: 段4 SELECT 6行全部 through=1

-- 段1: 备份既有行(仅已存在的)
DROP TABLE IF EXISTS communion.bak_operation_20261210_119;
CREATE TABLE communion.bak_operation_20261210_119 AS
SELECT * FROM communion.operation
WHERE operation IN (
  'queryProductionFunctionRightByName',
  'updateProductionFunctionRight',
  'pageServiceNode',
  'addServiceNode',
  'updateServiceNode',
  'updateServiceNodeForStatus'
);

-- 段2: 已存在的行置 through=1(PASS)/type=1, write按读写区分
UPDATE communion.operation
SET through = 1, type = 1
WHERE operation IN (
  'queryProductionFunctionRightByName',
  'updateProductionFunctionRight',
  'pageServiceNode',
  'addServiceNode',
  'updateServiceNode',
  'updateServiceNodeForStatus'
);

-- 段3: 缺失的行补登记(NOT EXISTS 幂等; write: 查0/写1)
INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'queryProductionFunctionRightByName', NULL, 1, 0, 1, 1, 0, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'queryProductionFunctionRightByName');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'updateProductionFunctionRight', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateProductionFunctionRight');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'pageServiceNode', NULL, 1, 0, 1, 1, 0, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'pageServiceNode');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'addServiceNode', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'addServiceNode');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'updateServiceNode', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateServiceNode');

INSERT INTO communion.operation (operation, name, system, status, through, type, `write`, logFlag)
SELECT 'updateServiceNodeForStatus', NULL, 1, 0, 1, 1, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'updateServiceNodeForStatus');

-- 段4: 验证(6行, 全部 through=1 type=1)
SELECT operation, through, type, `write`, status
FROM communion.operation
WHERE operation IN (
  'queryProductionFunctionRightByName',
  'updateProductionFunctionRight',
  'pageServiceNode',
  'addServiceNode',
  'updateServiceNode',
  'updateServiceNodeForStatus'
);
