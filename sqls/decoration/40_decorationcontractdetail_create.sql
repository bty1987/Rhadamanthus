-- =====================================================================
-- 40号: 合同注入数据留档表 decoration.decorationcontractdetail
-- =====================================================================
-- 用途:
--   模板生成合同(decorationContract2create页, Temp1-4模板)时注入的页面数据留档,
--   提供"不通过PDF, 按合同查看当时注入内容"的查询能力(decorationContract.js卡片"数据"按钮)。
--   数据链: addDecorationContract/makeDecorationContract 在 generate() 前同事务落库:
--     dataContent  = 服务端最终注入键值对JSON(Temp1-4的con-*/cov-*等; 电话/身份证槽位ENC(V1:)加密,
--                    e签宝流程上下文键_flow_*已剥离)
--     tableContent = 注入表格JSON(家装项目列表headers+datas, 原样快照)
--   重制合同(makeDecorationContract, status=5)覆盖旧留档=删旧插新(服务端逻辑)。
--
-- 前置条件:
--   - decoration库存在(生产/测试各执行一次);
--   - 表为新建, 无存量迁移口径: 上线后新生成的合同才有留档, 存量合同查询返回空由前端提示;
--   - 配套jar: decoration-8.3.031(queryDecorationContractDetailByDcid接口+写入逻辑)。
--
-- 幂等性: CREATE TABLE 无 IF NOT EXISTS(MySQL5.6), 重复执行报1050=已存在, 跳过即可。
--
-- 回滚方式(仅当需要撤销功能时):
--   DROP TABLE decoration.decorationcontractdetail;
--   (删除前确认无业务依赖; 回滚后查询接口报错由"合同不存在/无数据"分支兜底不影响主流程)
--
-- 验证语句:
--   SHOW CREATE TABLE decoration.decorationcontractdetail;
--   SELECT COUNT(*) FROM decoration.decorationcontractdetail;  -- 上线后随合同生成递增
-- =====================================================================

CREATE TABLE decoration.decorationcontractdetail (
    dcrid INT(11) NOT NULL AUTO_INCREMENT COMMENT '主键(留1:N版本链演化空间)',
    dcid INT(11) NOT NULL COMMENT '关联decorationcontract.dcid',
    dataContent LONGTEXT NULL COMMENT '注入键值对JSON(敏感槽位ENC(V1:)加密, _flow_*流程键已剥离)',
    tableContent LONGTEXT NULL COMMENT '注入表格JSON(家装项目列表快照)',
    createTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留档时间',
    PRIMARY KEY (dcrid),
    KEY idx_dcid (dcid)
) ENGINE = InnoDB DEFAULT CHARSET = utf8 COMMENT = '合同注入数据留档';

-- ---------- 验证 ----------
SHOW CREATE TABLE decoration.decorationcontractdetail;
