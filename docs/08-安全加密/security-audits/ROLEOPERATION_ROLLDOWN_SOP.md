# roleoperation 逐步收紧 SOP(日积月累模式)

> 2026-12-10 立法。14 号大爆炸切档事故(407 个一次切,数据源选错引发大面积无权限)后的替代流程:
> **每次只分析几个接口,数据说话,小批切档,48h 观察,单接口可回滚。**

## 数据源铁律(14 号事故根因)

- **调用面判定只用 `erp-platform-access` + `erp-service-access`**(ALB L7 日志,字段 `request_uri`/`host`/`client_ip`/`body_bytes_sent`)
- 🔴 **禁用 `erp-nginx-access` 做业务调用判定**——它是媒体/文件服务入口日志,无 host 字段,不含主业务域名流量(14 号事故根因)
- 响应体不在日志里,报错判据 = `body_bytes_sent < 120 AND request_method='POST'` 的 tiny 占比(FLException JSON 均走 HTTP 200)
- 时间窗:切档前取"近 7 天"(跨过月度低频),切档后观察 48h

## 每批七步流水线

1. **扫描调用面**(SLS 双源聚合): `regexp_extract(request_uri,'/([a-zA-Z]+)\\.do',1)` 按接口聚合 `count/approx_distinct(client_ip)/tiny`,合并两 logstore
2. **出候选**: 拖库面(512 个 through=2 的 page*/query*) ∩ 零调用 → 按 roleoperation 授权覆盖(有权用户数)分层(B/C3/C2/C1),取授权覆盖最高的一小批(6~10 个)
3. **单接口分析卡**(每个候选):
   - roleoperation 授权明细:`SELECT rid, company, COUNT(*) FROM roleoperation ro JOIN operation o ON o.oid=ro.oid WHERE o.operation='X' GROUP BY rid, company`(注意 company 维度,预演口径=rid+company 命中)
   - 启用用户角色分布对齐:`SELECT roleid, COUNT(*) FROM user WHERE islogin=1 GROUP BY roleid`(roleoperation 有 60.9 万重复对,统计必 DISTINCT)
   - 响应基线:近 7 天 tiny 占比(>10% 的说明调用方已在报错,先修调用方再切)
   - 敏感度:操作日志/客户/工资/钱包类优先切(安全收益大);字典/基础类缓切(无拖库价值)
4. **切档 SQL**: `UPDATE operation SET through=0 WHERE oid IN (6~10个) AND through=2`(复用 `bak_operation_20261210_14` 做回滚锚点,不新建 bak)
5. **观察 48h**: 该批接口的调用出现 + tiny 占比 + 业务报障;判定标准=若某接口出现调用且 tiny 占比 >50%,立即单接口回滚
6. **单接口回滚模板**: `UPDATE operation SET through=2 WHERE oid=<单个oid> AND through=0`(即时生效)
7. **固化**: 稳定批次记录进本文档批次台账; 下一批按同流程

## 候选池分层现状(2026-12-10 盘点,双源修正后)

- 512 拖库面:**496 个真零调用** / **13 个在用**(全部授权覆盖 14%~85%,暂不动单独评估)
- 零调用池分层:B(≥1000 人有权)24 个 / C3(100~1000)7 个 / C2(11~100)31 个 / **C1(≤10 仅超管)434 个**
- 建议批次顺序:第 1 批 B 桶 6 个 → 第 2 批 B 桶余 18 个 → 第 3 批 C3+C2(38 个)→ 第 4 批起 C1 分 6~8 批
- 在用 13 个的处理:授权覆盖 ≥95%(pageSalesDeliveryItemForInstorer 8107/queryOperationForLogin 7056 等 9 个)可小批切;覆盖低的(queryDecorationActivityItemForScale 192 等)先补权

## 批次台账

| 批次 | 日期 | 接口数 | 名单 | 状态 |
|---|---|---|---|---|
| 14 号(作废) | 12-10 | 407 | 全量一次切 | ❌ 数据源错误引发大面积无权限,15 号已回滚 |
| **17 号(第一批)** | 12-10 落盘 | 6 | pageActionLog/queryVactivity/pageCheckList/pageConstructionPeriod/pageStorehouse/pageManifestTemplate | 待执行 |
| 第 2 批 | 待排 | 18 | B 桶余量(queryMaterialPlanByOrderBy/queryMemberPointDetail/queryDecorationAccountItem 等) | 待拍板 |
| CRM 集成面 | — | — | 84 号降档引发的 updateCustomerChanceForSF 等报错,16 号回滚中;集成调用方凭证形态梳理后再议 | 待定位 |

## 工具与中间产物

- 调用面聚合: SLS get-logs-v2 双 logstore(配方见 audit-channel-recipe-fixes 与本文件第 1 步)
- 授权覆盖: 云助手 M 节点 pymysql(rr-2zeu742hyrc68mn5o),roleoperation 统计必 DISTINCT
- 12-10 盘点产物: security-audits/tmp-1210/(predict_v2.txt=授权快照/calls_master.json=双源调用面/candidate_pool.json=候选池)
- 基线数据快照: 拖库面 512 = 496 零调用 + 13 在用;启用用户 12974;roleoperation 唯一授权对 ~7822

## 红线

- 🔴 每批不超过 10 个;48h 观察期不跳过
- 🔴 "历史零调用"只是必要条件,不是充分条件——授权覆盖(B 桶先行)才是容错垫
- 🔴 CRM/serviceapp/Applet 集成面(updateCustomerChanceForSF/updateKaoods/querySalesOperateBySid/queryPuser 等)在调用方凭证形态梳理完成前**永不进入切档候选**
- 🔴 roleoperation 有 60.9 万重复对,任何覆盖统计必 DISTINCT(oid,rid)
