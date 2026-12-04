# requestAuthCode 免登通道平替方案

> 依据:2026-12-03/04 P0 安全事件四轮排查报告 + authentication 升级方案(AUTH_SECURITY_UPGRADE_PLAN.md, 已落码 8190800b7..230899cd0)
> 范围:`Rhadamanthus`(ERP 后端) + `Ding`(钉钉三端) + `Wechat`(微信小程序) + 内部自调 + 外部边界
> 状态:**待评估**。评估通过后按 §8 顺序实施,全程并行零中断。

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
| `common/LoginService.java` + `LoginServiceImpl` | 🆕 `issueTokenForUser(userId, clientType, ip, ua)`:查用户→校验在职(STATUS_ONJOB_INT)→`authTokenService.issue`→`recordLogin(operateType=AUTHCODE)`;`requestAuthCode` 保留不动(兼容期) |
| `common/DoginAction.java` | `queryDDUserInfo`/`queryWecomUserInfo` 在返回 user 后追加调 `issueTokenForUser`,`setAuthentication(token)` |
| `wechat/WeChatAppAction.java`(或新 Action) | 🆕 `loginByWeChatCode.do`:合并 makeSession+queryPuser+签发;微信模块需注入 common 的 LoginService(跨模块依赖,common jar 先行) |
| `personel/UserServiceImpl.java` L1017 + `information/AssassinServiceImpl.java` L43 | 内部自调改**本地签发**:注入 AuthTokenService 直接 issue(T1-, CLIENT_PROXY_INT),删 `HttpUtil.httpGet(requestAuthCode...+secret)`;T1- 落 communion.authtoken 共享表,communion war(已部署认证 jar)的 AccessInterceptor 直接认 |

> 注:内部自调是**跨 war HTTP**(erp→5.23 communion),但 authtoken 表共享 DB,本地签发的 T1- 在 communion war 直接有效 → `tokensecret` 配置退役。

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
| `Office/app.js` | `requestAuthCode(userId, callback)` 函数体改为:调 `loginByWeChatCode.do`(用缓存的 wx code 或重新 wx.login),删硬编码密钥;签名保持 `(userId, callback)` 不变,**7 个页面调用点零改动** |
| `Office` 其余 7 文件(index/index、v2/index、v2/login、accessories×2、occessories×2) | 零改动(都经 app.requestAuthCode 包装) |
| `Store/app.js` | 单独改:商城用户**不应持员工票**——muser 查询/保存改走平台访客通道或 issueServiceToken(见 §6 决策 D5) |

### 4.5 范围边界(不在本方案)

- 外部供应商小程序(OC 账号高频重登源):代码不在三仓,只能靠"接口新增字段兼容 + 催发版",或下线 requestAuthCode 后自然断(切前必盘 SLS 依赖清单,见 §7);
- `SecretServiceImpl.OXCKSFRD`(hades 全公司票):服务端内部签发,不经 requestAuthCode,属独立治理项,不在本方案。

## 5. 关键安全语义(全部复用已落码设施)

| 语义 | 实现 |
|---|---|
| 身份可信 | 三方一次性 code 服务端验票,客户端不再自报 userId(Office 扫码链的 `res.result.substr(14)` 自报 userId 见 §6 D6) |
| 在职校验 | issueTokenForUser 统一校验 STATUS_ONJOB_INT,停用账号即免登失效 |
| 令牌生命周期 | T1-: 移动端滑动 7d/硬顶 30d(CLIENT_H5/CLIENT_MINI),代理 CLIENT_PROXY;改密/禁用全踢(authrevoke+authtoken,已落码) |
| 审计盲区补齐 | 一步签发同步 recordLogin(operateType=AUTHCODE),钉钉/企微/小程序免登首次进 loginlog |
| 防重放 | 三方一次性 code 本身一次性;requestAuthCode 兼容期已有 IP 限速兜底 |
| 传输加固 | login.ts GET→POST;后续 P4 core.js header 化统一走 X-Auth-Token |

## 6. 待拍板决策点

| # | 决策 | 推荐 | 备选 |
|---|---|---|---|
| D1 | `secret=0C7134(hex) 与 chv6A4(base64) 两形态并存`的线上行为核对 | 实施第一步:SLS 分桶统计两 secret 的真实成功调用量+5.23 war 版本核对 | 直接按现版 AES 口径实施(风险:误判老链已死) |
| D2 | 兼容期 `secret` 是否立即轮换 | **不轮换**(轮换=所有未切客户端断,违背全程并行);靠 IP 限速+加速切换+归零停 token | 立即轮换并同批强发全部自有前端(供应商小程序断,需业务确认) |
| D3 | requestAuthCode.do 处置节奏 | 三段:兼容期保留→归零后 `factory.token` 停用 baitianyu→action 改 410 下线 | 直接删 action(不建议) |
| D4 | 微信 Office 扫码链(index/index.js L380 扫码内容 substr(14) 自报 userId) | 本方案先不动(低危:需物理扫码特定内容),列观察 | 一步接口顺带改造:扫码内容只传 loginFlag,userId 服务端定 |
| D5 | Store 商城小程序持员工票查/建 muser | 切独立访客/会员通道(muser 接口开匿名或访客票),本期仅删硬编码密钥断直调 | 维持现状另立任务 |
| D6 | `issueServiceToken.do`(P3 HMAC 通道)是否随本批一起落 | 本批只留接口设计占位,落码随 P3 | 本批一起落 |

## 7. 并行兼容与退场路径

```
阶段A 后端先发(零影响): 68DDL + 认证 jar 同批(communion/platform 六节点) → queryDDUserInfo/queryWecomUserInfo 新增字段, 老客户端无感
阶段B 逐端切换: Ding(Vuer重编+Public+Applet) → wecom.html → ERP内部自调2处(personel+information jar) → Wechat 小程序发版
阶段C 外部协调: SLS 盘 requestAuthCode 调用方清单(userId+IP 分桶) → 供应商/新平台逐个切 issueServiceToken/新增字段
阶段D 关闸: SLS 观察 requestAuthCode 正常调用=0 连续 7 天 → factory.token 停用 baitianyu(status=1) → action 下线(410)
全程闸门与硬时限沿用认证升级方案 §3.8(7 天归零/4 周硬时限/日报看板)
```

## 8. 部署顺序与发版物

| 序 | 物件 | 依赖 |
|---|---|---|
| 1 | 68 号 DDL(已落盘,含 authtoken/authrevoke/usedsecuritycode/write 列) | 最先 |
| 2 | 认证 10 jar(已打好: core/common/factory/system/personel/log/seiya/market/utils/approval) | DDL 后,六节点同批 |
| 3 | 本方案后端改造 → 重打 **common(DoginAction/LoginService)/wechat(personel 若动 UserServiceImpl 则同批)/information(AssassinServiceImpl)** jar | 依赖 2 的 AuthTokenService |
| 4 | Ding 三端(Vuer 重编+Public+Applet)+ wecom.html | 依赖 3 部署完成 |
| 5 | Wechat 小程序发版(应用市场审核期,提前送审) | 依赖 3 |
| 6 | 外部服务切换 issueServiceToken | 依赖 3+P3 落码 |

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
4. loginlog 出现 operateType=AUTHCODE 的新增免登记录(审计盲区消除);
5. `factory.token` 万能码 status=1 停用后,全站无功能投诉。

## 11. 工作量估算

| 块 | 内容 | 量 |
|---|---|---|
| 后端 | LoginService+DoginAction+WeChatApp 一步接口+2 处内部自调 | 1~1.5 天(含 test 真机回归) |
| Ding | 5 处改造+Vuer 重编 | 0.5 天 |
| Wechat | app.js 包装函数改造+Store 决策落地+送审 | 0.5 天+审核期 |
| D1 核对 | SLS 分桶+5.23 版本核对 | 0.5 天 |
| 收口 | 依赖清单盘点+停 token+下线 | 0.5 天(分布在观察期) |
