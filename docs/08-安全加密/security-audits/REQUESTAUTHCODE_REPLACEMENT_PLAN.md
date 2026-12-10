# requestAuthCode 免登通道平替方案

> 依据:2026-12-03/04 P0 安全事件四轮排查报告 + authentication 升级方案(AUTH_SECURITY_UPGRADE_PLAN.md, 已落码 8190800b7..230899cd0)
> 范围:`Rhadamanthus`(ERP 后端) + `Ding`(钉钉三端) + `Wechat`(微信小程序) + 内部自调 + 外部边界
> 状态:**已评估(2026-12-04)**。评估结论见 §0;§6 六项决策已按安全优先拍板;按 §8 顺序实施,全程并行零中断。

---

## 0. 评估结论(2026-12-04 代码核对)

方向成立:一步签发 T1- 是消除前端静态密钥的正解。但对照代码有 **2 个切换前置阻断项**(不修则阶段 B 一切即出故障或新增泄露面)与若干口径修正,已并入下文各节,索引如下:

| # | 级别 | 问题 | 处置 | 落点 |
|---|---|---|---|---|
| E1 | 🔴 阻断 | 拦截器默认分支对所有凭证执行 `isOverTime(cookieOvertime)`(AccessInterceptor L237, 缺省 120min),T1- 的 updateTime=last_active → **移动端 T1- 实际闲置 120min 即掉线**,与令牌表 7d 滑动/30d 硬顶口径冲突;而现网 requestAuthCode 老票在 `factory.token.timeout=-1` 时带 TIMEOUT 豁免永不闲置过期 → 阶段 B 一切钉钉/小程序用户 2h 闲置即被踢 | T1- 的闲置/硬顶由 authtoken 表权威判定,拦截器对 T1- **跳过** isOverTime(老串不变) | §4.1、§8 序 2.5 |
| E2 | 🔴 阻断 | 内部自调"本地签发"每次调用新签一枚 CLIENT_PROXY 令牌:按现 `issue()` 非 PC 一律 7d 滑动/30d 硬顶,且令牌拼进 GET URL 进 nginx/SLS 日志、用后不吊销、逐次累积 → 新增一批长效可用的泄露凭证 | PROXY 令牌**硬顶 5min、用后 finally 吊销**、改 POST 传参 | §4.1、§5 |
| E3 | 🟡 口径 | 内部自调的令牌目标是 `platform`(resetPassword)与 `systemConfig(server)` 任意 war(Assassin),**不是** communion | 部署检查单覆盖全部目标 war 均已部署认证 jar | §4.1 注、§8 |
| E4 | 🟡 口径 | D1 可由代码部分判定:AESHelper 输出 base64,`AES("baitianyu")`=16 字节=24 字符 base64 即 `chv6A4…` 形态;`0C7134…`(32 hex)按 base64 解码为 24 字节、非 16 倍数 → **现版校验必然失败**;本仓仅 wecom.html(ddf132a97 新增、企微配置空占位)使用 → 企微链路从未打通 | 企微直接一步签发不设兼容期;Ding 侧 hex 形态链路同样判定为"现版已失效",SLS 只做确认 | §1.2、§6 D1 |
| E5 | 🔴 隐患 | requestAuthCode 用 `authKey` 解 secret,与会话老串同 key。一旦按升级方案 §3.5/P4 将 `authKey` 配成异于 `encryptKey` 的值,所有硬编码 `chv6A4` **瞬间失效** = 一次无预告的 D2 轮换 | 阶段 D 关闸前**禁止配置 authKey**;关闸即停 baitianyu,届时再配 authKey 正好兼作轮换 | §6 D2、§7 |
| E6 | 🟡 口径 | requestAuthCode 已记 `AUTHCODE` 登录日志(LoginAction L359, Phase 8),"补齐审计盲区"不成立,验收第 4 条无法区分新旧通道 | 新增 operateType `DINGTALK`/`WECOM`/`WXAPP` | §5、§10 |
| E7 | 🟡 口径 | wx.login 的 code 一次性,`makeSession` 遇重复 code 抛 910116,"用缓存的 wx code"不可行;`queryPuser` 不在本仓 | 每次重新 wx.login;loginByWeChatCode 服务端直查 puser(实施前定位其 war/表) | §3.3、§4.4 |
| E8 | 🟡 语义 | `changeAuthCode`/`updateAuthCode` 对 T1- 入参仍返回老串 → 移动端切公司/解锁后静默降级为老票,失去可吊销性 | 兼容期接受;阶段 D 前改为 T1- 入参返回 T1-(换公司=吊销旧令牌+签新令牌) | §7 |
| E9 | 🟡 运维 | 每次免登签一枚令牌,兼容期老客户端还会多签一枚不用的 → authtoken 行持续增长 | 补定时清理:`expire_time < now-7d` 或 `revoke_flag=1 且 >7d` 删除 | §8 |

---

## 一句话结论

`requestAuthCode.do` 的唯一正解平替是**消除"第二步换票"、改为"服务端一步签发 T1-"**:凡是靠三方一次性 code(钉钉/企微/微信)已验明身份的入口,由服务端在返回用户信息的同时直接签发可吊销 T1- 令牌,前端 JS/小程序里**全部硬编码的 `code=baitianyu` + 静态 secret 彻底删除**;后端内部自调改本地签发;外部后端服务走 through=5 HMAC。

---

## 1. 病灶:同一种错误架构,散布在三个仓库

现状所有免登都是"两步拆开",第二步的钥匙写死在前端:

```
Step1: 客户端拿三方一次性code → queryDDUserInfo.do / queryWecomUserInfo.do / makeSession.do+queryPuser.do
       服务端只返回 userId(不发票)
Step2: 客户端拿 userId + 硬编码的(code, secret) → requestAuthCode.do → 换任意 userId 的 authentication
```

**Step2 的 (userId, code, secret) 三元组缺一不可,但 code/secret 静态写在前端 = 任何拿到 JS 的人可冒充任意员工(含 root)换票**。12-03 日报实证:该 secret 已散落数十个出口 IP 的全链路访问日志,台湾线路持 OC 会话连续 8 天。

### 1.1 调用方全量清单(代码实证)

| # | 调用方 | 仓库/文件 | Step1 链路 | 硬编码密钥形态 |
|---|---|---|---|---|
| 1 | 钉钉 Vue 新版 | Ding/Vuer/src/services/dingtalk.ts L166-190 | `queryDDUserInfo.do`(dd authCode) | `code=baitianyu, secret=0C7134...(32位hex, config.ts L23-24 + runtime-config.js)` |
| 2 | 钉钉旧 H5 | Ding/Public/utils/dingding.fl L108-116 | 同上 | 同上(dingding.fl L114) |
| 3 | 钉钉小程序 | Ding/Applet/app.js L39-46 | 同上 | `code=baitianyu, secret=chv6A4...(base64)` |
| 4 | 企微免登页 | Rhadamanthus/WebContent/wecom.html L42-47 | `queryWecomUserInfo.do`(企微OAuth code) | `secret=0C7134...`(同#1) |
| 5 | 微信员工小程序 | Wechat/Office(app.js + 7 页面) | `makeSession.do`+`queryPuser.do`(wx code→unionId→puser.userId) | `secret=chv6A4...`(Office/app.js L117-118) |
| 6 | 微信商城小程序 | Wechat/Store/app.js | 同上(商城用户链) | 同上 |
| 7 | ERP 内部自调① | personel/UserServiceImpl.java L1017(resetPassword 发短信) | 无(纯服务端) | sysconfig `tokenkey`/`tokensecret`,**secret 明文进 GET URL** |
| 8 | ERP 内部自调② | information/AssassinServiceImpl.java L43(proxy 代理) | 无(纯服务端) | 同上 |
| 9 | 外部供应商小程序/新平台 | (不在三仓,12-03 日报 OC 高频重登源) | 自有 | 未知(依赖盘点) |

### 1.2 🔴 实施前必须核对的版本差异

两处调用方用了**两种 secret 形态**:`0C7134...`(32 位 hex,疑似 `MD5(code)` 口径)与 `chv6A4...`(base64,即 `AES(code, encryptKey)` 密文口径);而当前 `LoginServiceImpl.requestAuthCode`(L69)只做 AES 比对。**两者不可能同时通过现版校验** → 5.23 communion 线上 war 可能存在 MD5 分支的老版本代码,或部分调用方实际已失效。
**实施第一步:先在 5.23 核对部署 war 版本行为,确认哪条链真实活着**(SLS 按 secret 值前缀分桶统计即可,只读)。

> **代码核对结论(E4)**:现版 `AESHelper` 为 AES/CBC + base64,`chv6A4…`(24 字符 base64)正是 `AES("baitianyu")` 形态,可通过;`0C7134…`(32 hex)base64 解码得 24 字节,非分组长度整数倍,**解密必抛异常 → 现版必败**。故:企微(#4)从未打通,可直接一步签发;Ding #1/#2 若线上确为 hex 形态则同样已失效(用户可能靠其他路径登录),SLS 只需确认"hex 前缀成功数=0",不阻塞实施。若 SLS 显示 hex 有成功调用,说明 5.23 跑的是老版 war,需先把该节点升级到现版再继续。

## 2. 目标机制:一步签发 T1-

```
客户端(一次性三方code) → 免登接口(queryDDUserInfo.do / queryWecomUserInfo.do / loginByWeChatCode.do)
  → 服务端: 验code拿userId → 校验在职 → authTokenService.issue(T1-) → 记登录日志
  ← { errorCode:0, user:{...}, authentication:"T1-xxxx" }
```

- T1- 走既有 `communion.authtoken`(68 号 DDL 已落),**可吊销、滑动续期、硬顶过期、改密即踢**;
- 复用已落码的 `AuthTokenService.issue(...)`(8190800b7),不新增任何密钥;
- 静态密钥三仓全部删除,`factory.token` 的万能码停用后,冒充任意人换票的通道物理消失。

## 3. 接口契约

### 3.1 `queryDDUserInfo.do`(改造,向后兼容)

```
POST  code=<钉钉一次性authCode>&company=<company>          (不变)
响应  { errorCode:0, user:{userid,...},                    (不变)
        authentication:"T1-xxxx" }                         (🆕 新增字段)
```

老客户端忽略新字段,行为不变 → **100% 向后兼容**。

### 3.2 `queryWecomUserInfo.do`(改造,向后兼容)

同上,响应新增 `authentication`。

### 3.3 `loginByWeChatCode.do`(🆕 新增,微信小程序一步免登)

```
POST  code=<wx.login一次性code>&company=<company>
服务端: makeSession→openId/unionId → queryPuser(unionId)→userId → 校验在职 → issue(T1-)
响应  { errorCode:0, user:{userId, unionId}, authentication:"T1-xxxx" }
```

合并 Office 现在的 3 步(makeSession→queryPuser→requestAuthCode)为 1 步。

- wx.login 的 code 一次性,且 `makeSession` 对重复 code 抛 910116 → 客户端**每次调用前重新 wx.login**,不得缓存 code(E7);
- unionId 只取微信 jscode2session 的服务端返回值,**不接受客户端传入的 unionId/userId**;
- `queryPuser` 不在本仓:实施前定位 puser 所在 war/表,由本接口服务端直查(跨库只读),不再走 HTTP 互调;
- unionId 未绑定员工 → 返回 user 但**不签发**(errorCode 非 0),不得回退到任何静态密钥路径。

### 3.4 `issueServiceToken.do`(🆕 新增,P3 外部服务通道,可延后)

```
POST  Header: X-App-Id/X-Timestamp/X-Nonce/X-Signature(HMAC-SHA256, through=5 验签)
      Body: userId=<被代理用户>
服务端: 校验 appId 代理范围 → issue(T1-, CLIENT_PROXY_INT)
```

取代外部服务对 requestAuthCode 的依赖;未接入的外部服务继续走老通道直至切完。

## 4. 分调用方改造明细

### 4.1 Rhadamanthus 后端(4 文件改 + 1 接口)

| 文件 | 改动 |
|---|---|
| `core/interceptor/AccessInterceptor.java`(**E1,阶段 A 必带**) | 默认分支 `isOverTime(cookieOvertime)` 判断前加条件:凭证为 T1-(`AuthResolver.resolveRaw(request)` 以 `T1-` 开头)时跳过——T1- 的滑动/硬顶已在 `AuthTokenServiceImpl.resolve` 按客户端类型判定;老串行为不变 |
| `factory/service/impl/AuthTokenServiceImpl.java`(**E2**) | `CLIENT_PROXY_INT` 单列:硬顶 5min、滑动 5min;其余类型不变 |
| `common/LoginService.java` + `LoginServiceImpl` | 🆕 `issueTokenForUser(userId, clientType, operateType, ip, ua)`:查用户→校验在职(STATUS_ONJOB_INT)→`authTokenService.issue`→`recordLogin(operateType=DINGTALK/WECOM/WXAPP)`(E6);userId **只接受服务端由三方 code 换得的值**;`requestAuthCode` 保留不动(兼容期) |
| `common/DoginAction.java` | `queryDDUserInfo`/`queryWecomUserInfo` 在服务端拿到 user 后追加调 `issueTokenForUser(user.userid, CLIENT_H5_INT, …)`,`setAuthentication(token)`;三方 code 校验失败/查无员工/非在职 → 不签发,不返回 authentication 字段 |
| `wechat/WeChatAppAction.java`(或新 Action) | 🆕 `loginByWeChatCode.do`:合并 makeSession+queryPuser+签发;微信模块需注入 common 的 LoginService(跨模块依赖,common jar 先行) |
| `personel/UserServiceImpl.java` L1017 + `information/AssassinServiceImpl.java` L43 | 内部自调改**本地签发**:注入 AuthTokenService 直接 issue(T1-, CLIENT_PROXY_INT),删 `HttpUtil.httpGet(requestAuthCode...+secret)`;**调用结束在 finally 中 `authTokenService.revoke(token, "proxy-done")`**(E2);令牌改放 `X-Auth-Token` 头或 POST body,不拼 GET URL(防进访问日志) |

> 注(E3 修正):内部自调的令牌**发往的是目标业务 war**——resetPassword 发往 `systemConfig("platform")`,Assassin 发往 `systemConfig(server)`(任意配置的服务),**不是** communion。authtoken 表在 `communion` catalog、同库共享,签发侧 war 需能写 communion 库,目标 war 必须已部署认证 jar 才认 T1-;部署检查单逐个核对。`tokenkey`/`tokensecret` 配置在两处改造上线后退役。

### 4.2 Ding 仓库(5 处)

| 文件 | 改动 |
|---|---|
| `Vuer/src/services/dingtalk.ts` | 删 `requestAuthentication()`(L166-190),`initDingTalk` 直接取 `queryDDUserInfo` 响应的 `authentication`;`queryDingUser` 的响应类型补 authentication 字段 |
| `Vuer/src/services/config.ts` + `public/runtime-config.js` | 删 `authCode`/`authSecret` 两行 |
| `Vuer/src/services/login.ts` | 顺手加固:`updateLoginInfoForAuthentication` 从 **GET(URL 携带令牌)** 改 POST body |
| `Public/utils/dingding.fl` | 删内层 requestAuthCode ajax(L108-137),`_config.authentication = data.authentication` |
| `Applet/app.js` | 删内层 requestAuthCode 请求与硬编码 `chv6A4...`,直接取 `user.data.authentication` |

### 4.3 Rhadamanthus WebContent(1 文件)

| 文件 | 改动 |
|---|---|
| `wecom.html` | 删 `requestAuthentication()` 与硬编码 secret,`requestUser` 成功回调直接 `entry(data.authentication)` |

### 4.4 Wechat 仓库(11 处)

| 文件 | 改动 |
|---|---|
| `Office/app.js` | `requestAuthCode(userId, callback)` 函数体改为:**每次重新 wx.login** 取 code → 调 `loginByWeChatCode.do`(E7,不可缓存 code),删硬编码密钥;入参 userId **忽略**(以服务端换得的为准);签名保持 `(userId, callback)` 不变,**7 个页面调用点零改动** |
| `Office` 其余 7 文件(index/index、v2/index、v2/login、accessories×2、occessories×2) | 零改动(都经 app.requestAuthCode 包装) |
| `Store/app.js` | 单独改:商城用户**不应持员工票**——见 §6 D5 拍板:muser 查/建改走服务端 wx code 绑定的会员专用接口,本批删硬编码密钥 |

### 4.5 范围边界(不在本方案)

- 外部供应商小程序(OC 账号高频重登源):代码不在三仓,只能靠"接口新增字段兼容 + 催发版",或下线 requestAuthCode 后自然断(切前必盘 SLS 依赖清单,见 §7);
- `SecretServiceImpl.OXCKSFRD`(hades 全公司票):服务端内部签发,不经 requestAuthCode,属独立治理项,不在本方案。

## 5. 关键安全语义(全部复用已落码设施)

| 语义 | 实现 |
|---|---|
| 身份可信 | 三方一次性 code 服务端验票,客户端不再自报 userId(Office 扫码链的 `res.result.substr(14)` 自报 userId 见 §6 D6) |
| 在职校验 | issueTokenForUser 统一校验 STATUS_ONJOB_INT,停用账号即免登失效 |
| 令牌生命周期 | T1-: 移动端滑动 7d/硬顶 30d(CLIENT_H5/CLIENT_MINI),**由 authtoken 表唯一判定,拦截器不再叠加 cookieOvertime(E1)**;代理 CLIENT_PROXY 硬顶 5min、用后即吊销(E2);改密/禁用全踢(authrevoke+authtoken,已落码) |
| 审计可区分 | requestAuthCode 已记 AUTHCODE(Phase 8);一步签发记 `DINGTALK`/`WECOM`/`WXAPP` 新类型(E6),新旧通道在 loginlog 可分别计数,作为阶段 D 关闸依据 |
| 密钥域隔离 | 阶段 D 前不配置 `authKey`(E5),避免静态 secret 被动失效;关闸后配置 `authKey` 兼作会话密钥轮换 |
| 防重放 | 三方一次性 code 本身一次性;requestAuthCode 兼容期已有 IP 限速兜底 |
| 传输加固 | login.ts GET→POST;后续 P4 core.js header 化统一走 X-Auth-Token |

## 6. 决策点(已拍板, 2026-12-04, 安全优先)

原则:静态 secret 已在数十个出口 IP 实证泄露、可冒充任意员工(含 root)→ **压缩暴露窗口优先于便利性**;但不做任何会让自有端在未切换前断线的动作。

| # | 决策 | 拍板 | 理由 |
|---|---|---|---|
| D1 | 两种 secret 形态的线上行为 | **按现版 AES 口径实施**;hex 形态已由代码判定必败(E4),企微直接一步签发无兼容期;SLS 仅确认"hex 前缀成功数=0",不阻塞 | 代码可证,不需等核对;若 SLS 反证有成功,先升级该节点 war |
| D2 | 兼容期是否立即轮换 secret | **不立即轮换,但收窄**:①requestAuthCode 签出的老票**去掉永久豁免**(`timeout=-1` 不再映射 TIMEOUT_INT,统一正常超时),被盗用的票 2h 闲置即失效——以 sysconfig 开关 `authcodeNoPermanent` 控制、默认关,**测试环境确认钉钉三端/小程序遇 110005 会自动重新免登后再开**(不确认不开,防长时间挂页的用户被踢);②阶段 B 自有端切完即启用 D7 特权拒签;③阶段 D 前禁止配置 `authKey`(E5),关闸当天停 baitianyu 并配置 authKey 兼作轮换 | 立即轮换会断全部未切端;①在自有端能自动重新免登的前提下无感,却把泄露票从"永久"降为"2h" |
| D3 | requestAuthCode.do 处置节奏 | **三段**:兼容期保留→归零后 `factory.token` 停用 baitianyu→action 改 410;**硬时限**:自有端全部切完后 2 周内必须关闸,不因外部方未切而无限延期(外部方按 D6 走 HMAC 通道) | 防"兼容期"变永久后门 |
| D4 | Office 扫码链 substr(14) 自报 userId | **本批一起改**:扫码内容只携带一次性 loginFlag,userId 由服务端根据当前小程序 T1- 会话确定;旧扫码链随 requestAuthCode 关闸一并失效 | requestAuthCode 关闸后旧链本就断;自报身份是同类缺陷,不留尾巴 |
| D5 | Store 商城小程序持员工票查/建 muser | **本批断开**:新增会员专用接口(服务端 wx code→unionId 绑定 muser,只能读写本人 muser),Store 删硬编码密钥;**任何情况下不给 Store 签员工 T1-** | 面向公众的小程序包里带员工换票密钥,是本次泄露的高概率源头 |
| D6 | issueServiceToken.do(HMAC 通道)是否本批落 | **本批不落码,阶段 C 盘点出外部依赖后再落**;若盘点结果为零则永不落 | 不为不存在的调用方新增攻击面 |
| D7 | 🆕 兼容期特权账号拒签 | 自有端切完后,requestAuthCode 对 **root/系统管理员角色及 sysconfig `authcodeDenyUsers` 名单**直接拒绝(110008,不区分原因),并告警 | 兼容期剩余的只有外部调用方,不应需要特权账号;直接封住"冒充 root"这一最大危害面 |

## 7. 并行兼容与退场路径

```
阶段A 后端先发(零影响): 68DDL + 认证 jar 同批(communion/platform 六节点, 含 E1 拦截器修正 + E2 PROXY 短时令牌) → queryDDUserInfo/queryWecomUserInfo 新增字段, 老客户端无感; D2① 开关随包下发(默认关, 测试确认后开)
阶段B 逐端切换: wecom.html(无兼容期) → Ding(Vuer重编+Public+Applet) → ERP内部自调2处(personel+information jar) → Wechat Office(含 D4 扫码链) + Store(D5 会员接口) 发版; 自有端切完即启用 D7 特权拒签
      注: 切换期移动端切公司/解锁仍会把 T1- 换回老串(E8), 阶段 D 前改为 T1- 入参返回 T1-
阶段C 外部协调: SLS 盘 requestAuthCode 调用方清单(userId+IP 分桶) → 供应商/新平台逐个切 issueServiceToken/新增字段
阶段D 关闸: loginlog AUTHCODE 成功数=0 且 SLS 正常调用=0 连续 7 天(硬时限: 自有端切完后 2 周, D3) → factory.token 停用 baitianyu(status=1) → 配置 authKey(E5, 兼作轮换) → action 下线(410)
全程闸门与硬时限沿用认证升级方案 §3.8(7 天归零/4 周硬时限/日报看板)
```

## 8. 部署顺序与发版物

| 序 | 物件 | 依赖 |
|---|---|---|
| 1 | 68 号 DDL(已落盘,含 authtoken/authrevoke/usedsecuritycode/write 列) | 最先 |
| 2 | 认证 10 jar(已打好: core/common/factory/system/personel/log/seiya/market/utils/approval) | DDL 后,六节点同批 |
| 2.5 | **E1 拦截器 T1- 跳过 cookieOvertime + E2 PROXY 5min 硬顶 + D2① 开关(默认关)**(core/factory/common jar) | E1/E2 必须先于序 4/5 生效;可与 2 同批 |
| 3 | 本方案后端改造 → 重打 **common(DoginAction/LoginService)/wechat(personel 若动 UserServiceImpl 则同批)/information(AssassinServiceImpl)** jar | 依赖 2 的 AuthTokenService |
| 4 | Ding 三端(Vuer 重编+Public+Applet)+ wecom.html | 依赖 3 部署完成 |
| 5 | Wechat 小程序发版(应用市场审核期,提前送审) | 依赖 3 |
| 6 | 外部服务切换 issueServiceToken | 依赖 3+P3 落码;阶段 C 盘点为零则取消(D6) |
| 7 | authtoken 过期行清理定时任务(E9) | 随 3 同批 |

**部署检查单补充(E3)**:内部自调的目标 war(`platform` 及 Assassin 配置的每个 `server`)逐个确认已部署认证 jar;签发侧 war 可写 `communion.authtoken`。

## 9. 风险与回滚

| 风险 | 缓解/回滚 |
|---|---|
| 一步接口新增字段导致老客户端异常 | 仅"新增"字段,老客户端忽略;灰度先发 test 环境真机回归钉钉三端+企微免登 |
| communion war 未同步部署致 T1- 不被认 | 部署检查单:六节点 jar 版本一致性核对(68DDL+10jar 同批,已有计划) |
| 微信审核拖期致 Wechat 切换滞后 | 老通道保留期间不受影响;Wechat 是最后关闸前置条件 |
| 供应商小程序不知情被断 | 阶段C 依赖清单盘点先行,盘点前不动 baitianyu token |
| 内部自调改造引回归 | resetPassword 短信链/Assassin proxy 各有 test 环境回归用例;失败即回滚该两文件(独立 commit) |
| 回滚总开关 | T1- 链路异常时:客户端回退老版本包;后端回退 jar 即回到双轨前(authtoken 表无副作用保留) |

## 10. 验收标准

1. 三仓 `grep -r "baitianyu\|chv6A4\|0C7134"` 零命中(前端/小程序无任何静态密钥);
2. SLS 中 `requestAuthCode.do` 正常调用(非 410)连续 7 天 = 0;
3. 钉钉/企微/微信三端免登首登+二次进入+改密后强制重登 全场景真机回归通过;
4. loginlog 出现 operateType=DINGTALK/WECOM/WXAPP 的免登记录,且 AUTHCODE 成功记录随切换归零(E6);
5. 移动端 T1- 闲置 >2h 后再进入仍有效(E1);内部自调后对应 PROXY 令牌 revoke_flag=1(E2);
6. Store 小程序包内无员工换票能力;Office 扫码不再上送 userId(D4/D5);
7. `factory.token` 万能码 status=1 停用后,全站无功能投诉。

## 11. 工作量估算

| 块 | 内容 | 量 |
|---|---|---|
| 后端 | LoginService+DoginAction+WeChatApp 一步接口+2 处内部自调 | 1~1.5 天(含 test 真机回归) |
| Ding | 5 处改造+Vuer 重编 | 0.5 天 |
| Wechat | app.js 包装函数改造+Store 决策落地+送审 | 0.5 天+审核期 |
| D1 核对 | SLS 分桶+5.23 版本核对 | 0.5 天 |
| 收口 | 依赖清单盘点+停 token+下线 | 0.5 天(分布在观察期) |

## 12. 落码清单(2026-12-04, 阶段 A 后端 + wecom.html)

所有新行为均由开关控制、缺省维持现状,随包发布零感知;按下表顺序逐个打开。

| 项 | 代码 | 开关(sysconfig.properties) / 缺省 |
|---|---|---|
| E1 拦截器 T1- 不叠加 cookieOvertime | `AccessInterceptor` 默认分支 | 无开关(仅作用于 T1-,老串不变) |
| E2 PROXY 令牌 5min 硬顶/滑动 | `AuthTokenServiceImpl.hardMillis/slideMillis` | 无开关(仅 CLIENT_PROXY) |
| E2 内部自调本地签发+用后吊销 | `AuthTokenService.issueProxy`(REQUIRES_NEW,跨 war 调用前独立提交)、`revoke` 改 REQUIRES_NEW;`UserServiceImpl.resetPassword`、`AssassinServiceImpl.proxy` finally 吊销 | `authProxyLocalToken` / false |
| 一步签发 | `LoginService.issueTokenForUser`;`DoginAction.queryDDUserInfo/queryWecomUserInfo` 响应新增 `authentication`(只读输出,无 setter 防回显) | 无开关(新增字段,老客户端忽略) |
| E6 审计类型 | `LoginLogPO.OPERATETYPE_DINGTALK/WECOM/WXAPP`(列宽 16 足够) | — |
| D2① 老票去永久豁免 | `LoginServiceImpl.requestAuthCode` | `authcodeNoPermanent` / false |
| D7 特权拒签 | `LoginServiceImpl.isAuthCodeDenied` | `authcodeDenyUsers` / 空(名单恒生效);`authcodeDenyPrivileged` / false(root 用户/角色) |
| E9 过期令牌清理 | `factory/job/AuthTokenCleanupJob`(每天 03:30) | `authTokenRetentionDays` / 7 |
| 企微前端 | `wecom.html` 删 requestAuthentication 与硬编码 secret,直接用响应 `authentication` | —(企微链路此前未打通,无兼容期) |

**开关打开顺序**(不得颠倒):
1. 发版后观察 T1- 登录、钉钉/企微免登返回 `authentication`、loginlog 出现 DINGTALK/WECOM;
2. 逐个确认 `platform` 及 Assassin 用到的每个目标 war 已部署认证 jar → 开 `authProxyLocalToken`,回归"管理员重置密码短信"与 Assassin 代理;
3. 测试环境确认钉钉三端/小程序遇 110005 会自动重新免登 → 开 `authcodeNoPermanent`;
4. 自有端全部切完(且第 2 步已开,否则 root 经 Assassin 代理会被拒)→ 开 `authcodeDenyPrivileged`。

**实现口径说明**:
- 内部自调仍用 GET 把令牌拼进 URL(目标 action 现状只认参数/头,改 POST 需动目标侧),以"5min 硬顶 + 用后即吊销"使日志中的令牌失效,替代原 §4.1 的"改头/POST"表述。
- 钉钉以 `user.userid`、企微以通讯录工号 `work_code` 作 ERP userId(企微原前端误传企微 userid,一步签发已纠正)。
- 钉钉 `getUserInfo` 在 errcode≠0 时仍返回空 user,`issueToken` 对空 userid 直接不签发。

**微信侧(4f7c7d999 + 修订)**:`loginByWeChatCode.do` 已落——unionId 只取微信服务端返回值,`hades.puser` 只取启用绑定(多行取最新),未绑定 910140 / 停用 110004 均记 WXAPP 失败审计;接口登记见 `69_loginbywechatcode_operation.sql`。
**authWriteGuard 前置**:`70_login_family_write_flag.sql` 将登录族(doLogin/phoneAuthCode/requestAuthCode/免登/makeWeChatAppSession/logout 等)标 `write`=0,**开启守卫前必须执行**,否则登录全线 110005。

**未落(依赖仓外信息,阶段 B 再做)**:D4 扫码链、D5 Store 会员接口、E8 切公司返回 T1-、Ding/Wechat 两仓前端改造。

**已知遗留(本方案外)**:`resetPassword` 把新密码明文放在发往 platform 的 GET URL 里(`message.contents`),会进访问日志,建议另立任务改 POST。
