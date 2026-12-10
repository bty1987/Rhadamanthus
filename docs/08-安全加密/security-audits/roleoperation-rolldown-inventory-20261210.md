# roleoperation 纵深防御盘点(2026-12-10)

- **目标**: 按用户拍板的防御思路——利用 roleoperation 做"攻进来也拿不到数据"的第二道防线,盘点拖库面切档可行性
- **数据**: communion 库只读实勘(云助手 M 节点,2026-12-10)+ SLS `erp-nginx-access` 24h/7d 调用量实测;预演口径=主角色(user.roleid)命中 roleoperation(roleoperation 有 608,947 行重复对已 DISTINCT 消重;userrole 附加角色 43,801 行未计入,实际有权略多,分桶结论不变);所有查询 progress=Complete
- **中间产物**: tmp-1210/(predict_raw.txt/predict_v2.txt/calls24h.json/calls7d.json/batch1_list.json)

## 一句话结论

🔴→🟢 **可以做,且第一批零风险窗口已找到**: 512 个拖库面(page\*/query\* through=2)接口中,**435 个仅授权超管(2 人)、其中 407 个 7 天零调用**——切 through=0 业务零影响、攻击面直接归零(SQL 已落盘 sqls/right/14 待拍板);但**84/85/86 号 SQL 库测全部未执行**(through=1 仍 156/authBareType2Only 键缺/operation 仍 2113),与"已处理完"的预期不符,需先核对执行记录;授权矩阵与调用面严重错配(按菜单可见性配,非 API 调用面),全量切档不可行,后续按"分批切档+按模块补权"推进。

## 实勘数据

### 1. 84/85/86 号执行状态(库测,禁凭记忆)

| SQL | 预期 | 库测 | 结论 |
|---|---|---|---|
| 84(免检白名单降档) | through=1 从 156 降 | through=1 仍 156,READFACE_T1 仍 2(querySalesOperateBySid/queryPuser) | **未执行** |
| 85(authBareType2Only 插键) | systemconfig 有键 | 仅 elecsign.provider.auth,**无 authBare 键** | **未执行** |
| 86(Applet 123 接口登记) | operation +123 | 总数仍 2113 | **未执行** |

### 2. operation 档位分布(2113 接口)

- through=0 强校验(roleoperation):**103** / =1 免检:**156** / =2 仅登录:**1853(87.7%)** / =3:1(makeDecorationAccount)
- 拖库面(page\*/query\* 且 through=2):**512 个** = 本盘点的切档候选池

### 3. 授权矩阵预演(512 接口 × 12974 启用用户,主角色口径 DISTINCT 消重)

| 桶 | 有权用户(ok) | 接口数 | 说明 |
|---|---|---|---|
| A(≥12000,全员) | — | **0** | 重复行消重后归零(V1 的 13 个全是 roleoperation 重复对假象,**roleoperation 61 万行中 60.9 万为重复对**,去重后仅~7822 个唯一(oid,rid) 对) |
| B(1k~12k) | 8%~85% | 36 | 部分业务角色已配,补权评估后第三批 |
| C3(101~1k) | 0.8%~2.1% | 8 | 同上 |
| C2(11~100) | 0.1%~0.7% | 33 | 同上 |
| **C1(≤10)** | **仅超管 R_117(2 人)** | **435(85%)** | 菜单可见性登记模式的产物;其中 407 个 **7 天零调用**、28 个低频调用(1~99 次/7d,超管/财务管理员在用) |

- C1 单角色身份实锤:pageCustomerLog/pageLoginLog/pageApprovalCustomerOrigin/pageReceipt 等审计接口挂 168 超级管理员(R_117)+252 方林财务管理员(R_0213)+276 方林工程收入经理(R_0237)
- 7 天内有调用的 40 个接口全名单及桶位见对话记录;典型:queryDecorationActivityItemForScale(C3,5588 次/7d)、pageApprovalCustomerOrigin(C1,99 次/7d 周度审计形态)、pageLoginLog(C1,85 次/7d)

### 4. 调用量实测(切档判据)

- 24h:476 个候选(ok≤1000)仅 **4 个**有调用;7d:40 个有调用、**434 个零调用**
- **第一批 = 7 天零调用 ∧ 仅超管授权 = 407 个**:切 through=0 业务零影响;攻击者伪造令牌/哈希重放拿到任意普通员工登录态后,这 407 个敏感读接口(客户日志/登录日志/工资/钱包/银行/合同/报表等)全部 403

## 建议动作(待拍板)

1. **核对 84/85/86 执行记录**:库测未执行与预期不符——确认是否漏执行/执行到别库;这三份 SQL 已推 commit,直接补执行即可
2. **拍板第一批切档**: `sqls/right/14_roleoperation_tighten_batch1_through0.sql`(407 个 oid,段1 bak+段2 守卫 UPDATE+段3 验证,回滚=UPDATE 回 2 即时生效,无发版无重启);执行后观察一周 403/报障
3. **第二批(28 个 C1 低频)**: 调用者=超管/财务/工程收入经理(已授权角色)概率高,逐个确认调用场景后并入切档;`pageApprovalCustomerOrigin`/`pageLoginLog`/`pageCustomerLog` 三员(12-04 拖库案接口)建议优先确认
4. **第三批(77 个 C2/C3/B)**: 按模块补 roleoperation(业务角色×业务接口)后切档——需要业务侧参与配权,建议按 moduleId/name 前缀分模块出清单逐批推进
5. **长期**: 授权矩阵重建 = "角色×模块级联补权"(照 13 号集团模板复制配方),逐步把 1853 个 through=2 收敛;新接口默认强校验(未登记=强校验的现状已保证),不再新增宽档登记

## 防不住的(边界)

- 高授权真实账号被盗(一号一密已收敛此面)/ 服务令牌 userScope=ALL 通道(设计豁免,单独治理)/ XFF 伪造与裸串(正交修复线)
