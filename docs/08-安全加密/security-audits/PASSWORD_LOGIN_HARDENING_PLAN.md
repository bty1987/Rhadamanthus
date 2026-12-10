# 账号密码登录加固方案(密码存储与传输)

> 状态: 开发中(2026-12-05)。与 `AUTH_SECURITY_UPGRADE_PLAN.md` 互补: 那份管会话令牌(T1-/authtoken), 本方案管**密码怎么存、怎么传、怎么改、怎么重置**。
> 技术约束: Spring 4.3 / Struts2 / Hibernate3 / MySQL 5.6; **生产 JDK 按 1.7 兼容编写**(禁 lambda / `java.util.Base64` / `java.time`; PBKDF2 只用 `PBKDF2WithHmacSHA1`, 1.7 无 SHA256 版本)。

## 1. 现状病灶(代码实证)

| # | 病灶 | 位置 |
|---|---|---|
| ① | 库里的 MD5 可直接当密码登录(pass-the-hash): 前端只提交 `MD5(密码)`, 服务端 `stored == submitted` 即通过 | `login.js:394-400`; `UserServiceImpl.validateUser:388` |
| ② | 无盐快哈希 MD5, 拿到哈希即可查表反推弱密码; 12-04 日报已见攻击者直接提交 `E10ADC…`(MD5 of 123456) | `MD5Helper` |
| ③ | 改密时服务端原样存前端传来的哈希, 强度只在前端校验, 可绕过 | `checkUserForPassword:990`; `password2change.js` |
| ④ | "必须先改默认密码"只在前端提示, 令牌照发、接口照用; 默认密码未配时兜底 `helloworld` | `index.js:846`; `validateUser` |
| ⑤ | 管理员重置的新密码明文写进站内信 | `resetPassword`: `"修改密码为:"+newPassword` |
| ⑥ | 挑战-响应是死代码(前端算了 responseHash 但没发), 且该设计要求服务端保存密码等价物, 与加盐慢哈希不兼容 | `requestLoginChallenge` / `validateUserByChallenge` |

## 2. 目标

1. 数据库泄露后, 库中的值**不能直接登录**, 反推弱密码成本提高几个数量级;
2. 迁移**用户无感**: 不要求用户重新输入密码, 前端登录协议第一阶段不变;
3. 弱密码、默认密码、临时密码账号在**服务端**被强制改密;
4. 新密码强度在**服务端**校验; 任何环节不再落盘明文密码。

## 3. 设计

### 3.1 存储格式: MD5 外包一层 PBKDF2(核心)

- 新存储值 = `PBKDF2WithHmacSHA1(MD5(密码) 大写hex, 每用户随机 16 字节盐, 迭代 100000, 输出 32 字节)`, 存 hex 大写。
- "外包一层"的原因: 用库里现有的 MD5 就能**离线一次性迁移全部账号**, 不需要明文。
- `personel.user` 加列:
  - `pwdalgo TINYINT NOT NULL DEFAULT 0` — 0=旧 MD5, 1=PBKDF2(MD5)
  - `pwdsalt VARCHAR(64) NULL` — 盐(hex)
  - `pwdreset TINYINT NOT NULL DEFAULT 0` — 1=必须先改密(弱密码/默认密码/临时密码)
  - `pwdexpire TIMESTAMP NULL` — 临时密码过期时间(空=不过期)
  - `password` 列长度需容纳 64 位 hex, 不足则加宽。
- 迭代次数写死在算法版本里(版本 1 = 100000 次); 以后要调高就新增版本号, 不要改版本 1 的含义。
- 统一收口到一个工具类 `PasswordHasher`(core.security 包): `normalize(submitted)` / `hash(md5Upper, salt)` / `verify(userPO, submitted)` / `newSalt()` / `isWeak(md5Upper)`, 比较用常量时间比较。

### 3.2 校验规则(validateUser 及所有比对密码处)

- `normalize`: 提交值是 32 位 hex → 视为 MD5, 转大写; 否则视为明文 → 计算 MD5 大写。(兼容现有 MD5 提交方和明文调用方, 二者归一到"MD5 形态")
- `pwdalgo=1`: `PBKDF2(MD5形态, salt) == password` 才通过。**不再有"库里的值 == 提交值"直接通过的分支。**
- `pwdalgo=0`(迁移前存量/漏迁行): `MD5形态 == password` 通过, 并**当场升级**为 algo=1(登录即迁移, 兜底批量迁移漏掉的行)。
- 临时密码 `pwdexpire` 已过期 → 按密码错误处理(不提示过期细节, 防探测), 记登录日志。
- 默认密码判定(`resetPassword` 标记)改为走 `verify(默认密码)`, 不再直接比较 MD5 串。

### 3.3 批量迁移 + 弱密码处置

- 提供一次性迁移入口(Action, operation 表登记 through=0 强权限, 只授给系统管理员), 分批(每批 100, 每行 PBKDF2 10 万轮, 控制单请求在 60s 内)把 `pwdalgo=0` 的行转为 algo=1, 幂等可重跑, 返回迁移数/弱密码命中数。
- 迁移**之前**先用原 MD5 比对弱密码清单(见 3.6)和各公司默认密码: 命中的行同时置 `pwdreset=1`, 并调用 `authRevokeService.revokeUser` 踢掉其现有会话。
- 迁移完成后验证: `SELECT COUNT(*) FROM personel.user WHERE pwdalgo=0` 应为 0。

### 3.4 服务端强制改密(pwdreset=1)

- 登录成功但 `pwdreset=1`: 仍签发令牌, 但令牌标记为"仅限改密"(`authtoken` 加列 `restricted TINYINT DEFAULT 0`)。
- `AccessInterceptor` 的 T1- 分支: `restricted=1` 时只放行白名单(改密、退出、取当前用户信息、菜单加载等首页必需接口, 以代码实际为准列清单), 其余抛 `110022 请先修改密码`(110021 已被占用; 错误码登记 error.md)。
- 改密成功 → `pwdreset=0`、`pwdexpire=NULL`, 沿用现有改密即全踢(`revokeUser`), 用户重新登录拿到正常令牌。
- 前端 `index.js:846` 的提示保留, 并引导到改密页面。

### 3.5 改密接口

- 入参: `password` = 旧密码(MD5 或明文均可, 走 normalize+verify), **新增 `newPassword` = 新密码明文**(HTTPS 下提交)。
- 服务端校验强度(3.6), 通过后计算 MD5 → PBKDF2 存库, `pwdalgo=1`、新盐。
- **只传旧字段 `rePassword`(哈希形态)的老请求一律拒绝**(否则强度校验可被绕过); 所有前端调用方同步改造(见 §5 调用方清单)。
- `checkUserForPassword` 方法加 `@Transactional(rollbackFor = Exception.class)`。

### 3.6 密码强度与弱密码清单

- 规则: 长度 ≥ 8; 字母、数字、符号至少两类; 不等于 loginId / userId / 手机号; 不在弱密码清单。
- 弱密码清单: `conf/weakpasswords.txt`(明文, 一行一个, 常见 top 弱密码 + `helloworld` + 公司名/拼音类常见组合), 启动时加载并预计算 MD5 集合; 各公司 systemconfig `password` 默认值运行时也计入。
- 前端 `validatePassword` 保留作提示, 规则与服务端对齐。

### 3.7 管理员重置密码

- 生成 8 位以上随机临时密码, 存储走 PBKDF2, 置 `pwdreset=1`、`pwdexpire=now+24h`, 踢会话。
- **不再把明文写进站内信/消息表。** 若系统已有钉钉/企微工作通知发送能力, 改走工作通知私发; 若没有, 临时密码只在本次接口响应里返回给操作管理员(不落库、不写日志), 由管理员线下告知。
- `defaultPassword`(恢复默认密码)同样置 `pwdreset=1`。

### 3.8 删除死代码

- 删除 `requestLoginChallenge`、`validateUserByChallenge`, 以及各登录页里请求 nonce、计算 responseHash 的代码; 前端继续提交 `password: MD5(密码)`。

## 4. 不在本期范围

- 外网登录第二重验证(短信/钉钉), 待业务拍板后另起;
- 前端改为提交明文密码(第二阶段, 待 HTTPS + 日志脱敏确认到位后评估);
- 会话令牌相关(见 `AUTH_SECURITY_UPGRADE_PLAN.md`)。

## 5. 影响面清单(开发时须逐项核对)

- 读写 `UserPO.password` 的类: `UserServiceImpl`、`LoginServiceImpl`、`LoginAction`、`WorkerServiceImpl`、`InstorerServiceImpl`、`SupplierServiceImpl`、`seiya/A20251208|A20260324|A20260404ServiceImpl`, 以及全仓 `MD5Helper` 的 12 个引用方中与用户密码相关者;
- 登录页: `WebContent/js/login.js`、`xlogin.js`、`dlogin.js`、`WebContent/js/api/common.js`、`app/js/login.js`、`app/login.html`;
- 改密页: `WebContent/js/system/password2change.js`(及 `app/` 下同类页面, 如有);
- 拦截器: `AccessInterceptor`(T1- 分支)、`AuthTokenPO`/`AuthTokenService.issue`。

## 6. 上线顺序

1. 执行 DDL(加列, 幂等);
2. 同批换 jar(personel/common/core/factory 等实际涉及模块) + 前端(version.js 升号);
3. 管理员调用迁移入口直到 `pwdalgo=0` 计数为 0;
4. 观察登录日志失败率与 `110022` 命中量 1~3 天;
5. 确认无需回滚后 `DROP TABLE communion.bak_user_pwd_20261205_73`(备份表是全员 MD5, 本方案下 MD5 即可登录, 不能长期保留)。

回滚: 新代码兼容 algo=0 行, 但旧代码不认识 algo=1 行 — **迁移入口执行后不可回滚 jar**。因此先发版观察 1 天(只发生登录即升级的少量行), 再执行批量迁移。

## 7. 验收

- 用库中某账号的 password 列值(PBKDF2 后)作为密码提交 → 登录失败;
- 用 `MD5(正确密码)` 或明文正确密码登录 → 成功(老客户端无感);
- algo=0 账号登录成功后该行变为 algo=1;
- 弱密码账号登录后, 除白名单外的接口返回 110022, 改密后恢复;
- 绕过前端直接调改密接口提交弱密码 / 只传 rePassword → 被拒;
- 管理员重置后, 消息表中无明文密码; 临时密码 24h 后失效;
- 全仓 grep `validateUserByChallenge|requestLoginChallenge` 为 0。
