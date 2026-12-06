# service-erp 根 war(platform)业务合并与 A 节点下线指南

> 2026-12-05。platform 源(桌面 src, 193 文件)已合并进本项目(`5aa3708eb`), 全量编译通过。
> 本文是部署切换 SOP: 合并后 service-erp.fanglin.vip 全部接口由 **C/M/S1/S2** 承载, A 节点 platform war 退役。

## 1. 合并清单

| 项 | 内容 | 处置 |
|---|---|---|
| 平台独有 158 文件 | WX/钉钉 token 体系、message(Sms/Message/DingCallback)、payment(OPayment/WPayment/PaymentGovern)、json bean、system(Puser/IsvConfig/Server)、6 个回调 Servlet、utils(Api/SmsUtils/WXApi/XmlUtil/SignUtil/HttpHelper 等) | 原样拷入 |
| 同名 35 类 | LoginAction/VerifyCodeAction/BaseAction/MD5Helper/FormatUtil/Counting 系/utils 等 | **以 ERP 加固版为基线**, 仅移植平台独有端点: `ping`、`queryVode` 双模式(带 phone=短信码/无 phone=图形码)、`MD5Helper.sign/verify`、`FormatUtil.paramsToStr`; **`behead`(exec shell 后门)不搬**, 随 A 退役 |
| BaseAction 三端点 | operateError/timeout/noperateAuthority | 暂不搬(代码零消费方, 依赖 struts.xml 全局 result); 平台 struts.xml 已从 A 拉取存档, 若确认全局 result 引用再补 |
| web.xml | 6 个 Servlet 注册(/signServlet、/paymentServlet、/decorationPaymentServlet、/materialPaymentServlet、/storePaymentServlet、/phoneCallbackServlet) | 已并入 ERP `WebContent/WEB-INF/web.xml` |
| 新 lib jar(6 个, 已在 WEB-INF/lib, 不进 git) | commons-httpclient-3.1、xstream-1.4.20、xpp3-1.1.4c、xmlpull-1.1.3.1、aliyun-java-sdk-dysmsapi-2.2.1、java-sms-sdk-1.0.4(替代平台 CCP_REST_SDK_v2.7r, API 同构 init/setAccount/setAppId/sendTemplateSMS) | 随 war/lib 发布 |
| 数据层 | 平台 PO 全部落 **hades** 库(wxaccesstoken/puser/messagetemplate/paymentgovern/isvconfig 等), 与 ERP 同实例同账号(RM 主库 fanglin1918), 表已存在 | **零 DDL** |
| 事务/扫描 | 平台=HibernateTransactionManager+`com.fanglin` 全扫+`com.fanglin.*.po` packagesToScan, ERP 同款 | **零配置合并**; convention includeJars 已配, 新 action jar 自动发现 |

## 2. 产出 jar(8.3.032 批)

| jar | 说明 |
|---|---|
| fanglin-common | +平台 common(WX/token/VerifyCodeService/QRCode 等) |
| fanglin-core | +平台 core(Servlet/AES/WxPKCS7Encoder/FilterVO) |
| fanglin-utils | +平台 utils(Api/SmsUtils/WXApi/XmlUtil/SignUtil/HttpHelper 等) |
| fanglin-json / fanglin-message / fanglin-payment / fanglin-system | **全新 jar** |

core/utils 为 **Tomcat 共享 lib**(每台节点 $CATALOG/lib 替换, 非 war 内); message/payment/json 为新增 jar。

## 3. 部署顺序(C/M/S1/S2 逐台灰度)

1. **前置 SQL**: 无(平台表已存在; 78 号 smscode 表为另一需求, 与本次无关但可同批)
2. 每台节点: 替换 Tomcat 共享 lib 的 fanglin-core/fanglin-utils jar → 替换/新增 war 内 fanglin-common/json/message/payment/system jar → 更新 war `WEB-INF/web.xml`(6 个 servlet 段)
3. 重启 Tomcat, 自检:
   - `curl service-erp内网地址/ping.do` → errorCode=0
   - `curl .../queryVode.do?phone=<绑定手机>&platform=D` → 收到短信(验证平台短信通道)
   - 支付回调: 平台侧发起一笔真实回调打 `/paymentServlet`(或等微信异步回调)
4. **nginx 切流**: service-erp.fanglin.vip 根路径(`/` 非 `/communion/` `/platform/` 前缀) upstream 从 A 改指 C/M/S1/S2(与现 ERP 分流策略一致)
5. 观察期 1~2 天(登录/短信/支付回调/钉钉回调全链)
6. **A 下线**: 停 A 的 platform Tomcat → A 改作他用或释放

## 4. 风险与注意

- **行为差异**: 平台 action 合并后全部走 ERP 新 AccessInterceptor(12-03 加固版: 双轨凭证解析/审计/吊销校验)。未登记 operation=放行(现状不变); 后续可对平台 action 逐一登记 operation 收口
- **CCP SDK 替换**: java-sms-sdk-1.0.4 替代 CCP_REST_SDK_v2.7r(API 同构), 容联通道短信需真机回归
- **queryVode 双模式**: 带 phone 走短信、无 phone 走图形码——两代调用方天然兼容
- **同名接口改名(2026-12-06)**: 平台与 ERP 在根命名空间同名冲突的两个接口, 平台侧改名, 平台调用方经 nginx 兼容(只配在 service-erp 域名 server 块, ERP 自身域名不配):
  ```nginx
  rewrite ^/QRCode\.do$      /wxQRCode.do           last;  # 平台二维码(ERP 的 QRCode.do 为免登二维码)
  rewrite ^/sendPayment\.do$ /sendPaymentMessage.do last;  # 平台收款消息推送(ERP 的 sendPayment.do 为收款推送)
  ```
  调用方后续可直接改用新地址后撤掉 rewrite
- **saveWXOpenUnion.do**: 未登记 operation 即免登; 已加固为只取 unionId/openId/type/company 四字段新建、openId 已绑定不覆盖, 但仍无法证明调用方持有该 openId, 建议后续改为凭 makeSession 会话写入
- **behead 后门**: 不随迁, A 下线后该运维动作改走云助手
- 平台 war 的 `Test.java`/死配置(mongo namespace/taobao jar 等)为历史残留, 已随包拷入不影响运行时

## 5. 验证清单(切流后必测)

- [ ] `/ping.do` 健康
- [ ] 小程序免登链(requestAuthCode/loginByWeChatCode/updateLoginInfoForAuthentication)
- [ ] 短信验证码: 小程序二验/客源确认短信到达
- [ ] 支付回调 Servlet: 微信支付异步通知(Sign/Payment/DecorationPayment/MaterialPayment/StorePayment)
- [ ] 钉钉回调(DingCallbackAction)
- [ ] puser 绑定/查询(Office 免登依赖)
- [ ] PC 登录(queryVode 图形码 + doLogin)
- [ ] PC 扫码免登 `QRCode.do`(ERP 版) 与平台 `QRCode.do`(经 rewrite 到 wxQRCode.do) 各自返回正确
- [ ] ERP 收款推送 `sendPayment.do` 与平台 `sendPayment.do`(经 rewrite 到 sendPaymentMessage.do) 各自正确
