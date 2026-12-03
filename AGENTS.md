# Rhadamanthus - Agents开发指南

> 本文件为AI Agent提供的开发规范与命令指南

---

## 构建与测试

### Maven命令
```bash
mvn clean compile              # 编译项目
mvn clean package              # 打包项目
mvn dependency:copy-dependencies # 复制依赖到WEB-INF/lib
mvn clean package -DskipTests  # 跳过测试构建
```

### 测试
项目无完整测试套件，仅在 `src/com/fanglin/swiftpass/airpos/Test.java` 发现测试文件。

运行单个测试：`mvn test -Dtest=ClassName`
运行所有测试：`mvn test`

---

## 代码风格规范

### Java后端规范

#### 包结构
```
com.fanglin.[模块名]/
├── action/          # Struts2控制器
├── service/impl/    # 业务实现
├── dao/impl/        # 数据访问实现
├── po/              # Hibernate实体
└── vo/              # 视图对象
```

#### 命名约定
- Action: `XxxAction.java` - 继承 `BaseAction`/`BaseListAction`
- Service: `XxxService.java` / `XxxServiceImpl.java`
- DAO: `XxxDao.java` / `XxxDaoImpl.java`
- PO: `XxxPO.java` - Hibernate实体
- VO: `XxxVO.java` - 传输对象

#### 注解规范
```java
@ParentPackage("base")
@Namespace("/")
@Controller
public class XxxAction extends BaseListAction {
    @Action(value = "methodName", results = {
        @Result(name = "success", type = "json", params = {"ignoreHierarchy", "false"})
    })
    public String methodName() throws FLException { }
}

@Service
public class XxxServiceImpl implements XxxService {
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void method(XxxVO vo) { }
}

@Repository("xxxDao")
public class XxxDaoImpl extends DaoImpl<XxxPO> implements XxxDao {
    public XxxDaoImpl() { super(XxxPO.class); }
}

@Entity
@Table(name = "table_name", catalog = "schema_name")
public class XxxPO implements Serializable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") private Long id;
}
```

#### 导入顺序
1. `java.*` 标准库
2. `javax.*` 扩展库
3. 第三方库 (org.*, com.*)
4. 项目内部导入 (`com.fanglin.*`)

#### 分层调用规范
```
Action层 → 传递VO对象 → Service层 → 提取属性 → 传递基本类型 → DAO层
```

#### 异常处理与日志
```java
throw new FLException(140013, "装修单不存在");          // 必须带错误码,码值查 error.md
@Transactional(rollbackFor = Exception.class)
LogUtils.log(userId, "操作描述", "操作模块", 对象ID);
```

##### 🔴 FLException 使用规范
- **必须带错误码**:`throw new FLException(码, "消息")`,码值查 `docs/03-API文档/API/error.md`,禁止用 `000000` 等占位码
- **消息须与 error.md 一致**:同一码在所有 throw 点的消息文本必须相同,禁止同码不同消息(漂移)
- **包装底层异常时保留 cause**:`throw new FLException(码, "消息", e)`(第一档新增的三参构造)
- **错误码段约定**:前 2-3 位标识模块(110=系统,140=装修,150=款项,240=审批等),详见 error.md 顶部"模块码段说明"
- **新增码流程**:① error.md 登记 → ② 用码值 throw,不要直接写裸 magic number

##### 🔴 业务逻辑禁止 try-catch 做判断(全局死规则)
- **适用范围**:`com.fanglin` 下所有业务代码(action/service/dao/po/vo);**豁免仅两类**:`core` 框架代码、`utils` 工具类(对外部输入/IO 的解析防护属其本职,如 `DateUtil.parseDate` 内部吞 `ParseException`)
- **禁止形态**:业务方法里用 try-catch 做判断、流程控制、取值兜底——典型反例:`parseInt` 包一层 catch 取默认值、catch 后吞掉继续跑、`catch (Exception)` 摸错误再分支
- **报错唯一出路**:业务报错只允许 `throw new FLException(码, "消息")`(码值查 error.md);非业务性运行时异常**一律不捕获**,上抛由框架拦截器(`CommonInterceptor`/`AccessInterceptor` 等)统一捕获转 JSON
- **catch 的替代 = 前置校验**:外部输入/配置值先校验后使用(判空 / `StringUtils.isNumeric` / 格式校验),校验不过走正常业务分支(取默认值或抛 FLException),不进 catch
- **新增业务代码出现 try-catch**:Code Review 必须说明豁免理由;Action 层另遵循下方 Action 层规范

##### 🔴 Action 层异常处理规范
- **默认风格:Action 方法 `throws FLException`,禁止本地 try-catch**
  - 业务异常一律上抛,由拦截器(`CommonInterceptor`/`AccessInterceptor`/`LoginInterceptor`)统一捕获并转 JSON
  - Action 方法体内**禁止 `catch (Exception)`**,异常一律上抛由拦截器接管
- **豁免:仅登录/认证/第三方回调类 Action 允许本地 catch**
  - 当前豁免清单:`LoginAction`/`DoginAction`/`VerifyCodeAction`/`WMCodeAction`/`FactoryAction`/`LoginInfoAction`/`SecretAction`/`PhoneCallAction`/`PostarAction`/`SwiftpassAction`/`UploadAction`/`DingTalkCallbackAction`/`OssConfigAction`/`imports` 模块导入 Action(`UserSalaryImport`/`WorkerSalaryImport`/`AccessoriesTypeImport`/`ColorImport`/`FormatImport`/`GoodsImport`/`MaterialModuleImport`/`PriceImport`/`PriceImportDelete`/`QuotationItemImport`)/`A20260303Action`(NERP 外部同步接口)
  - 豁免理由:登录接口无 authentication、第三方回调不走标准拦截器栈,需本地精细控制错误响应;导入类 Action 文件解析失败需专用业务反馈("导入文件错误"而非系统通用提示),本地 catch 必须分层——`catch (FLException)` 透传保留业务错误码 + `catch (Exception)` 包装 `FLException(110009, "导入文件错误", e)` 带 cause,所有路径以 FLException 收尾,禁止吞异常/return 兜底
  - 本地 catch 时兜底消息统一用 `setErrorMsg("系统繁忙,请稍后重试")`(码 `110000`),禁止用"系统处理问题"等旧文案
- **新增普通业务 Action 一律走 `throws FLException` 风格**,如需本地 catch 须在 Code Review 时说明理由

#### 🔴 方法命名规范（强约束）
骨架：`动词 + 对象 + [By条件] + [For目的/范围]`
- **CRUD动词**：`query`(单条/列表) / `page`(分页) / `add` / `update` / `delete` / `get` / `count` / `amount`
- **🔴 page vs query 硬规则**：`page` 必须返回分页结构，`query` 不分页，禁止混用
- **By条件**：取字段名带Id后缀（`ByOrderId`/`ByAId`/`ByOrderIds`），不要自然语言,不要用And拼接多条件(用VO传参)
- **For目的**：范围/场景/角色/状态（`ForBalance`/`ForDeposit`/`ForPlatforPm`/`ForEnable`），与By条件区分
- **业务动词**(CRUD表达不了时用)：`submit`/`confirm`/`cancel`/`sign`/`approve`/`affirm`/`enable`/`disable`/`bind`/`lock`/`reset` 等
- **三层同名**：Action/Service/DAO 同一操作方法名保持一致
- **🔴 方法/接口排序约束**：新增方法**按前缀归类插入到同组合适位置**，禁止无脑追加到文件末尾。无论是 Action / Service / DAO，同一类内的方法排序大体遵循：
  ```
  page → query → fetch → count → amount → add → create → update → batch → delete
  ```
  - **CRUD 前缀组**（固定顺序）：先读类（`page`/`query`/`fetch`/`count`/`amount`），再写类（`add`/`create`/`update`/`batch`/`delete`）
  - **其他业务动词**（`submit`/`confirm`/`cancel`/`sign`/`approve`/`affirm`/`enable`/`disable`/`lock`/`reset` 等）**不是统一堆到末尾**，而是按其本质语义归入对应的读/增/改/删段就近排布：
    - 属"增"类（新增/提交/发起）：`submit`/`approve`/`sign`（提交审批/签约）→ 跟在 `add`/`create` 段之后
    - 属"改"类（确认/状态变更）：`confirm`/`affirm`/`enable`/`disable`/`lock`/`reset` → 跟在 `update`/`batch` 段之后
    - 属"删"类（撤销/取消）：`cancel`/`refuse`/`reject` → 跟在 `delete` 段之前
  - 同前缀的多个方法，按 `By条件`/`For目的` 维度聚拢（如所有 `queryXxxByOrderId` 连续排布）
  - **目的**：便于定位、减少 review 时的跳转成本，避免文件末尾无限膨胀的同质方法堆
- 示例：`queryDecorationByOrderId`、`pageSalesForBalanceByCompany`、`cancelMaterialPaymentForDeposit`
- 详见：`docs/10-指南手册/METHOD_NAMING_CONVENTION.md`（含2963个方法名统计、动词频次表、缩写表）

### JavaScript前端规范

#### 文件组织
- 页面: `WebContent/views/[模块]/[页面名].html`
- 脚本: `WebContent/js/[模块]/[页面名].js`
- API定义: `WebContent/js/api/[模块].js`

#### 核心对象使用
```javascript
com.api.decoration.method(params, callback);
com.condition.decoration.show(params);
com.validator.validate(form, rules);
com.printer.print(printData);
com.exporter.export(data, filename);
```

#### 模块化命名
- 页面脚本: `[模块名][业务功能].js`
- 工具脚本: `[模块名]Utils.js`
- 条件组件: `[模块名].js` (js/condition/目录)

---

## 重要开发原则

### 🔴 Git 提交规则（默认）
- **默认直接在 `master` 分支上工作并提交**，无需新建分支，除非用户明确要求走分支/PR 流程。
- 用户说"提交并推送"时，直接 `git add` + `git commit` + `git push origin master`，不要先创建分支。
- 仅当用户明确要求"建分支""发 PR""走 review"等，才按分支流程操作。
- 提交前先 `git status` 核对暂存内容，**只纳入本次任务相关的文件**，不要把工作区遗留的 untracked 目录（如 `.agents/`、`project-libs/`）误带入提交。

### 🔴 直接修改原则
修改现有功能必须直接修改原文件，禁止创建新文件实现相同功能。

### 安全规范
- **🔴 敏感字段加密存储(六字段强约束)**: `customer.phone` / `customer.identity` / `customer.companyPhone` / `user.phone` / `user.identity` / `house.houseNumber` 一律加密存储, 禁止明文入库。统一走 `com.fanglin.core.security.SensitiveDataHelper`: 写入 `encrypt()`(ENC(V1:)格式, 防重复加密)、读取 `decrypt()`(三层回退: 新格式→旧Base64→明文)、等值查询 `getAllEncryptedForms()` 三形态 IN(密文列不支持 LIKE, DAO 层必须白名单拦截前端 op)、展示默认 `maskPhone()/maskIdentity()/maskFully()` 脱敏; **导出/打印全脱敏, 消息/审批文本一律不携带敏感字段**。新增含敏感列的表先确认列宽≥密文长度; 生产密钥以生产部署 sysconfig 为准, 勿引用仓库 conf(两者分叉)
- **🔴 客户电话脱敏入库(7表强约束, 2026-12-03)**: `customer.phone` / `customer.companyPhone` / `customerphone.phone` / `customersource.phone` / `customerorigin.phone` / `customeraccount.phone`(customerchance 无自有列经关联覆盖) 一律先按前三后四脱敏(`138****5678`)再经 `SensitiveDataHelper.encryptPhone()` 加密入库(**库中永不落全号**), 业务链路(含 confirm 确认比对/contentHash/查重/留痕)统一按前三后四脱敏口径运行; 等值查询/查重用 `getAllPhoneForms()`(全号+脱敏双时代形态 IN), 库值比对用 `phoneEquals(入参, 库值)`(两侧统一脱敏比对, 四种组合全通)
- **SQL注入防护**: 必须使用参数化查询，禁止字符串拼接
- **权限验证**: 所有接口需验证用户登录状态和操作权限

### 事务管理
- Service层方法必须添加 `@Transactional(rollbackFor = Exception.class)`
- 事务范围尽可能短，避免在事务中进行网络调用

### 工具类优先级
优先使用 `com.fanglin.utils` 包：
- `DateUtil` - 日期处理
- `PoiExcelUtil` - Excel导入导出
- `HttpHelper` - HTTP请求
- `Arith` - 精确数学运算
- `Base64Util` - Base64工具

---

## 数据库操作规范

### 参数化查询
```java
// ✅ 正确
String hql = "from XxxPO where name = :name";
session.createQuery(hql).setParameter("name", name).list();

// ❌ 错误
String hql = "from XxxPO where name = '" + name + "'";
```

### 分页查询
```java
PagingQuery<XxxPO> query = pagingQuery(paging, XxxPO.class);
query.add(query.getCriterion("field", value, "eq"));
query.add(query.getCriterion("otherField", value, "like")).desc("id");
return query.list();
```

### 🔴 统计查询SQL优先（禁止Service层大量for做统计）
- **判断类 / 总数类 → DAO 层 `count*` 方法**（`select count(*)`），禁止拉 list 回 Service 再 for 过滤计数
- **汇总类（金额/数量累计）→ DAO 层 `amount*` / `sum`**（`SELECT SUM(...)`，可用 `SUM(CASE WHEN ...)` 表达正负净额），禁止 for 累加
- Service 层拿到的是**数值结果**（`count.intValue()` / `amount.longValue()`），不是中间数据集
- **豁免**（允许 for）：①带轨迹/流水记录的**写操作循环**（逐行 save+记轨迹）②**业务规则计算**（如多规则类型分支算应得，公式硬塞 SQL 会毁可读性）③**业务编排循环**（扫单逐个调子方法）
- DAO count/amount 实现惯例：原生 SQL + `createSQLQuery` + `BigInteger`/`BigDecimal` 接收，`uniqueResult()`，null 归零（参考 `PlanDaoImpl.countPlan` / `PaymentDaoImpl.balancePayment`）
- 多条件参数化：`setParameterList("asids", asids)` 处理 in 集合；方法名动词用 `count`/`amount` 前缀，对象=DAO 实体，可带 `For目的`（如 `countDecorationActivityItemForLottery`）
```java
// ❌ 错误: Service 层拉列表 + for 过滤计数
int issued = 0;
for (XxxPO po : dao.queryXxxByOrderId(orderId)) {
    if (po.getType() == 0 && states.contains(po.getState())) issued++;
}

// ✅ 正确: DAO 层 count 条件化
int issued = dao.countXxxForLottery(orderId, asids);
```

### 🔴 生产SQL文件存放规范
- **所有生产/变更 SQL 一律放 `sqls/` 目录**，禁止新建 `sql/` 或散放根目录
- 按模块/库分子目录：`sqls/communion/`、`sqls/data/`、`sqls/construction/`、`sqls/customer/`、`sqls/elecsign/`、`sqls/misc/` 等
- 命名：`[序号]_[用途].sql`（序号在该子目录内递增，禁止与已有文件重号）
- 文件头注释必须包含：用途说明、执行前置条件、回滚方式、验证语句
- 幂等优先：INSERT 用 NOT EXISTS 守卫，ALTER 只加列不删改

---

## 配置文件与路径

| 类型 | 路径 |
|-----|------|
| Spring配置 | `conf/ApplicationContext.xml` |
| Struts路由 | `conf/struts.xml` |
| 数据库配置 | `conf/jdbc.properties` |
| 系统参数 | `conf/sysconfig.properties` |
| Maven配置 | `pom.xml` |

### 常用模块路径
- 装饰订单: `src/com/fanglin/decoration/`
- 报价管理: `src/com/fanglin/quotation/`
- 施工管理: `src/com/fanglin/construction/`
- 财务结算: `src/com/fanglin/balance/`
- 主材销售: `src/com/fanglin/sales/`
- 核心组件: `src/com/fanglin/core/`
- 工具类: `src/com/fanglin/utils/`

---

## 参考文档

- **项目知识库**: `docs/KNOWLEDGE_BASE.md` (AI每次对话自动参考)
- **前端架构**: `WebContent/CLAUDE.md`
- **模块文档**: 各模块目录下的 `CLAUDE.md`
- **方法命名规范**: `docs/10-指南手册/METHOD_NAMING_CONVENTION.md` (新增方法/接口必须遵守)
- **查询条件配置**: `docs/10-指南手册/QUERY_CONDITION_GUIDE.md` (页面加查询条件必须遵守:条件规则库注册+页面全名引用+DAO白名单三层)
- **Operation收集关闸SOP**: `docs/10-指南手册/OPERATION_COLLECT_CUTOVER_SOP.md`

---

## 版本

- Java: 1.8
- Spring: 4.3.17.RELEASE
- Struts2: 2.5.16
- Hibernate: 3.6.10.Final
- MySQL: 5.x
- Maven: 3.x
