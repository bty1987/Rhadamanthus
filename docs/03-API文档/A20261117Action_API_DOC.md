# A20261117Action 对外接口调用说明

> 模块: seiya (上方系统定额补数端点)
> 版本: 1.0
> 日期: 2026-11-21
> 变更: v1.0 双端点首发（syncNormriceItem 工费定额 / syncNormoodItem 辅料定额），2026-11-18 模型修正后实例层直存。

---

## 一、接口概述

`A20261117Action` 提供以下两个**触发式补数**接口，供上方系统按装修单触发 ERP 定额数据补全：

| 接口 | 路径 | 用途 |
|------|------|------|
| 工费定额补数 | `POST /syncNormriceItem.do` | 触发 ERP 从三方接口拉取该单**工费定额**（labor-fee），仅补缺落 `data.normrice` 实例行 |
| 辅料定额补数 | `POST /syncNormoodItem.do` | 触发 ERP 从三方接口拉取该单**辅料定额**（auxiliary-material-list），仅补缺落 `data.normood` 实例行 |

**核心语义**：

- ERP 是**触发方也是拉取方**——调用方只传装修单号，ERP 收到后自行调用三方定额接口取数（fl-sync 验签通道），调用方不传定额数据
- **仅补缺**：同单已存在的定额行（工费按施工节点 cnid / 辅料按 nid 占用检查）跳过，不覆盖不重复
- **fail-closed**：三方接口未配置/调用失败/数据为空/数据异常一律中止（不落半批数据），整体事务回滚
- 补数结果可直接被 ERP 下游消费：辅料管控（INIT 即计）、工人工资（工费行走确认流，confirm 后计入工资核算）

## 二、请求约定

### 2.1 基础地址

```text
http(s)://{ERP_HOST}/{接口路径}
```

### 2.2 HTTP 约定

| 项目 | 要求 |
|------|------|
| HTTP 方法 | `POST` |
| 请求 Content-Type | `application/x-www-form-urlencoded` |
| 响应内容 | JSON |
| 响应 Content-Type | 当前 Action 配置为 `text/html`，调用方仍应按 JSON 解析响应体 |

### 2.3 认证参数（必传）

- **`authentication` 必传**，否则返回 110005（登陆超时）
- 值为 ERP 分配的认证串；对应账号将作为补数产生的定额单据（normtion）创建人

### 2.4 前置配置（ERP 管理方执行，见部署清单）

- `communion.systemconfig` 键 `norm.sync.url`（集团行 company=0）：三方定额接口地址
- 键 `norm.sync.enable`（**公司行**，company=公司cid）：该公司启用三方补数
- **未配置开关的公司调用直接返回 count=0（不报错、走 ERP 现有逻辑）**——即本接口对未启用公司是无害空操作

## 三、接口详情

### 3.1 工费定额补数 - syncNormriceItem

**接口路径**: POST /syncNormriceItem.do

**业务规则**（单事务）：

1. 装修单存在性校验（140013）
2. 公司开关检查：未配置 `norm.sync.enable` → 静默返回 count=0
3. 默认报价判断（200003；报价可无明细但单据必须存在，normtion/定额行均以 qid 锚单）
4. 定额单据头（normtion）不存在则创建
5. 调三方工费定额接口取数（fail-closed：200132/200133/200134/200135）
6. 数据解析 + 字典校验（cnid 查不到施工节点字典即中止 200135）
7. **仅补缺落行**：该单 type=3 定额行已占用同 cnid 的跳过；新行 = 工费附加确认流（confirm 后计入工资核算）、trannum=0 总额行（salary=amount 厘，num=0，与 ERP 原生兼容不乘工程量）

#### 请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| authentication | String | 是 | ERP 分配的认证串 |
| orderId | String | 是 | 装修单号（即上方系统 erpOrderCode） |

#### 请求示例

```
POST /syncNormriceItem.do
Content-Type: application/x-www-form-urlencoded

authentication=xxx&orderId=FL1812310023
```

#### 响应示例

```json
{
  "errorCode": 0,
  "errorMsg": null,
  "count": 3
}
```

- `count`: 本次实际补插的定额行数；**0 = 无缺行可补**（已补过 / 未启用公司 / 三方无该单数据）

#### 错误码

| 错误码 | 说明 |
|--------|------|
| 110005 | 登陆超时（authentication 未传/无效） |
| 140013 | 装修单不存在 |
| 200003 | 报价不存在 |
| 200132 | 三方定额接口未配置（norm.sync.url 缺失） |
| 200133 | 三方定额接口调用失败 |
| 200134 | 三方定额数据为空 |
| 200135 | 三方定额数据异常 |

---

### 3.2 辅料定额补数 - syncNormoodItem

**接口路径**: POST /syncNormoodItem.do

**业务规则**：与 3.1 同构，差异点——

- 三方数据源为辅料定额（auxiliary-material-list）
- 占用检查按 nid（辅料字典）维度
- 落行口径：normtype=0 / normnum=storenum=quantity 毫（辅料管控 INIT 即计）

#### 请求参数 / 响应 / 错误码

与 3.1 完全一致（orderId 为唯一入参，count 为补插行数）。

---

## 四、调用方实施要求

1. **触发时机**：上方系统报价定稿/定额数据变更后触发；两接口相互独立可分别触发。
2. **幂等与防重**：接口本身仅补缺语义，**重试安全**——已补过的行跳过（工费按 cnid / 辅料按 nid），返回 count=0 表示无缺行。
3. **fail-closed 提示**：200132~200135 均为中止类错误，重试前需确认三方数据/配置已就绪（非瞬时错误时联系 ERP 管理方排查）。
4. **公司开关**：未启用公司返回 count=0（非错误）；需启用时由 ERP 管理方按公司插入 `norm.sync.enable` 配置行。
5. **事务边界**：单次调用整体事务，失败全回滚；调用方记录请求流水，不要仅凭网络超时判断服务端未执行。
6. **URL 编码**：表单值含特殊字符时须 URL 编码（UTF-8）。

## 五、部署清单（ERP 管理方）

```sql
-- 1. operation 登记（through=2 免登通用；moduleId=6 沿 NERP 系列；完整脚本见 sqls/communion/47_norm_sync_operation_systemconfig.sql）
INSERT INTO communion.operation (moduleId, name, operation, through, type, status, system, logFlag)
SELECT 6, 'syncNormriceItem', 'syncNormriceItem', 2, 2, 0, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'syncNormriceItem');

INSERT INTO communion.operation (moduleId, name, operation, through, type, status, system, logFlag)
SELECT 6, 'syncNormoodItem', 'syncNormoodItem', 2, 2, 0, 1, 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.operation WHERE operation = 'syncNormoodItem');

-- 2. 三方接口地址（集团行，值按实际环境配置）
INSERT INTO communion.systemconfig (`group`, `key`, `value`, `company`, `comment`)
SELECT 'norm', 'norm.sync.url', 'https://{三方定额接口地址}', 0, '三方定额补数接口地址' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'norm.sync.url' AND company = 0);

-- 3. 启用公司（逐公司插入，未插公司调用返回 count=0）
INSERT INTO communion.systemconfig (`group`, `key`, `value`, `company`, `comment`)
SELECT 'norm', 'norm.sync.enable', '1', {公司cid}, '启用三方定额补数' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM communion.systemconfig WHERE `key` = 'norm.sync.enable' AND company = {公司cid});
```

**上线顺序**: 47 号 SQL → `fanglin-seiya-8.3.031.jar` 热替换重启。零 DDL、零前端。

**部署后探活**: `GET /syncNormriceItem.do?orderId=` 应返回 `{"errorCode":110005,"errorMsg":"登陆超时"}`（接口已注册、闸门生效），而非 404。

## 六、相关代码

| 文件 | 路径 |
|------|------|
| Action | src/com/fanglin/seiya/action/A20261117Action.java |
| Service接口 | src/com/fanglin/seiya/service/A20261117Service.java |
| Service实现 | src/com/fanglin/seiya/service/impl/A20261117ServiceImpl.java |
| 部署SQL | sqls/communion/47_norm_sync_operation_systemconfig.sql |
| 错误码登记 | docs/03-API文档/API/error.md (200132~200135) |
| 设计与实施记录 | docs/01-方案设计/定额数据接口补充评估方案.md §7 |
