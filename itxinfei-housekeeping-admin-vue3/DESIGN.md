# 心飞上门维修 · 运营后台设计规范（DESIGN.md）

> 适用端：`itxinfei-housekeeping-admin-vue3`（Vue3 + TDesign Next + Less）。
> 模式：**Operate**（任务型后台）——可扫描性、一致性、原生预期优先于表现。
> 本规范为既有实现的** refinement **：保留既有品牌色与组件库，统一视觉语言。

## 1. 设计原则

1. **信息密度可控**：列表一屏至少看清搜索条件与 8 行数据；不为留白牺牲效率。
2. **层级来自字号/字重/颜色，不来自描边**：卡片用阴影或留白分隔，禁止 `border-left` 彩色条当强调。
3. **状态语义唯一**：成功绿、警告橙、危险红、信息蓝、停用灰，全端只有一套含义。
4. **数字对齐**：金额、数量、编号使用等宽数字（tabular-nums），小数位一致。
5. **焦点可见**：键盘焦点必须可见（品牌色 2–3px 外环 + 2px 偏移）。
6. **浏览器表面属于设计**：选中色、滚动条、光标、数字字形都从色板取值。

## 2. 色彩

### 品牌与功能色（既有）

| Token | 值 | 用途 |
|---|---|---|
| `--color-main` | `#F74346` | 品牌主色：主按钮、链接、选中、关键操作 |
| `--color-error1` | `#FF6F72` | 主色 hover |
| `--color-error2` | `#DB3235` | 主色 active / 加深 |
| `--color-bk12` | `#FFEFEC` | 品牌浅底：hover 底、选中底、浅色标签底 |
| `--color-success` | `#27BA9B` | 成功/正常/已完成 |
| `--color-warning` | `#FFAB2E` | 待处理/预警 |
| `--color-error` | `#E34D59` | 危险/失败/删除 |
| `--color-aux1` | `#0398FF` | 信息/进行中 |

### 中性色

| Token | 值 | 用途 |
|---|---|---|
| `--color-bk1` | `#191919` | 标题、关键数值 |
| `--color-bk3` | `#595959` | 正文 |
| `--color-bk4` | `#999999` | 次要说明、时间、单位 |
| `--color-bk10` | `#FAFAFA` | 页面底色 |
| `--color-white` | `#FFFFFF` | 卡片/输入面 |
| `--color-border` | `#E8E8E8` | 分割线、表格线 |
| `--color-tableHeader-bg` | `#F7F7F7` | 表头底 |

> 正文对比度 ≥ 4.5:1（`#595959`/`#191919` 达标）；`#999999` 仅用于 ≥14px 的次要文本。

## 3. 字体与层级

- 基础字体：`PingFang SC` / `Microsoft YaHei` / system-ui。
- 字号阶梯：`12` 辅助 / `13` 紧凑 / `14` 正文 / `16` 区块标题 / `20` 卡片数值 / `28-32` 关键指标。
- 字重：标题 600，正文 400，辅助 400；**不使用**渐变文字、不用系统默认衬线当展示体。
- 数字：金额/数量统一 `font-variant-numeric: tabular-nums`；金额保留两位小数并按分向下取整（业务口径见需求文档 07）。

## 4. 间距 / 圆角 / 阴影

- 间距阶梯：`4 / 8 / 12 / 16 / 24 / 32`；页面外边距 16；卡片内边距 12–16；表单项间距 16。
- 圆角：卡片 `6px`；按钮/输入 `6px`；标签 `4px`；头像/圆点 圆形。
- 阴影（一次声明，二选一）：
  - 常驻卡片：`0 1px 2px rgba(16,24,40,.06)`（另加 1px `#EFEFEF` 描边可选，不同时使用重影）。
  - 浮层：`0 8px 24px -12px rgba(16,24,40,.18)`。
- 动效：悬停/按下 0.15s，展开 0.2s，缓动 `cubic-bezier(.38,0,.24,1)`；同一页面只用一处有主题的动效。

## 5. 组件规范

- **卡片**：白底、`radius 6`、`padding 12-16`、标题 16/600 + 内容区间距 ≥ 16；卡片内不再嵌卡片。
- **按钮**：主按钮高 40、次按钮高 32/40 同尺寸体系；同排按钮间距 8；危险操作用文字按钮红色，不滥用实心红。
- **表格**：表头 `#F7F7F7`、左右内边距 12；行高 46；操作列右对齐、文字按钮间距 8、竖线 1px `#E8E8E8`；分页右对齐。
- **表单**：控件高 32；label 右对齐宽 70–90；必填星号品牌红；错误就地提示，不弹错。
- **标签（Tag）**：浅色底 + 深字（如 `#FFEFEC` + `#F74346`），圆角 4；状态与色彩语义一一对应。
- **空态**：说明 + 引导动作，禁止纯图标白屏。
- **反馈**：成功/失败用 Message，停留 ≥ 2s；异常文案写明“发生了什么 + 怎么办”。

## 6. 登录页

- 右（560px）：表单区——白底，顶部品牌 logo，标题「欢迎回来」+ 副标题「登录心飞上门维修运营后台」；表单块在面板内垂直居中，页脚版权贴底。
- 左（自适应）：品牌形象区——满高背景图 + **深色纯色遮罩**（`rgba(17,17,17,.66)`，不用渐变）+ 居中主张文案：标题 36/1.32/600、副标题 15/24/白 78%，窄屏（<1024）隐藏。
- 输入框高 40、聚焦品牌色描边 + 外环；主按钮高 40 全宽。
- 提示语与版权用 `--text-body`（#595959），不用 `--text-caption`（#999 在白底仅 2.85:1，不满足 12px 正文对比度）。
- 后台侧边栏底部（`.navUserCont`）：头像 24 圆形 + 14px 用户名（单行省略），右侧 32×32 图标按钮（退出 20px 图标，hover 品牌浅底 + 主色图标；收起按钮 hover 中性底），间距 4-8，不画竖分割线。

## 7. 禁用清单（craft floor）

禁止：卡片式 kicker 眉题、编号章节（01/02）、渐变文字、装饰性毛玻璃、卡片粗彩边、硬偏移阴影、emoji 当图标、假数据冒充真实、拿系统无衬线当展示体。

## 8. 落地位置

- 语义 token：`src/style/theme/default.less` 顶部 `:root` 段（`--brand`/`--surface-*`/`--space-*` 等；`variables.less` 内为既有 Less 变量，二者取值保持兼容）。
- 全局组件规范：`src/style/componentsReast/index.less`（追加规范层）。
- 页面局部：各页面 `*.less`，按本规范取值，不再写魔法值。

## 9. 系统层约定（第二批，2026-11-25）

- **表格**：表头高 46、左右内边距各 12（对称）、行高 46、hover `--fill-hover`；分页右对齐（全局声明，页面不再重复）。表头用全局字体栈，不写 `PingFangSC`。
- **按钮**：颜色交给 TDesign 的 `variant`，禁止全局给 `.t-button__text` 染色，也禁止用 `nth-child` 猜按钮顺序决定白字；同排间距 8、圆角 6；自定义 `.bt/.bt-grey/.bt-red` 与 TDesign 同取值。
- **表单控件**：高 32、圆角 6、描边 `--line-strong`；placeholder `--text-placeholder`（#8C8C8C，白底 3.3:1）。`button/input/textarea/select` 继承全局字体栈。
- **弹窗**：统一走 `src/components/baseDialogForm`（圆角 12；头部 48、padding `12 24`、白底浅灰 `--color-bk10`、标题 16/600；正文 padding 24；底栏右对齐、按钮 88×32、间距 8）。页面只写自己的 `t-form-item`，不再各自拼 `t-dialog` + 手写底部按钮；异步接口校验成功后才关闭的传 `:auto-close="false"`，含上传对象的传 `:clone-data="false"`。
- **弹窗提示条**：用全局 `.dialog-tips`（浅蓝底、`t-icon info-circle`、圆角 4），不再用 png 图标 + 硬编码 `#e8f6ff`。
- **页面容器**：外层 `content` 已给 16 内边距，列表页 `.base-up-wapper` 不再叠加左右留白（避免双内边距）。
- **面包屑**：13px、下间距 16、路径灰 `--color-bk3`；刷新用 `t-icon refresh`，不再用 png。
- **空态**（`components/noData`）：图 140×128、文案 14 `--text-body`、整体垂直居中；默认文案「暂无数据」，不再口语化。
- **圆角**：全站 3px 圆角已收敛为 `--radius-md`（6）；标签/小徽标保持 `--radius-sm`（4）。

## 10. 列表页组件（第三批，2026-11-25）

列表页只保留业务内容，外壳一律复用通用组件，页面内不再重复写 `t-table` 属性、分页逻辑、空态和栅格。

**搜索区 `src/components/baseSearchForm`**

```vue
<base-search-form :fields="fields" :initial="initial" :inject="inject" @search="onSearch" />
```

- `fields`：`{ key, label, type: 'input' | 'select' | 'date-range' | 'switch' | 'radio', options, inputType, placeholder, labelWidth }`
- `initial`：重置基准值；`inject`：路由/父级带入的初值（变化即重置）；`resetToken`：随它变化重置（如切换 tab）
- `searchOnReset`：默认 true（重置即搜索），只清空的页面传 false
- 复杂字段（区间限制、`@pick`、校验）用 `#field-<key>="{ formData }"` 插槽接管，`formData` 已透出
- 栅格与按钮（33.3% / 50% / 100% 断点、间距 8）在组件内，页面不再写

**表格 `src/components/baseTableList`**

```vue
<base-table-list :columns="COLUMNS" :list-data="listData" :pagination="pagination" row-key="id" />
```

- 统一 `vertical-align` / `hover` / `fixed` 布局 / 排序图标 / 空态 `NoData` / 行高 46 / 分页右对齐；`pagination.total <= 10` 自动隐藏分页
- **行高只改一个地方**：默认 46，图文列多、需要更松的页传 `:row-height="64"`。页面里不要再写 `:deep(.t-table td) { height: 64px !important }`——`baseTableList` 内部用 `.baseList.row-h-46/.row-h-64` 双类选择器控制，优先级已够，加 `!important` 只是跟组件库打架
- **数据必须收敛成数组**：`listData` 支持数组、`{ list }`、`{ data }`，`columns` 非数组时退化为空数组。`t-table` 内部会直接展开 `data`，传对象或 `undefined` 会抛 `Invalid attempt to spread non-iterable` 并**连带整页白屏**，这条是在 2026-11-25 白屏事故后固化的
- `multipleSort`、`selectOnRowClick`、`withSort`、`sortBy`、`sortDesc`、`rowKey` 按页传
- `selectedRowKeys`：需要受控选中行时传，配合 `@select-change`；不传由表格自管
- `emptyText`：空态文案（默认"暂无数据"）；要改图文间距用 `#empty` 插槽整段覆盖
- `maxHeight` / `scroll`：长列表固定高度与虚拟滚动（领取记录、申请记录）
- `minHeight`：默认 `300px` 撑住页面列表区；**弹窗内的表格传 `auto`**（`.min-h-auto`），高度随内容，避免把弹窗撑高
- 表格上方内容（tab、批量按钮）走 `#before` 插槽；其余业务列插槽（`#op`、`#updateTime`…）同名透传给 `t-table`
- 事件名沿用各页原有：`handleSortChange` / `onPageChange` / `handleClickDetail` / `selectChange` 等，父页面零改动
- 页面级样式（`.description`、`.headPortrait` 等）仍在包装文件里 `src="../../index.less"` 引入
- 弹窗内控件宽度不进模板：模板里不写 `style="width: 160px"`，统一挂 `.form-ctl`（160）/ `.form-ctl-lg`（180）类，样式写在页面 `<style scoped>` 末尾

**迁移状态（2026-11-26）**

- 已统一到 `baseTableList`：orderList / afterSaleList / settlementList（含详情弹窗明细，`min-height="auto"`）/ refundList / historyList / dispatchList / custom.management / personnel.information / personnel.authentication / institution.authentication / institution.information / service.ServiceList / serviceType / region（含子表）/ couponList / passList / reply.index / sensitiveWord / config（主表 + 变更历史抽屉），exceptionList 同步接入 `baseSearchForm`
- 全站已无原生直写 `t-table` 的业务表格，**不再保留例外**；弹窗内表格用 `min-height="auto"` 解决高度问题
- 无路由（菜单不可达）：只剩 `/order/dispatchList` 在 `src/router/modules/components.ts` 里是注释状态，原因是页内含真实退款提交（`refundOrder`），待支付渠道联调后再放，且上线前应把标题"调度订单"改为"派单管理"；`/order/refundList` 已启用（纯只读视图），`/institution/authentication` 已启用
- 需要用户拍板的 UI 取舍，按 `AGENTS.md`「七、决策请求」格式提：做法 / 优点 / 缺点代价 + 唯一推荐 +「保持现状」项，不给开放式提问

**视觉缺陷修复规则（2026-11-26 巡检固化，别再犯）**

- **表格必须能横向滚动**：组件内由 `scrollProp` 按各列 `width`/`minWidth` 求和算出 `scroll.x`，模板同时保留 `table-layout="fixed"`。页面不要再传 `table-content-width`，也不要自定义 `scroll.x`（除非确需固定），否则列宽定义失效、13 列会被压进 600px 并让操作列文字竖排
- **文字列统一省略号**：`tableColumns` 会给"没有 `cell`、也没显式 `ellipsis`"的纯文本列自动补 `ellipsis: true`。地址、备注这类长文本不再折行把行高从 48 撑到 70+；要自定义渲染或想要多行的列，自己写 `cell` 或显式 `ellipsis: false`
- **固定右列不参与流式布局**：`.t-table--column-fixed .t-table__cell--fixed-right` 内含 `white-space: nowrap` + 右对齐，操作列按按钮数给宽度（单按钮 100、双按钮 140、三按钮以上 180），不要靠 `minWidth` 兜底
- **页面不许写 `min-width` 兜底**：`personnel/information` 曾有 `min-width: 1024px`，容器只有 658px 时搜索区右侧字段被裁到视口外、且外层 overflow 把它藏了起来（肉眼像"少了一个字段"）。容器一律 100% 自适应，靠栅格断点解决窄屏
- **搜索区按钮列要用「行 + 列 + 按钮类」抬权重**：`baseSearchForm` 的按钮列如果只写 `.searchBtn`（0,2,1），压不过列级规则给 `t-col` 的 `display: block`，`gap` 与 `justify-content` 全部空转（实测两按钮紧贴，x 112/192）。写成 `:deep(.t-row > .t-col.searchBtn)`（0,4,0）后 `display: flex` 与 `--space-2` 间距才生效（实测 8px，x 112/200）。另外 `t-col` 的 `padding` 是 tdesign 以**行内样式**写入的，样式表改不动，别在 padding 上加声明（无效）
- **空态仍会出现底部横滚条**：这是 `t-design` 在列宽总和大于容器时的固定行为，不是缺陷；真实 1440 桌面下表格底部可见，777 内嵌视口下会被页面高度盖住，不做额外处理
- **操作列链接不再画竖线分隔**：原先各页 `<a class="font-bt btn-split-right">` / `class="font-bt line"` 靠 `border-right` 做分隔，边框宽窄和间距在各页各不相同。现在统一删掉这两个类，全部由 `baseTableList` 的 `a + a { margin-left: var(--space-3) }` 控制间距；`componentsReast/index.less` 里的 `.btn-split-*` 定义保留但不再引用
- **带 `cell` 插槽的列必须给 `minWidth`**：`createTime` / `updateTime` 这类走插槽的时间列，只写 `width` 时表格分列会把它压到 190px 以下，"2026-11-01 09:00:00" 折成两行、行高从 48 涨到 64+。插槽列同样要写 `minWidth` 与 `width` 对齐
- **`cell` 只接受字符串插槽名或渲染函数**：`service/service` 的图标、图片、描述三列曾写成 `cell: { col: 'status' }`，t-design 不认识这种对象形态，单元格直接空白。要自定义渲染就写 `cell: 'xxx'` 并在模板里给对应 `#xxx` 插槽
- **同一表格内字段名要对齐**：`service/service` 的图标插槽取的是 `row.serveItemIcon`，接口返回的是 `serveTypeIcon`，页面看着"有列无图"。插槽取字段前先核对 `constants.ts` 的 `colKey` 和后端字段
- **订单类主键列左固定、操作列右固定**：订单编号等"横滚也要能定位行"的主键列写 `fixed: 'left'`，操作列写 `fixed: 'right'`，两侧都固定后中间列横滚不影响定位。tdesign 的 `t-table__cell--fixed-left/-right` 在 HMR 后不会重算，**改完列 fixed 必须整页 `location.reload` 再看**，否则会误判"固定不生效"
- **未被引用的列定义直接删**：`refundList/constants.ts` 里那份 `PERSON_COLUMNS` 是从 `dispatchList` 复制过来的候选服务人员表，页面根本没 import，且 `colKey` 全是错配（企业名称取 `createTime`、已接单量取 `ordersStatus`）。改列先 `grep` 该常量是否被引用，死代码删掉，别跟着一起修
- **mock 数据要先自洽再谈样式**：列表页改完 `colKey` 后若 mock 缺字段，页面会显示空列或错位（`refundList` 曾出现"服务人员"整列为空）。同时 `ordersStatus` 与 `payStatus` 要能对上：待支付订单不能是"已支付"，否则演示数据自相矛盾

**样式存量清理规则（2026-11-26 清 `!important` 批次固化）**

- **`!important` 先抬权重，别留强制标记**：判定顺序三档。① 选择器权重已高过组件库：本仓库样式在 `tdesign-vue-next/es/style/index.css` 之后引入，同权重即胜出，`.t-table th`、`.t-date-picker__cell--active .t-date-picker__cell-inner` 这类直接删标记即可。② 被**后置的同权重规则反压**（`&-content-layout` 先 16px 后被 52px 盖掉）：合并成单处取值，不要让两条同权重规则并存。③ 只有覆盖 **popper 运行时写死的行内样式**（菜单 popup 宽度）、或需压过深层组合选择器（各页 `tr:nth-last-child` 的 hover 定位）才允许保留，且必须在该规则上方写一行注释说明为什么留
- **菜单项间距不要用裸 `li` 选择器**：tdesign 的 `.t-default-menu .t-menu__item`（0,2,0）会带 `--td-comp-margin-xs` 4px 的 margin，压过 `li.t-menu__item`（0,1,1）。要改间距用 `.menuBox li.t-menu__item` 这类 0,2+ 写法，视觉口径是纵向 8px、首项上 8px
- **scoped 里给库动态插入的节点写样式＝死规则**：`#nprogress` 由库 append 到 body，没有 `[data-v]`，`App.vue` 的 scoped 规则永远命中不到。这类样式写进全局 `componentsReast/index.less`，用 `body` 前缀提权，别用强制标记
- **模板零引用的类块直接删**：`grep 'class="xxx"'` 当天查不到命中即删（`.grey` 渐变块、`.bd-non` 工具类都是这样清掉的）。留着当"备用样式"只会让样式表和巡检结果一起变脏
- **裸色只做精确等值替换**：`#fff`/`#ffffff` 是同一个色的两种写法但不能凭感觉归并，`#999` 与 `#999999` 更不要合并。替换只在 `<style>` 块内做，跳过 `token/theme/td-bridge` 路径。新写代码直接用 token，不写字面值
- **得分只作趋势，不作验收标准**：`audit.py` 的裸色数是 distinct 种类数，逐处替换不会立刻加分；判断依据是全站是否还残留该 hex 值。验收看真机页面与 `stylelint`，不看单次分数波动

**颜色存量清理口径（2026-11-26 归一后补记）**

- **`var(--td-xxx, #hex)` 的兜底值也算裸色**：兜底写项目 token（`var(--td-text-color-placeholder, var(--text-placeholder))`），别写 6 位 hex
- **重复写死的局部色先建 token 再替换**：滚动条滑块/轨道这类在四份弹窗里各写一遍的色（`#d8d8d8` / `#555555`），收进 `--scrollbar-thumb` / `--scrollbar-track`，以后改色只改一处
- **SVG 的 presentation attribute 不吃 CSS 变量**：`stroke="#191919"` 写在 SVG 标签属性里，改成 CSS 或 currentColor 会牵动图形结构，保留为白名单，巡检时不要当缺陷处理
- **品牌变体与渐变节点色不强行归并**：`#ff4c4c`/`#f54247`/`#f75e43` 这类近似品牌色、`#6361601a` 这类渐变节点色，语义各不相同，硬并会让不同场景共用一色，保留原值
- **浮层阴影与遮罩已 token 化**：`--shadow-tooltip`（`0 0 8px 1px rgba(34,40,51,.12)`，列表 hover 提示框）、`--shadow-side`（`-1px 0 20px 1px`，折叠侧栏）、`--mask-image`（`rgba(0,0,0,.6)`，图片 hover 遮罩）。这三种值以前在 8 个列表页各写一遍，改一处要改八处
- **灰阶按用途归并，不按值建 token**：浅灰边框（`#ebeef5`/`#e4e7ed`/`#d8dde3`、1px 分割线）归 `--line`；更重的分隔线（`#cccccc`/`#e0e0e0`）归 `--line-strong`；滚动条滑块（`#d9d9d9`）归 `--scrollbar-thumb`；浅品牌底（`#fff0ed`/`#ffe8e8`）归 `--brand-tint`；禁用态配 `--fill-disabled`/`--text-disabled`；信息卡片浅蓝描边用 `--line-info`。差 1–4 级灰阶肉眼看不出，不要为每个 hex 建独立 token
- **`rgba(var(--color-white), 0.8)` 是错误写法，禁止**：`--color-white` 的值是 `#ffffff`，`rgba(#ffffff, .8)` 不是合法颜色，浏览器直接丢弃这条声明。侧边栏三处曾这么写，实际靠"继承"才没出现白字压白底；要半透明白就写 `rgba(255, 255, 255, 0.8)` 或建 token，不要拿 var 塞进 rgba 的第一个参数
- **剩余单点色按屏决策**：清理后还剩 57 种、约 69 处（`#20232a`/`#332929`/`#58637d`/`#39d395`/`#ff4d4f`/`#f8f8f8` 等），基本是一屏一色的一次性状态色。合并前先确认多屏是否真有同一语义，否则保留

**`:deep()` 的处理边界（2026-11-26 分级后定）**

- **不做整体清理**：187 处里绝大多数目标是 tdesign 内部元素（`.t-table td`、`.t-dialog__body`、`.t-textarea__limit`、`.t-form__item`），这些元素由子组件渲染、不在当前 scope，必须穿透才能改。硬删只会让样式静默失效
- **目标是本组件模板里的元素就不要写 `:deep()`**：这类"伪穿透"共清掉 5 处（4 个详情页的 `.tdesign-demo-image-viewer__ui-image`）。判断方法：`class="目标类"` 是否出现在同一文件的 `<template>` 里；出现即本组件渲染、带本组件 scope id，直接写类名更强也更快（`.cls[data-v]` 不再依赖祖先）。反例是 `baseSearchForm` 的 `.form-item-content`：那些节点由调用页面的 slot 传入，带的是父页面 scope id，必须保留 `:deep()`
- **同一穿透类跨多文件≠可以收敛**：实测 `.t-dialog__body` 的 7 处规则内容各不相同（`padding: 0` + 内嵌表格、固定 318×634 预览弹窗、`border-bottom` 分隔…），搬进全局基座会互相覆盖。全局基座只放"所有弹窗都要的"（如 `--dialog-body-max` 高度上限），页面局部布局留在页面
- **只清两类**：① 目标是本组件自己的元素却套了 `:deep`（判断方法：该类在本文件模板里 `grep` 得到，如 `.searchBtn`）；② 目标类已无模板引用（死规则）。这两类删掉才安全
- **别把"共享 less 被兄弟组件引入"误判成死规则**：8 个页面级 `pages/*/index.less` 里的 `.tdesign-demo-image-viewer__*`（约 60 行/份）一度被记成"顶层页面 scoped 命中不到插槽内容、疑似死规则"，2026-11-26 复核推翻了这个结论——这些 less 是被 `<style lang="less" scoped src="../../index.less">` 引进 `pages/*/components/TableList.vue` 的，图片元素就在同一个组件模板里渲染，同 scope id，规则**生效中**（dev server 的 cssRules 里能直接读到 `.bgTable .baseList .tdesign-demo-image-viewer__ui-image[data-v-26dbf4bb]`）。判断某条 less 规则是否死掉，要顺着 `src="..."` 找到真正引入它的组件，再比对类名是否在该组件模板里出现，只看"顶层页面"会得出相反结论
- **确认为死规则的是 `.btn-split-left/right`**：全仓模板零引用（只命中 9 份 less 里的定义与一处注释），18 个块已删；操作列间距现在由 `baseTableList` 的 `a + a { margin-left: var(--space-3) }` 统一接管
- **页面级 less 里的 `:deep` 有效前提**：文件必须通过 `<style lang="less" scoped src="../../index.less">` 引入；若被全局 `@import` 引入，`:deep(...)` 会原样输出成无效选择器、整条规则被浏览器丢弃

**内联样式的处理边界（2026-11-26 清理后定，全站 24 → 8）**

- **静态值一律不写在模板里**：`:style="{ minWidth: '134px' }"`、`style="width: 180px"`、`style="max-width: 100%"`、`style="position: sticky; top: 0"` 这类固定值，改成类或走 token。字段最小宽度用现成的 `.field-min-w`（`min-width: var(--field-min-width)`），金额类数字输入框用 `var(--input-num-width)`，不要每个弹窗再各写一份
- **允许保留的是"值由运行时决定"**：`noData` 的 `photoWidth/photoHeight/PhotoMt`（props 驱动）、`OutputOverview` 与 `MiddleChart` 的 `${resizeTime * 400}px` 自适应高度、`baseTableList` 的 `minHeight` prop。这些用类替代就得把值塞进 CSS 变量，等于把组件 API 拆散，保留内联
- **`v-html` 拼出的元素改类无效**：没有 `[data-v]`，scoped 类样式落不到，只能写全局类（如评价页 emoji 图标的 `.emoji-icon { vertical-align: text-top }` 放全局基座）
- **已知冲突留观**：`LayoutContentSide` 页签栏的内联 `position: sticky; top: 0; width: 100%` 与全局 `.yldj-layout-tabs-nav { position: fixed }` 打架，且 `isUseTabsRouter` 默认 `false`、整块不渲染。开启多标签页功能时再统一到一处（全局已有 `&-tabs-nav + content-layout { padding-top }` 的 fixed 补偿，倾向 fixed）

**间距刻度（2026-11-26 归一后定，193 处落位）**

- **只认六档**：`--space-1: 4px`、`--space-2: 8px`、`--space-3: 12px`、`--space-4: 16px`、`--space-5: 24px`、`--space-6: 32px`。新写样式只能从这六档取，不写裸 px
- **改完跑一条命令**：`pwsh scripts/ui-check.ps1`（仓库根）。它把体检分、`stylelint` 的 error 计数、小程序端 scss 语法校验串在一起，加 `-Build` 会附带 `build:mock`。三套工具来自三个来源，手敲最容易漏跑一条，漏的那条就是下次回归的坑
- **历史值的折算口径**（已执行完，不要重复做）：`5px → 4px`、`10px → 8px`、`15px → 16px`、`30px → 32px`、`20px → 16px`；但同一条声明里若已有 24 或 32 档（如 `padding: 20px var(--space-6)`），则 `20px → 24px`，避免简写两侧差一整档
- **半像素值不是脏值，是绘图补偿**：`3.5px`（12 处）、`7.5px`（25 处，`.line` 分隔线的框外扩展）、`9.5px`/`15.5px`/`23.5px`/`34.3px` 都在补边框或对齐 1px 线，改到整档会让分隔线错位，保留原值并加注释说明为什么不是 token
- **剩下这批整数要按屏决策，不要批量扫**：`2px`/`3px`/`6px`/`9px`/`25px` 是逐个元素调出来的细距离，统一到网格会明显改观感（3px 的细缝变 4px、9px 的图标间隙变 8px）。改哪个就得截图对照哪个屏，不动就留着

## 11. 布局骨架与侧栏宽度（2026-11-27 修复后定）

- **侧栏两档宽度**：展开 `208`、折叠 `64`。`.t-layout__sider` 的 `width: 208px`（`componentsReast/index.less`）只是布局占位；菜单本体 `.yldj-side-nav` 是 `position: fixed` 浮层，真实宽度由 t-menu 自己决定。
- **宽度唯一来源是 prop**：`src/layouts/simpleComponents/SideNav.vue` 的 `:width="menuWidth"`（`'208px'`）。tdesign Menu 的 `width` prop 默认 `"232px"`，组件把它写成**内联样式**，优先级高于外层 CSS——曾经因此让菜单恒为 232、遮住内容左缘 24px。**改宽度只改这一处**，禁止用 CSS 或 `!important` 去压内联值（跟组件库打架）。字符串传值时组件自动配折叠宽度 `64px`，不用自己切换。
- **折叠断点**：`MIN_POINT = 992 - 1`，视口 `<= 991` 自动折叠；`>= 1280` 必须保持完整菜单（见全局 7.6 断点口径）。
- **验收**：内容区左缘中点 `document.elementFromPoint` 必须命中 `MAIN.t-layout__content`；`.yldj-side-nav` 右边界与内容左边界差值（overlap）必须为 `0`；反复折叠/展开后仍成立。
