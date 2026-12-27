# index.html 静态资源加载优化方案

> 目标：减少 `index.html` 打开时的资源请求数、下载量和同步阻塞时间，不改变业务行为。
> 依据：2026-12-26 对仓库代码的静态统计；大小为文件原始体积，gzip 数值为本地压缩估算，均非线上实测。
> 状态：第一步（2026-12-26）、第二步（2026-12-27）已实施，第三步未实施。

---

## 一、现状

打开一次 `index.html` 约 110 个资源请求、约 4 MB（未压缩；不含首页内容、字体和业务接口）。

| 部分 | 请求数 | 原始大小 | 问题 |
|------|------|------|------|
| 第三方 JS | 24 | 约 2 MB | OSS SDK（603K）、echarts（422K）、html2canvas（92K）每次都加载，只有上传/报表/导出用到 |
| 公共 JS（`js/com` + `js/index.js`） | 17 | 365K | 未压缩、未合并 |
| 接口定义 `js/api` | 26 | 538K | `api.js` 的 `fillApi` 逐个同步加载，且 `cache: false` |
| 条件定义 `js/condition` | 21 | 340K | `condition.js` 的 `fillCondition`，同上 |
| 语言包 + 错误码 | 11 | 约 80K（去重后） | 同步加载；中文环境下同一批文件读两遍 |
| CSS | 12 | 约 770K | `ace.css` 343K、`bootstrap.min.css` 130K，后者名为 min 实际未压缩 |

关键问题，按影响排序：

1. **约 58 个请求同步串行**（26 + 21 + 11），期间页面卡住。按每次往返 30ms 估算，仅等待约 1.7 秒。
2. **静态资源可能完全不缓存**：《生产集群零中断升级方案》记载静态 location 为 `no-store`。待线上核实。
3. **重复加载**：jQuery 在页头（`document.write`）和页尾各加载一次；语言包中文基准与当前语言重复读取。
4. **大文件无条件加载**：OSS、echarts、html2canvas 合计约 1.1 MB。

## 二、约束

- **执行顺序不能变**：`js/condition` 的文件在加载时就读取 `constant.xxx()`，必须在 `Constant().init()` 之后执行，不能直接改成 `<script>` 标签。
- **PC 客户端**：加密版走 `evalNWBin` 加载 `.bin`，该分支保持不动。
- **多入口共用**：`index-dark`、`index-clear`、`index-metro`、`standalone` 等也使用 `js/com`，改动会同时影响它们。
- **没有前端构建流程**：仓库直接发布，方案不能依赖新的构建环境。
- **浏览器基线**：需兼容现有低版本 Chrome，不引入新语法。

## 三、实施步骤

三步相互独立，可单独上线、单独回退。

### 第一步：合并接口和条件文件（优先）

- 用脚本生成两个合并文件：26 个接口文件合成 1 个，21 个条件文件合成 1 个，**47 个请求变 2 个**。
- `Api().init()`、`Condition.init()` 的调用时机不变，只把内部的逐个加载改为加载合并文件。
- 合并顺序严格按 `api.js`、`condition.js` 中现有的加载顺序，文件之间补 `;` 和换行，去掉 BOM。
- 中文环境下语言包复用已读取的基准数据，减少 5 个请求。
- 删除重复的 jQuery，以及未搜到调用的 `spin.min.js`、`fuelux.spinner.min.js`（删除前再全仓确认一次）。

### 第二步：大文件按需加载

| 资源 | 加载时机 | 注意 |
|------|------|------|
| echarts | 打开报表页、调用 `core.js` 图表方法之前 | `decorationFunnelReport.html` 单独加载 2.8 MB 的 `echarts.js`，**不可换成 min 版**：现有 min 版不含漏斗图组件 |
| aliyun-oss-sdk | 首次初始化上传控件时 | SDK 未加载时 `_uploadifySts` 会**静默降级**为服务器中转上传，不报错，必须专项测试 |
| html2canvas | 导出时 | 仅 `exporter.js` 使用 |

首屏减少约 1.1 MB。fullcalendar 首页要用，保留。

实施说明：

- 统一入口为 `core.js` 的 `com.loadLib(name, callback)`：不传回调为同步加载，传回调为异步加载；页面已引入则直接使用。
- `com.charts` 在接口返回且确为图表时才加载 echarts，首页的排行、数字、表格不加载。首页若按角色配置了图表，仍会加载 echarts。
- 新增直接调用 `echarts.init` 的页面，须先执行 `window.echarts || com.loadLib("echarts")`。
- PC 端仍在各 index 入口预先加载原有的库，避免壳内旧 `core.bin` 没有 `loadLib`。
- 已调整 `index.html`、`standalone.html`、`index-dark.html`、`index-metro.html`、`index-clear.html`。
- `index-layer.html`（缺 `assets/layui/`）和 `main.html`（缺 `assets/js/`）依赖的目录不在仓库，页面无法运行，已删除。
- 修改 `core.js`、`exporter.js`、`constant.js` 后，各入口里的 `?v=` 版本号须同步递增。

### 第三步：压缩和缓存（需运维配合）

- nginx 对 JS/CSS/JSON 开启 gzip，约 4 MB 可降到约 0.9 MB。若线上已开启，则此项无额外收益。
- 第三方库和合并文件使用带版本号的地址，设长期缓存。
- `index.html`、业务页面和未带版本号的 JS 维持不缓存，避免发版后读到旧文件。
- 公共 JS 合成 1 个；第三方小库合成 1 个；CSS 合并时需处理图片和字体的相对路径。

## 四、预期效果（估算）

| 指标 | 现在 | 第一步后 | 全部完成 |
|------|------|------|------|
| 请求数 | 约 110 | 约 57 | 约 20 |
| 首次下载 | 约 4 MB | 约 3.9 MB | 约 0.6 MB（gzip 后） |
| 再次打开 | 全部重下 | 全部重下 | 大部分读缓存 |

"现在"和"再次打开"两行以线上未开 gzip、静态为 `no-store` 为前提。

## 五、风险与对策

| 风险 | 对策 |
|------|------|
| 改了源文件忘记重新合并（`js/api` 近 90 天 78 次提交） | 源文件照旧维护，合并文件只由脚本生成；脚本提供 `--check`，发版前校验一致性 |
| 合并后一处报错影响整包 | 生成时逐文件和整包做语法检查；保留 `?debug=1` 切回逐个加载 |
| 多人改动导致合并文件冲突 | 冲突时不手工合并，直接重新运行脚本生成 |
| 按需加载遗漏调用点 | 改动前全仓列出调用点，逐页回归；上传需确认实际走 OSS 直传 |
| 长期缓存读到旧文件 | 只对带版本号的地址设长期缓存 |

## 六、验证

- 对比合并前后的 `api` 对象和条件规则，内容必须完全一致。
- 用浏览器 Network 面板记录改动前后的请求数、下载量和页面可用时间。
- 回归：登录、首页日历、各模块列表查询条件、报表、上传、导出、中英文切换、PC 客户端，以及其他 index 入口。

## 七、不采用的方案

- **webpack / vite 等打包工具**：项目依赖全局变量和加载顺序，改造范围大，收益不成比例。
- **全部 JS 合成一个文件**：条件文件依赖常量先加载，无法前置；改动任何一处都会让整包缓存失效。

## 八、待确认

1. （未确认）线上是否已开 gzip、静态是否为 `no-store`：F12 → Network → `ace.css`，查看响应头 `Content-Encoding` 和 `Cache-Control`。
2. （已定）合并文件提交进仓库，发版步骤不变。
3. （已定）先实施第一步。

## 变更记录

| 日期 | 内容 |
|------|------|
| 2026-12-26 | 初稿：现状统计与三步方案 |
| 2026-12-26 | 实施第一步：新增 `scripts/build_js_bundle.py`，生成 `js/dist/api.bundle.js`、`js/dist/condition.bundle.js`；合并文件缺失或报错时自动退回逐个加载；中文环境语言包不再重复读取；`index.html` 去掉重复的 jQuery、`spin.min.js`、`fuelux.spinner.min.js` |
| 2026-12-27 | 实施第二步：echarts、OSS SDK、html2canvas 改为按需加载；更正漏斗图页面不能使用 min 版；`standalone.html`、`index-dark`、`index-metro`、`index-clear` 同步调整；删除无法运行的 `index-layer.html`、`main.html` |
