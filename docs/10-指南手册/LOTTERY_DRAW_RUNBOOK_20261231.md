# 双人海外玩翻天抽奖券——开奖日排查手册（2026-12-31）

> 适用范围：12-31 开奖日全天（含 18:00 关窗前后）。全部 SQL 均为只读验证或模板，替换参数后可直接执行。
> 依据：2026-12-30 全国 69 活动全量审计 + 02~10 号 SQL 十轮对齐，八项终验全绿（池纯净度 0 污染 / 精确游离 0 / 全 aid 超发漏发 0/0 / 券号孤儿券面全净）。

---

## 一、规则口径（冻结版，与线上引擎、已发券三方一致）

### 1. 发券规则
1. **签约赠**：合同签约时间（或预签时间）落在活动窗口内、装修单状态非 4(重签)/5(废单)/6(终止) → 每单 1 张。
2. **每满赠**：窗口内主材预付**净额**每满公司门槛赠 1 张，无封顶。
3. **外销赠**：仅限配了**场外标记行（ruleType=4）**的活动（28 家），窗口内有已付/已确认收款的外销单，按**整单应收总额**（sales.oales.total，非实收、排废单 6）计入，同公司门槛每满赠 1。

### 2. 净额口径（主材预付）
```sql
-- 基数
paymentType = 2          -- 主材预付款池（不碰合同款/其它池）
paymentStatus IN (1, 2)  -- 已付(1)/已确认(2) 计入; 0登记态不计(12-30拍板), 3撤销不计(钱已退)
type: 1 收款 +recharge / 0 提现 -recharge / 2,3 消费转款 不计
createTime 在活动窗口 [startTime, endTime] 内（闭区间）
-- 特例: pid=3036140（恩林2608180092的26.08亿误录）一律剔除, 待业务作废
```
- 计算 **payment.payment 流水净额**，不碰 advancepayment 余额池表。
- 外销判断锚 = payment.oalespayment（status 1/2）× payment.oalesreceipt.collectTime 在窗口内，归因 = oalespayment.orderId。

### 3. 公司门槛（品牌 → 每满 X 元赠 1 张）
| 门槛 | 公司（aid） |
|---|---|
| **6 万** | 1918 系：3553沈阳 / 3575武汉 / 3580哈尔滨 / 3581长春 / 3583大连 / 3593合肥 / 3603成都 / 3606青岛 + **3615 北京方林大宅** |
| **2 万** | 恩林：3557沈阳恩林房翻新；爱林系：3558沈阳 / 3563合肥 / 3564长春 / 3565武汉 / 3566盘锦 / 3567本溪 / 3568葫芦岛 / 3569丹东 / 3570朝阳 / 3572哈尔滨 / 3585鞍山 / 3587南京 / 3588重庆 / 3590宜昌 / 3591西安 / 3594沈北 / 3596天津 / 3602成都 / 3605青岛 / 3618济南；**整装四家（属爱林）：3592沈阳方林整装 / 3608安庆方林整装 / 3614北京方林整装 / 3620上海方林整装** |
| **3 万** | 其余全部（方林系 + 屿林3554 等） |

品牌识别以 communion.company.block 为准：1=方林 / 2=1918 / 3=屿林 / 4=爱林 / 5=恩林（例外：长春1918 的 block=1 是脏数据，实为 1918）。

### 4. 活动与窗口
- 69 个活动，aid 3552~3620，窗口统一 **2026-11-01 00:00 → 2026-12-31 18:00**；例外：3611 辽阳方林、3616 鞍山方林到 **23:59:59**。
- 无停用/异常状态活动（已核查 status<>0 为空）。

### 5. 券实体与状态机
- 表：`decoration.decorationactivityitem`，type=20；`decoration.decorationactivityrecord` 轨迹（type=0 发放 / 1 失效回收）。
- state：**0=初始待抽（开奖池）** / 1=失效（回收）/ 2=已中奖 / 3=退货 / 7=未中奖 / 10=已领 / 11=已中奖未核销。
- 券号 `no = CONCAT('LT', LPAD(daiId, 8, '0'))`；有效券集合 = `type=20 AND state NOT IN (1,3)`。
- 奖品统一 asid=12672「双人海外玩翻天抽奖券」。

---

## 二、引擎机制（谁在什么时候自动发/收券）

实时插桩点（生产 jar 已含，确认口径下实时自愈已验证生效）：
| 路径 | 位置 | 触发效果 |
|---|---|---|
| 主材收款（直接落 status=1） | PaymentServiceImpl.collectPayment | 实时补发 |
| 主材提现 | PaymentServiceImpl.withdrawPayment | 实时回收 |
| 合同签约 / 重签 | DecorationContractServiceImpl（3 处） | 实时补发（签约赠） |
| 预签 | DecorationServiceImpl（2 处） | 实时补发 |
| 外销款收款 / 退款 | OalesPaymentServiceImpl（2 处） | 实时补发 / 回收 |

**已知不发券的场景（行为正确，非 bug）**：
- Paytran 登记路径（收款落 status=0 登记态）：登记不计口径下无券可发，**确认后**由下次任意触发或 sweep 补发；
- confirmPayment（确认）无插桩：确认不改变计入集合（1,2 都在基数里），无需触发；
- 登记款作废（→3）：净额下降，由下次任意触发自动回收超发券（窗口内有效；**12-31 18:00 关窗后引擎失效，只能 SQL**）。
- 补发唯一入口：`issueDecorationActivityItemByOrderId.do?orderId=X`（按装修单号单单补发，秒级；识别完全由装修单号完成）；批量入口 `issueDecorationActivityItem.do?aid=X` 已于 2026-12-31 拍板撤除（598a95f62，全窗扫单卡顿元凶），勿再按 aid 调用；订单级接口随下次发版（8.3.033）上线，发版前补发走本手册 SQL。

---

## 三、排查 SOP（按现象索引）

### 现象 A：客户收款了，没发券
1. 查该笔收款的状态与落库路径：
```sql
SELECT pid, type, status, recharge, createTime FROM payment.payment
WHERE orderId='【单号】' AND paymentType=2 ORDER BY pid;
```
   - status=0（登记态）：正常——登记不计口径，确认(→2)后由下次触发/sweep 补发；急着发 → 走现象 D 出 SQL。
   - status=1/2：引擎应已实时触发。若仍无券 → 用下方"单订单重算模板"算 ent，对比 issued，差额出补券 SQL。
2. 注意：一笔登记态收款若与已有确认款重复（同金额成对出现），是"修改收款回登记态"的影子行，基数里只认确认行。

### 现象 B：怀疑多发了 / 该收回
用"单订单重算模板"（见四）算 ent12，若 issued > ent12 → 回收模板（见五.2），取 state=0 中 daiId 最新者优先（引擎同款"后发先收"）。**已中奖/已领（state≠0）的券不回收**，交业务裁量。
**手动添加的券（`uniqueId='MANUAL'`）是额外赠送，不参与超发比较，也不要回收**；加错由业务在装修活动页点“失效”。

### 现象 C：某公司整体核查（如鞍山模式）
用"单公司核查模板"（见四.3），一次输出该公司全部窗内行为单的应得/已发/池内，`ent12 <> issued` 即差异行。

### 现象 D：开奖前最终对账（建议 18:00 关窗前 1~2 小时跑一次）
跑"五.4 终验四件套"：
- 池纯净度 = 0 行、精确游离 = 0 行、全量偏差 = 0 行 → 冻结开奖；
- 若有 miss（关窗前新确认收款）→ 用补券模板补齐；
- 若有 over 且 state=0 → 用回收模板收回；over 且已中奖 → 交业务。

---

## 四、只读验证 SQL 模板

### 1. 单订单重算（替换【单号】）
```sql
SELECT x.orderId, x.net12, x.oalesNet, x.sgn, x.issued, x.dstatus,
  (x.sgn + IF(x.net12 >= r2.perAmount, FLOOR(x.net12/r2.perAmount), 0)
   + IF(o4.aid IS NOT NULL AND x.oalesNet >= r2.perAmount, FLOOR(x.oalesNet/r2.perAmount), 0)) AS ent12
FROM (
  SELECT d.orderId, d.status AS dstatus,
    COALESCE(c.net,0) AS net12, COALESCE(oal.oalesNet,0) AS oalesNet,
    CASE WHEN d.status NOT IN (4,5,6) AND ((d.contractTime >= a.startTime AND d.contractTime <= a.endTime)
         OR (d.precontractTime IS NOT NULL AND d.precontractTime >= a.startTime AND d.precontractTime <= a.endTime)) THEN 1 ELSE 0 END AS sgn,
    COALESCE(iss.cnt,0) AS issued
  FROM decoration.decoration d
  JOIN information.activity a ON a.company=d.company AND a.type=20 AND a.status=0
  LEFT JOIN (
    SELECT dd.orderId, SUM(CASE WHEN p.type=1 THEN p.recharge WHEN p.type=0 THEN -p.recharge ELSE 0 END) AS net
    FROM payment.payment p
    JOIN decoration.decoration dd ON dd.orderId=p.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE p.paymentType=2 AND p.status IN (1,2) AND p.createTime >= aa.startTime AND p.createTime <= aa.endTime
      AND p.pid <> 3036140
    GROUP BY dd.orderId
  ) c ON c.orderId=d.orderId
  LEFT JOIN (
    SELECT o.orderId, SUM(o.total) AS oalesNet
    FROM sales.oales o
    JOIN payment.oalespayment op2 ON op2.oid=o.oid AND op2.status IN (1,2)
    JOIN payment.oalesreceipt r ON r.orid=op2.orid
    JOIN decoration.decoration dd ON dd.orderId=o.orderId
    JOIN information.activity aa ON aa.company=dd.company AND aa.type=20 AND aa.status=0
    WHERE o.status != 6 AND r.collectTime >= aa.startTime AND r.collectTime <= aa.endTime
    GROUP BY o.orderId
  ) oal ON oal.orderId=d.orderId
  LEFT JOIN (
    SELECT i.orderId, COUNT(*) AS cnt
    FROM decoration.decorationactivityitem i
    JOIN (SELECT aid, asid FROM information.activityrule WHERE status=0 GROUP BY aid, asid) ir
      ON ir.aid=i.aId AND ir.asid=i.asid
    WHERE i.type=20 AND i.state NOT IN (1,3) AND IFNULL(i.uniqueId, '') <> 'MANUAL'
    GROUP BY i.orderId
  ) iss ON iss.orderId=d.orderId
  WHERE d.orderId='【单号】'
) x
JOIN information.activity a2 ON a2.company=(SELECT company FROM decoration.decoration WHERE orderId='【单号】') AND a2.type=20 AND a2.status=0
JOIN information.activityrule r2 ON r2.aid=a2.aid AND r2.ruleType=2 AND r2.status=0
LEFT JOIN (SELECT aid FROM information.activityrule WHERE ruleType=4 AND status=0 GROUP BY aid) o4 ON o4.aid=a2.aid;
```
判读：`ent12` 与该单现有有效券数（issued）比较；`net12` 是确认口径净额（毫，÷1000=元）。

### 2. 单公司核查模板（替换【cid】；鞍山=46/95）
```sql
-- 规则配置
SELECT aid, ruleType, asid, perAmount, tickets, status FROM information.activityrule
WHERE aid IN (SELECT aid FROM information.activity WHERE company=【cid】 AND type=20 AND status=0) ORDER BY aid, sort;
-- 逐单 应得vs已发（结构同上, 内层 WHERE d.company=【cid】 AND a.aid IN (...), 外层 HAVING ent12 <> issued）
```

### 3. 全量残差审计（按 aid 聚合，输出 <60 行）
生产已验证版本存档：本手册同目录 `LOTTERY_AUDIT_QUERIES.sql`（池纯净度 / 游离 / 全量偏差 / 池规模 四件套全文）。
**使用纪律：单次查询输出控制在 ~300 行内**——云助手通道 ~24KB 静默截断（Exit 仍为 0），超限必须分批。

---

## 五、写操作模板（开奖前应急）

### 1. 补券（每张 = 2 条 INSERT，字段与引擎家法一致）
```sql
INSERT INTO decoration.decorationactivityitem
  (aId, orderId, asid, activityName, activityItemName, num, money, expendPrice, discountPrice, type, state, atttype, isStock, isPrefor, isPayment, cuid, content, createTime)
VALUES (【aid】, '【单号】', 12672, '双人海外玩翻天', '双人海外玩翻天抽奖券', 1, 0, 0, 0, 20, 0, 0, 1, 1, 1, 34,
  '双人海外玩翻天：签约赠1张；预存主材款每满【门槛】元赠1张；活动期内主材预存净额【净额元】元', NOW());
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`)
VALUES (【aid】, LAST_INSERT_ID(), 34, NOW(), 0, '抽奖券自动发放');
-- content 规则段必须与引擎文案逐字一致(回收锚): "签约赠1张" / "预存主材款每满20000元赠1张"(2万档) / "…30000元…"(3万) / "…60000元…"(6万) / "活动外销款每满【门槛】元赠1张"
```

### 2. 回收（超发券，取 state=0 中 daiId 最新者优先）
```sql
UPDATE decoration.decorationactivityitem SET state = 1
WHERE daiId IN (【daiId清单】);   -- 只动 state=0 的券, 已中奖(state≠0)绝不回收
INSERT INTO decoration.decorationactivityrecord (daid, daiid, ouid, operateTime, type, `comment`)
VALUES (【aid】, 【daiId】, 34, NOW(), 1, '抽奖券自动回收(应得数下降)');
```

### 3. 券号回填（新插券收尾）
```sql
UPDATE decoration.decorationactivityitem SET no = CONCAT('LT', LPAD(daiId, 8, '0'))
WHERE type = 20 AND no IS NULL;
```

---

## 六、终验四件套（开奖前必跑，期望值标在注释）

```sql
-- ① 池纯净度: 期望 0 行 (state=0 超出确认应得)
-- ② 精确游离: 期望 0 行 (废单/重签/资金已退单上的 state=0 券, 按引擎口径 sign=0 重算)
-- ③ 全量偏差: 期望全 aid over_tk=0 (miss_tk 允许关窗前新确认收款的少量漂移, 补齐后复跑)
-- ④ 池规模: 各 aid state=0 计数 (快照参考: 全网 12,852 张 / 6,631 单; top=3552沈阳方林1406/3589西安1083/3556武汉975)
```
（完整 SQL 见 `LOTTERY_AUDIT_QUERIES.sql`；①③为重查询，跑一次约 1~2 分钟。）

---

## 七、踩坑清单（本轮实证，排查时先对照）

1. **云助手查询输出 ~24KB 静默截断**（Exit 仍为 0）：单次查询结果必须控制在 ~300 行/20KB 内，超限分批；曾致 117 单回收清单漏批、117 单误判"无可回收券"。
2. **已发券统计必须按 (aid, asid) 去重 join 规则表**：一券匹配多规则行会使计数膨胀 2~3 倍（57 单"超发"假象的根源）。
3. **批次覆盖必须以全 aid 清单核对**：03 号生成时漏 6 个 aid（3598/3602/3604/3605/3608/3613），对账"ALL OK"是空对空。
4. **status=0 登记态里可能有影子行**：同金额成对出现（原行+修改行）或纯误录（26 亿=单号敲进金额框），登记态一律不计就是为此。
5. **修改收款会让 status 回退到 0**：曾确认的钱退回登记态后，此前按它发的券变成"暂超发"，重新确认即自然对平——不要急着回收。
6. **窗口关了引擎就瞎**：12-31 18:00 后引擎不再定位到活动，补发/回收只能 SQL；关窗前把争议处理完。
7. 生产库服务器时钟为准（与本地可能不同步），查 createTime 不要按本地时段臆断。

---

## 八、遗留事项（不阻塞开奖）

| 事项 | 状态 |
|---|---|
| 恩林 26 亿误录 pid=3036140 作废 | 待业务执行（口径已天然排除，仅数据卫生） |
| 签约赠 1 张去留 | 待拍板（若砍：签约赠锚定券会被引擎判孤儿优先回收，须评估） |
| 订单级补发接口 + 圈单收窄 | 已落码在工作树，开奖后提交随版部署 |
| 收款即计口径 + Paytran 插桩 | 方向已验证，作废脏数据后随版评估（部署前必须先清登记态脏数据） |
