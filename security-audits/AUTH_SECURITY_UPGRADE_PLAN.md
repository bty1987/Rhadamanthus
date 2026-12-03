# ERP authentication 安全机制升级方案

> 依据:2026-12-03 四轮生产安全排查报告(security-audits/2026-12-03.md)
> 状态:待拍板。全程兼容 Java 1.8 / Spring 4.3 / Struts2 / MySQL 5.6,禁止 1.8 专属 API。

## 一句话结论

authentication 从"自包含加密串 + 静态共享密钥"升级为**三主体三凭证**:人的会话=服务端可吊销随机 Token;服务间=AppId+HMAC 签名;回调=验签。配套一次 AES 密钥轮换让已泄露的存量令牌全体失效。

---

## 1. 病灶清单(全部来自 12-03 排查实证)

| # | 病灶 | 实证 | 根因 |
|---|---|---|---|
| ① | 令牌进 URL/日志 | `authentication=` 在 URL query 中 614,116 次/24h、1,274 接口、7,349 出口 | 前端把令牌拼在 URL;nginx/SLS 全量落盘 |
| ② | 令牌不可吊销、超长有效 | 12-03 事件中 11-22 窃取的 token 11-29 仍可用 | authentication 是自包含加密串,服务端无会话表,改密不踢会话 |
| ③ | 全局静态令牌 | 32 位 `++` 前缀固定值被 3,890 个出口共享、244,218 次/24h(新平台→老ERP接口族) | 新平台持全局常量凭证,一处泄露=全通道沦陷 |
| ④ | 空字面量+内网裸信 | `authentication=null` 字面量 55,974 次/24h | 集成服务器不带票据,靠 IP 信任 |
| ⑤ | 静态密钥挂 URL | requestAuthCode 三变体 29,273 次/24h,`secret=chv6A4…` 明文;供应商小程序 GET 传密码 44 次 | 共享 secret 无服务端签发、无过期 |
| ⑥ | 服务持人口令代登 | 内部服务代登 1,390 个 OC 供应商账号、78,333 次/30天 | 平台侧存供应商明文口令,"服务身份"与"用户身份"未分离 |
| ⑦ | 登录口可自动化攻破 | queryVode 回显验证码;12-03 撞库 9 账号成功 | 验证码可脚本获取、无失败锁定 |
| ⑧ | 免检写接口 | 35 个免认证写接口 ~23,000 次/24h(addSales/addPayment/退款审批等) | operation.through=1 无写操作禁令 |

## 2. 目标机制:三主体三凭证

| 主体 | 凭证形态 | 传输 | 生命周期 | 吊销能力 |
|---|---|---|---|---|
| 人(PC/H5/钉钉/小程序) | 会话随机 Token(`T1-` 前缀 43 字符 base64url) | 仅 HTTP Header `X-Auth-Token` | 滑动 30min + 硬顶 12h(移动端 7 天绑设备指纹) | 服务端查表,即时踢 |
| 服务(新平台/集成服务器/供应商小程序) | AppId + HMAC-SHA256 签名 + 时间戳 + nonce | Header `X-App-Id/X-Timestamp/X-Nonce/X-Signature/X-On-Behalf-Of` | secret 轮换周期 90 天 | 停用 AppId 即断 |
| 第三方回调(支付等) | 回调验签(secret 单独保存,永不传输) | body+signature | — | — |

铁律:**URL query 永不携带任何凭证;服务永不持有自然人口令;免检(through=1)永不覆盖写操作。**

## 3. 具体设计

### 3.1 会话 Token(替换现 authentication 加密串)

发放:`doLogin` 成功后 `SecureRandom` 生成 32 字节随机串,客户端拿 `T1-` 前缀原串;服务端只存 SHA-256 hash:

```sql
CREATE TABLE communion.authtoken (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  token_hash CHAR(64) NOT NULL,
  uid VARCHAR(20) NOT NULL,
  company_id INT NOT NULL DEFAULT 0,
  client_type TINYINT NOT NULL,          -- 0=PC 1=H5 2=小程序 3=钉钉H5 4=服务代理
  login_ip VARCHAR(45),
  ua_fp VARCHAR(64),
  create_time DATETIME NOT NULL,
  last_active DATETIME NOT NULL,
  expire_time DATETIME NOT NULL,
  revoke_flag TINYINT NOT NULL DEFAULT 0,
  revoke_reason VARCHAR(64),
  UNIQUE KEY uk_token (token_hash),
  KEY idx_uid (uid, revoke_flag, expire_time)
);
```

校验:`LoginInterceptor` 中按前缀分流——`T1-` 走新链路(本地缓存 60s TTL + 主库点查兜底,吊销生效延迟≤60s 可接受;读写分离下会话校验禁止走读库);旧加密串走原链路(灰度双轨)。

生命周期参数(拍板):PC 30min 滑动续期、12h 硬顶;移动端 7 天滑动、绑 UA+IP 段指纹,指纹突变即要求重登;登录成功必须重新发 token(防会话固定)。

全踢触发(改密即踢,治病灶②):`changePassword`/`resetPassword`/管理员禁用 → `UPDATE authtoken SET revoke_flag=1, revoke_reason='password_reset' WHERE uid=? AND revoke_flag=0`。这是 12-03 事件缺的关键能力。

异常自动降级:同一 token 24h 内出现 ≥3 个城市级不同 IP 段 → 自动 revoke + 写审计 + 进次日安全日报。

### 3.2 传输治理(治病灶①⑤)

1. 前端 `core.js` ajax 统一封装处注入 `beforeSend: xhr.setRequestHeader('X-Auth-Token', token)`;H5/钉钉/小程序逐端改造,统一封装已覆盖的改一处全局生效。
2. 拦截器灰度期审计:query 串含 `authentication=`/`password=`/`secret=` 的请求记审计日志(不打断),观察量收敛后强切拒绝(新错误码,110 段登记 error.md)。
3. nginx log_format 脱敏(map 正则把 `$args` 中 `authentication|password|secret=` 的值替换为 `***`)——老参数兼容期内日志不再泄密;`/communion/doLogin.do` GET 传密码的供应商页面直接改 POST(44 次/日,量小,立即改)。
4. SLS 侧:对 `request_body` 配置字段脱敏或取消索引(控制台操作,另批);header 化后 body 天然不再含令牌。
5. 密码规则:密码只允许出现在 POST body 且必须为加密形态;禁止任何 GET 通道传密码。

### 3.3 服务间签名(治病灶③④⑥)

新拦截器 `ServiceAuthInterceptor` + operation 表新增档位 `through=3`(服务签名校验):

- 每集成方发 `appId`+`appSecret`(服务端只存 secret 的 hash);请求头:`X-App-Id`、`X-Timestamp`(±300s 窗)、`X-Nonce`(随机串,防重放,服务端 10min 内唯一键去重)、`X-Signature=HMAC-SHA256(appSecret, method+"\n"+path+"\n"+bodySha256+"\n"+timestamp+"\n"+nonce)`。
- "代表用户操作"用 `X-On-Behalf-Of: <uid>` 声明,服务端校验该 appId 的授权代理范围——**服务自己的身份与被代理用户身份分离**,消灭"持 1,390 个供应商口令代登"模式;存量供应商口令从各集成系统回收并轮换。
- 新平台 `++` 全局令牌、集成服务器 `authentication=null` 全部退役:对应接口族(queryMemberByPhone/queryCusDecoration*/queryEcase/ForPlatforPm 系)逐个切 through=3。
- 供应商小程序 requestAuthCode 静态 secret:改为**服务端签发短时授权码**——小程序后端持 appSecret 调 `issueAuthCode`(有效期 300s、一次性),业务请求带该码换会话;三个变体路径(根/communion/platform)收敛为一个,旧路径 410。

### 3.4 校验链收口(治病灶⑦⑧)

- **写操作永不免检**(代码化铁律):拦截器对 POST 且 action 名前缀 ∈ {add,update,delete,batch,submit,cancel,approve,confirm,sign,bind,lock,reset,enable,disable,import} 强制要求有效凭证,through=1 一律不生效;35 个免检写接口逐个改 0/2(另立任务清单,机制先行)。
- 登录口加固:失败计数(uid+IP 维度,DB 计数表)5 次/15min 锁 30min;`queryVode` 修复——验证码服务端生成渲染,永不返回可编程读取的明文(本次攻击者 106 次直取验证码的根)。
- 登录成功重置会话凭证(防会话固定)。

### 3.5 密钥轮换(终局动作,不放在并行期)

生产 sysconfig 的 AES 密钥组(844dd1 组)轮换 = 旧格式令牌全体失效 = 一刀切。**与"全程并行"冲突,故挪至 P4 老机制下线时执行**,作为下线终局三连之一:①删老校验分支 ②through=3 切严格语义 ③密钥轮换+全员重登。并行期对已知活跃泄露面改用**定向轮换**(不伤存量会话):
- requestAuthCode 静态 secret(chv6A4…):单独换值,只影响供应商通道,提前通知改造;
- 新平台 `++` 全局令牌:老 ERP 侧换校验常量+新平台同步改,只影响该通道;
- 9 个被攻破账号:强制改密+P1 全踢机制吊销其被窃 token(P1 的 logininfo 踢除把老格式一并登记)。

## 3.8 并行策略(全程双轨,零中断切换)

**总原则:新机制先并行覆盖、逐通道切换、闸门达标后一次发版下线老机制。**

| 层 | 并行方式 | 下线闸门(全部满足才动) |
|---|---|---|
| 会话层 | 拦截器按 `T1-` 前缀分流:新 Token 查 authtoken 表,旧加密串走原逻辑,互不干扰;登录签发只出 `T1-`,存量老 Token 自然过期(硬顶 12h/移动端 7 天) | SLS 连续 7 天"老格式认证串使用量=0" |
| 免登通道 | 钉钉/微信小程序签发点直接切 `T1-`(免登每次打开重新签发,用户无感,无存量包袱);供应商小程序/新平台的新签发接口(issueAuthCode/jumpCode/HMAC)先上线开白,老通道继续可用,三方按自己排期逐个接入 | 该通道老方式调用量=0 连续 7 天 |
| 服务间 | **through=3 并行期=宽容语义**(HMAC 或老凭证任一通过);接入完成后**一次发版改严格语义**(仅 HMAC)——语义切换只改拦截器代码不动 operation 数据 | 该接口族全部调用方在"已接入"清单内 |
| query 传参 | 只审计不拒绝(灰度观察) | query 中凭证出现量=0 连续 7 天 |

**下线动作 = 一次发版 + 一个晚间**(删老分支 + through=3 严格化 + AES 密钥轮换,全员重登一次)。

**并行期纪律**:
- 硬时限 4 周:并行是过渡不是常态,超期未达闸门的通道升级到用户拍板(强切或延期);
- 日报加"新旧凭证使用量看板"(T1- 采用率/老参数残留/各老通道调用量),收敛进度透明;
- 双轨代码拦截器前缀分流必须干净,新老校验互不依赖,防"下线老分支连带断新链路"。


### 3.6 审计与监控闭环

authtoken 表天然产出:活跃会话数/单用户会话数/token 异地使用;接入每日安全日报(已固化的排查提示词 P5/P7 项):revoke 事件、异地降级事件、`T1-` 采用率、旧参数残留量四个指标周收敛。

## 3.7 三方免登通道对照(免登能力全保留,签发方式收口)

| 免登通道 | 现状机制 | 新方案下 | 调整量 |
|---|---|---|---|
| 钉钉 H5 | dd authCode → 后端校验 → 签发 authentication | **链路保留**,签发点改 `T1-` Token(client_type=3,移动端 TTL);前端 token 从"拼 URL 参数"改 Header/内存持有 | 小(P2 随双轨一起改) |
| 微信小程序 | wx.login → code2session → openid 绑定 → 签发 | **链路保留**,签发点改 `T1-`;小程序 request 天然支持 header | 小 |
| 供应商小程序 | requestAuthCode 静态 secret(病灶⑤) | 改 appSecret→`issueAuthCode`(300s 一次性)或 HMAC+`X-On-Behalf-Of`;静态 secret 轮换作废,旧路径 410 | 中(P3 必改) |
| 新平台→老ERP 数据调用 | 全局 `++` 静态令牌 / `authentication=null`(病灶③④) | 改 AppId+HMAC 签名(P3 主目标) | 中 |
| 新平台→老ERP 页面跳转免登 | 持密钥自造 authentication / xlogin.html | 改**一次性 jumpCode**:新平台后端(持 appId)调 `issueJumpCode(uid,target,ttl=60s,一次性)` → 浏览器带 code 跳 `xlogin.do` → 校验换发 `T1-` 会话 → Header 会话;一次性短时码进 URL 无害 | 中(P3) |
| 各方持密钥自造令牌 | 844dd1 组密钥散布于三方 | **机制性关闭**:密钥只存老 ERP 服务端,任何外部系统不再能自签令牌 | 退役 |

免登"体验"不变(用户打开即进),变化全在凭证签发与传输方式;被消灭的是长期静态凭证。

### 3.7.1 🔴 P0 密钥轮换的连带影响(补充)

轮换 844dd1 组密钥会使**所有"持密钥自造串"的三方免登同时断线**(新平台跳转、OC 代登 78,333 次/30天、集成服务器 authentication=null 的若依赖解密侧同样断)。因此 P0 前必须先从 SLS 盘点**三方免登依赖清单**:
- xlogin.html / xlogin.do 调用方聚合;
- requestAuthCode 三变体的调用方(userId+出口);
- `++` 前缀令牌与 `authentication=null` 的调用方接口族。
逐个拍板:①提前接新签发接口 ②临时白名单(through 或 IP 例外,标注到期) ③接受中断(无人认领的)。轮换公告中明示免登系统改造时间表。

## 4. 分阶段落地


| 阶段 | 内容 | 改动面 | 耗时 |
|---|---|---|---|
| **P0 止血(定向,零中断)** | ① nginx log 脱敏 map ② SLS request_body 脱敏/去索引 ③ **定向轮换**:requestAuthCode secret + 新平台 `++` 令牌(仅这两个通道受影响,提前通知) ④ 9 账号强制改密 ⑤ SLS 盘三方免登依赖清单 | 运维配置+两个定向凭证 | 当天 |
| **P1 登录口(小改)** | doLogin 失败锁定 + queryVode 修复 + 改密全踢(老格式一并登记 logininfo 踢除) + communion/doLogin GET 改 POST | 后端 approval/communion 模块 | 1~2 天 |
| **P2 会话双轨上线** | authtoken 表 + 拦截器 `T1-` 分流(**老链路原样保留**) + 登录签发出 `T1-` + core.js header 化 + query 传参审计日志 + 钉钉/微信小程序签发点切 `T1-` | core + communion + 前端各端 | 3~5 天 |
| **P3 服务签名并行接入** | ServiceAuthInterceptor + through=3(宽容语义) + issueAuthCode/jumpCode 上线开白 + 供应商小程序/新平台/集成方逐个接入 + 供应商口令回收轮换 | 后端 + 各集成方 | 1~2 周 |
| **P4 收口+老机制下线** | 闸门达标后一次发版:删老校验分支 + through=3 切严格语义 + **AES 密钥轮换(全员重登)** + query 传凭证强拒 + through=1 写接口清零 + 异地降级上线 | core + operation 表 | 1 周 |

## 5. 风险与代价(如实)

- **全员掉线一次**:P0 密钥轮换的既定代价,选晚间低峰,提前全员公告。
- **客户端覆盖是最大工作量**:钉钉 H5/小程序若存在绕过统一封装的散装 ajax,需逐个排查;漏改端在灰度期靠审计日志暴露,不强切不炸。
- **并行期风险**:并行=攻击面保留期,老格式与老通道切换完成前仍可用——由三个定向轮换(requestAuthCode secret/`++` 令牌/9 账号改密踢 token)先灭已知活跃泄露面,残留面靠日报看板盯收敛;AES 全局轮换挪到 P4 终局一次做;
- **服务间改造依赖集成方配合**:新平台是独立代码库,签名接入需排期;过渡期全局令牌仍在,P2 的 query 审计会持续暴露其调用量,收敛进度透明。
- **性能**:authtoken 点查走本地缓存+主库,40 万活跃会话量级无压力;HMAC 计算开销可忽略;nonce 去重表需按日分区清理。

## 6. 验收标准

1. SLS 中 `authentication=`/`password=`/`secret=` 在 URL 与 body 的出现量 = 0(连续 7 天);
2. 任何一次改密/禁用后,该用户存量会话 60s 内全部失效(可注入验证);
3. 免认证写接口 = 0(写操作全部要求有效凭证);
4. 供应商口令零存量于集成系统(以集成方清单签字确认为准);
5. 每日日报新增四指标(token 采用率/revoke 量/异地降级量/旧参数残留量)连续两周绿。
