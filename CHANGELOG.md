# 更新日志

## 1.1.7

- 任务页右侧栏改为**纯静态内容**：
  - 移除 1.1.6 的 KJS 实时数据 provider 机制：删除 `ModonomiconTasks.registerSidebarData / unregisterSidebarData / hasSidebarData / getSidebarDataIds`、`PageEditor.addSidebarDynamicData / addSidebarDynamicText`、服务端定时求值与 `modonomicon_tasks:sidebar_data_sync` 同步数据包；侧栏文本、数据行与链接只显示配置的静态文字，并随任务页数据正常同步到客户端
  - 保留并完善 KJS 静态自定义侧栏条目的**图标与文字**：`addSidebarText(title, text, icon)` / `addSidebarData(key, value, icon)` 直接指定文字与 16×16 物品图标；链接条目用 `label` 自定义文字，并可用 `setSidebarEntryIcon(index, icon)` 为任意条目设置或清除图标；侧栏 JSON 保留 `icon`（别名 `icon_item`），不再解析动态数据字段
- 离线编辑器 `tools/modonomicon-book-studio.html` 移除「实时数据 ID」输入、动态 KJS 生成与预览提示；保留图标物品 ID 输入、Canvas 16×16 图标绘制与文字缩进、JSON `icon` 导出；内置示例任务页侧栏改为纯静态演示条目（自定义图标 + 文字）
- 示例库移除 6 个动态数据方法示例（13 个 API 类型、229 个方法示例文件），更新静态图标相关示例与文档：`README.md`、`docs/USAGE_zh-CN.md`、`docs/KJS_FULL_API_COVERAGE.md`、`examples/kubejs/INDEX.md`、`examples/kubejs/README.md`

## 1.1.6

- 任务页右侧栏支持**物品图标**与 **KJS 实时更新数据**：
  - 每条侧栏条目（文本 / 数据 / 链接）都可配置 `icon` 物品 ID（如 `minecraft:gold_ingot`，JSON 别名 `icon_item`）：条目左侧绘制 16×16 物品图标，文字整体右移 18px 并按剩余宽度换行，悬停图标显示物品名 tooltip；空或无效物品 ID 不显示图标
  - 新增服务端实时数据注册表与同步协议：KJS 用 `ModonomiconTasks.registerSidebarData(id, player => value)` 注册 provider，服务端每 10 tick（0.5 秒）为每个在线玩家求值，仅在值变化时通过 `modonomicon_tasks:sidebar_data_sync` 下发；支持 `String` / `Number`（整数去掉 `.0`）/ `Boolean` / `Component` / `null`，超长截断 512 字符；未注册、返回 `null` 或抛错时客户端显示条目的静态 `value` 作为回退值；玩家退出会清理缓存；脚本重载或最后一个 provider 注销后，服务端会发送空快照清空客户端旧值，使侧栏回退到静态值
  - 侧栏 JSON 条目新增可选字段 `icon`、`provider`（别名 `data_provider` / `dynamic`）；`text` 与 `data` 条目配置 `provider` 后正文/值由实时数据替换
  - `PageEditor` 新增/扩展 KJS 方法：`addSidebarText(title, text, icon)`、`addSidebarData(key, value, icon)`、`addSidebarDynamicData(key, providerId / fallback / icon)`、`addSidebarDynamicText(title, providerId / fallback / icon)`、`setSidebarEntryIcon(index, icon)`（传空串清除图标，链接条目也可设置）
  - `ModonomiconTasks` 新增 KJS 方法：`registerSidebarData` / `unregisterSidebarData` / `hasSidebarData` / `getSidebarDataIds`
- 离线单文件编辑器 `tools/modonomicon-book-studio.html` 同步侧栏图标与实时数据：
  - 侧栏条目表单新增「图标物品 ID（icon，可选）」与「实时数据 ID（provider，可选）」输入；有 provider 的条目在卡片标题显示「· 实时」
  - 数据包 JSON 导出按需写入 `icon` / `provider`；KJS 生成自动输出带图标的重载、`addSidebarDynamicData` / `addSidebarDynamicText`，链接图标输出 `setSidebarEntryIcon(index, "icon")`
  - Canvas 预览按物品图标左对齐绘制并缩进文本，条目高度至少容纳 16×16 图标，悬停图标显示物品名、悬停动态条目提示实时数据 ID（离线预览显示表单中的静态回退值）；内置示例项目任务页加入图标与动态数据演示条目
- 内置示例书 `modonomicon_tasks:guide` 任务页侧栏加入物品图标；示例库新增 `ModonomiconTasks/registerSidebarData` 等 4 个方法示例与 `PageEditor/addSidebarDynamicData`、`addSidebarDynamicText`、`setSidebarEntryIcon` 3 个方法示例（共 13 个 API 类型、235 个方法示例文件），并更新 `docs/USAGE_zh-CN.md`、示例索引与 API 覆盖清单

## 1.1.5

- 任务页新增**右侧栏**（可展开 / 可滚动 / 支持鼠标滚轮与 `Esc` 收起）：
  - 任务页打开时在书页右边缘显示小标签，点击展开右侧栏；再次点击、点右上角 X 或按 `Esc` 收起；窄屏时侧栏自动收窄并在必要时覆盖书页右边缘，保证可读性
  - 支持三种条目：`text` 文本块（自动换行、支持 `\n`）、`data` 键值对数据行、`link` 可点击关联页面链接（打开对应书/条目的指定 `page` 或 `anchor` 页，并压入返回历史，可配合返回按钮回到原任务页）
  - 链接目标不存在时显示灰色并在悬停提示中说明“关联页面不存在”；有效链接悬停显示目标条目名与页码
  - 侧栏外观沿用 Modonomicon 羊皮纸/金棕像素风格，关闭按钮复用 `book_content.png` 原版退出图标，新增 `sidebar_buttons.png` 像素标签贴图（原版任务按钮配色）
  - 数据包支持 `sidebar` JSON（对象或条目数组），支持 `title` / `open_by_default` / `entries`；游戏内编辑器保存任务页时保留已有 `sidebar`
  - 新增 KJS `PageEditor` 方法：`setSidebarTitle` / `setSidebarOpenByDefault` / `addSidebarText` / `addSidebarData` / `addSidebarLink`（3 个重载）/ `addSidebarLinkAnchor`（2 个重载）/ `clearSidebar`，并带撤销恢复
  - 7 个新方法的单方法示例加入 `examples/kubejs/by_class/PageEditor/`，内置示例书 `modonomicon_tasks:guide` 的任务页加入侧栏演示数据
- 离线单文件编辑器 `tools/modonomicon-book-studio.html` 同步任务右侧栏：
  - 任务页编辑表单新增「任务页右侧栏」：可设置标题、默认展开，并新增/排序/删除文本块、数据行、页面链接（`label` / `entry` / `book` / `page` / `anchor`）；示例项目任务页内置侧栏演示
  - 数据包导入/导出与项目 JSON 完整保留 `sidebar`（对象或数组写法均可导入，导出使用标准 `title` / `open_by_default` / `entries` 结构）
  - 生成 KJS 脚本自动输出 `setSidebarTitle` / `setSidebarOpenByDefault` / `addSidebarText` / `addSidebarData` / `addSidebarLink` / `addSidebarLinkAnchor`
  - Canvas 原生预览移植 `TaskSidebarController`：复刻书页右侧标签、羊皮纸面板、关闭按钮、文本/数据/链接配色、滚动条与滚轮滚动；点击链接可跳转当前项目内目标条目页/锚点页，缺失目标显示灰色与提示，`Esc` 可收起侧栏
  - 预览画布升级为按设备 DPR 自动 4×–6× 超采样（旧版固定 2×）
  - 侧栏编辑区移至任务列表上方；预览工具栏新增「编辑侧栏」按钮，点击预览中的侧栏标题/文本块/数据行可直接跳到表单对应字段并聚焦，链接支持 Alt+点击编辑（普通点击仍打开目标页面）
  - 修复表单输入后失焦触发预览重建导致下一次点击预览侧栏被吞、侧栏看似无法操作的问题；勾选「首次打开默认展开」会立即同步预览展开状态

## 未发布（离线编辑器原生渲染）

- 重写离线单文件编辑器 `tools/modonomicon-book-studio.html` 的右侧预览为 **Canvas 2D 原生渲染**（Modonomicon 1.123.4 与 Minecraft 1.21.1 渲染类逐坐标移植）：
  - 内嵌模组 GUI 贴图、`ascii.png` 字体图集与 1543 个原版物品/方块图标，离线单文件直接渲染游戏内画面
  - 支持双页/单页书页背景、标题自动缩放与分隔线、Markdown 排版与自动缩放、聚光灯页、图片页、空白页、自定义页占位
  - 支持节点概览（九宫格书框与四边 overlay、章节标签页、节点与连接线、未读标记、搜索/书签/全部已读按钮）、索引模式（`display_mode: index`）以及底部任务提示行（物品要求/备齐绿勾/锁/沙漏/手动完成/编辑按钮）
  - 支持悬停原版 tooltip 与点击交互：节点进入条目、章节标签切换、左右箭头翻页、任务图标循环切换、点击完成按钮在预览中置为已完成
  - 任务页预览上方新增「任务状态」（备齐/未备齐/未解锁/已完成）与「显示编辑按钮」控件，便于检查不同状态下的渲染
  - 修复右上角退出按钮无法点击：条目/索引页点退出返回章节界面，根索引点退出显示「书本已退出」画面（可重新打开）；书页居中坐标改用源码 `bookLeft=(width-272)/2`、`bookTop=(height-178)/2`，索引界面与条目界面统一 288x198 场景；双页展开且右页为任务页时同样显示任务状态控件

## 未发布（文档与示例）

- 新增按 API 类型分组并共享示例书的 KubeJS 单方法示例库：
  - `examples/kubejs/by_class/<API类型>/<方法名>.js`，共 13 个 API 类型、221 个方法示例文件，每个文件仍只演示一个方法（同名重载集中在同一个文件内全部展示）
  - 同一个 API 类型目录中的方法统一指向同一本共享示例书：每个共享类目录自带 `00_shared_<类型>.js` 引导文件，定义对应共享示例书并先于方法示例加载
  - `TaskEditor` / `EntryEditor` / `PageEditor` / `BaseEditor` / `ConditionContext` 每个方法在共享书中生成独立示例条目；`BookEditor` 全部方法修改同一本书；`CategoryEditor` 全部方法修改同一个 `demo` 章节；`ModonomiconBooks` 的修改/增删章节条目方法指向 `kjsdemo:books_demo`，查询方法统一查内置 `modonomicon_tasks:guide`，建书/删书类方法使用独立临时书
  - 只读视图类（`TaskView` / `BookView` / `CategoryView` / `EntryView`）统一查询内置 `modonomicon_tasks:guide`；`ModonomiconTasks` 围绕内置任务/条件演示
  - 新增示例说明 `examples/kubejs/README.md` 与按 API 类型分组的索引 `examples/kubejs/INDEX.md`，同步重写 `docs/KJS_FULL_API_COVERAGE.md`
  - 移除原先按方法名聚合的 `examples/kubejs/by_method/` 目录结构
- 修正示例书默认文字颜色：共享书引导文件与 `BookEditor` 示例统一使用深棕标题 `0x6B4A1E`、深色正文 `0x2B2118`（避免羊皮纸书页全白）

## 1.1.4

- 将「无要求任务点击对勾完成」从隐式判断改为显式的特殊完成条件 `modonomicon_tasks:click`：
  - 不再自动把所有「无提交且无自动完成条件」的任务当作点击完成任务；这类空配置任务不再显示对勾按钮
  - 仅当任务没有提交物品要求，且 `complete_when` 设置为 `{"type":"modonomicon_tasks:click"}` 时，才视为点击完成任务并在解锁后显示底部居中对勾按钮
  - 新增 KubeJS API `task.setCompleteWhenClick()`（会自动清除提交要求），`TaskView.isManualCompletion()` 同步改为根据该特殊条件判断，`getCompletionType()` 返回 `click`
  - 游戏内编辑器与离线书籍编辑器新增「点击对勾完成」完成条件选项，并与提交物品要求互斥
  - 页面解锁继续使用内置 `modonomicon_tasks:task_completed`（`setConditionTaskCompleted`）检查任务是否完成，无需自定义 KJS 条件
- 更新中英文本地化、使用手册与示例文档，版本号至 `1.1.4`

## 1.1.3

- 新增无要求任务「点击对勾直接完成」机制：
  - 任务既没有提交物品要求（`submit`）也没有自动完成条件（`complete_when` / `setCompleteWhen...`）时，视为无要求的手动完成任务
  - 解锁后无需满足任何条件，页面底部直接弹出居中的像素对勾完成按钮，点击即可完成任务并发放奖励
  - 悬停底部提示行可查看任务标题、说明与「无额外要求，点击下方勾即可完成」状态
  - 服务端新增 `modonomicon_tasks:complete_task` 网络请求并校验任务存在、未完成、无额外要求且已解锁，防止客户端绕过提交或自动完成条件
  - `TaskView` 新增 `isManualCompletion()` 查询方法
  - 中英文本地化与游戏内/离线编辑器文案同步说明手动完成任务
- 更新版本号至 `1.1.3`

## 1.1.2

- KJS 书籍脚本应用完成后，自动向在线客户端重新同步重建后的 Modonomicon 书籍数据，修复通过 `defineBook` / `addCategory` / `addEntry` 动态定义的书籍在已连接客户端或 `/reload` 后不显示/无法打开的问题
- 更新版本号至 `1.1.2`

## 1.1.1

- 修复任务描述为空（JSON 中 `description: null` 或空 `BookTextHolder`）时，渲染任务页底部提示 tooltip 触发 `NullPointerException: Cannot invoke "String.isBlank()" because "description" is null` 的客户端崩溃
- `TaskDefinition` 与 `BookTaskPage` 在构造时统一归一化空文本持有者，`plainDescription()`、搜索过滤与渲染提示均为空值安全
- 更新版本号至 `1.1.1`

## 1.1.0

- 新增完整 KubeJS 书籍结构兼容 API（服务端脚本全局绑定 `ModonomiconBooks`，别名 `Modonomicon`）：
  - 查询与操作书籍 / 章节 / 条目 / 页面，支持 `addBook`、`defineBook`、`modifyBook`、`removeBook`、`addCategory`、`modifyCategory`、`removeCategory`、`addEntry`、`modifyEntry`、`removeEntry`
  - `BookEditor`、`CategoryEditor`、`EntryEditor`、`PageEditor` 全面覆盖书籍纹理与偏移、章节背景与滚动、条目坐标与前置、条件与多种页面类型
  - 任务页可由 KubeJS 直接定义：`page.addTask(id, task => { ... })` 完整支持提交要求、前置任务、KJS 解锁条件、自动完成条件、奖励与隐藏设置
  - 脚本修改在 Modonomicon 书籍加载并构建完成后应用，随后重建书数据并同步客户端；`/reload` 或删除脚本时自动回滚并重放，保持原版/模组数据不被破坏
  - 新增 `modonomicon_tasks:kjs` 之外的各类条件（进度、条目阅读/解锁、模组加载、任务完成等）可在书页、条目、章节与页面条件中直接使用
- 新增离线单文件可视化书籍编辑器 `tools/modonomicon-book-studio.html`：
  - 书籍 / 章节 / 条目 / 页面树状编辑、表单化配置、实时原版书页预览
  - 支持文本页、任务页、聚焦页、图片页、空白页与自定义 JSON 页，支持完整条件与任务编辑
  - 支持导出 Modonomicon 数据包 ZIP、保存/导入项目 JSON、从数据包文件夹导入、生成 KubeJS 定义脚本
- 新增示例脚本 `examples/kubejs/server_scripts/modonomicon_books_example.js`，更新 README 与版本号至 `1.1.0`

## 1.0.8

- 任务页 UI 进一步向原版 Modonomicon 书页风格靠拢：
  - 底部「完成」按钮与右上角编辑入口改为原版书页同款像素图标按钮（奶油色常规态 / 金色悬停态，无矩形底框，悬停显示原生 tooltip）
  - 已完成状态改用绿色像素对勾图标，条件自动完成状态改用沙漏图标；未解锁状态使用原版 Modonomicon 锁头贴图
  - 需求物品备齐时改为在物品图标右上角叠加小型绿色对勾角标，保留需求物品图标本体
  - 统一提示框配色为原版风格（标题白色、说明灰色、状态绿色/暗灰），任务状态文字不再直接占据书页底部
- 更新中英文本地化与 README

## 1.0.7

- 任务页移除任务板界面（任务列表、任务详情标题/描述、滚动按钮），只保留页面底部一行任务提示（需求物品图标、悬停完整要求、完成按钮与完成/锁定/自动完成状态）
- 任务页上方改为按原版 Modonomicon 文本页排版渲染：标题、分隔线与完整 Markdown 正文，可正常书写原版书页文字
- 同一页配置多个任务时，点击底部提示行可切换当前任务；完成任务后自动切换到下一个可进行任务
- 悬停底部任务提示可查看任务标题、任务说明与完整提交要求
- 更新示例书任务页文案与编辑器中“页面正文”相关提示
- 同步更新 README

## 1.0.6

- 完整回退 1.0.5 的羊皮书本风格可视化编辑器改动，恢复 1.0.4 的编辑器界面
- 参考神秘时代 6 Thaumonomicon 的要求交互重构任务完成界面：
  - 移除任务详情中的常驻进度数字与进度条
  - 页面底部仅显示一个小型需求物品图标（保留数量角标）
  - 悬停图标弹出完整要求提示：匹配目标、需求数量、已提交进度、背包持有数量、是否消耗
  - 背包满足剩余需求时，图标显示绿色对勾，并在底部弹出居中的「完成」按钮

## 1.0.4

- 修复游戏内可视化编辑器（任务页浏览、任务页编辑、任务编辑）背景二次渲染导致面板与文字被模糊的问题

## 1.0.3

- 新增 KubeJS 脚本 API（全局绑定 `ModonomiconTasks`，仅服务端 `server_scripts` 可用）：
  - 任务查询：`getTasks()`、`getTask(id)`、`hasTask(id)`、`getTaskCount()`
  - 任务修改：`modifyTask(id, task => { ... })`，可修改标题/描述/图标、提交要求（物品/标签/物品列表、数量、消耗）、前置任务、KubeJS 解锁条件、自动完成条件、奖励与 `hideWhenLocked`；支持脚本重载后自动恢复并重新应用
  - 自定义解锁条件：`registerCondition(id, predicate)` / `registerCondition(id, tooltip, (player, context) => ...)`、`unregisterCondition`、`hasCondition`、`getConditions`
  - 任务操作：`isCompleted`、`getProgress`、`isAvailable`、`complete`、`reset`、`setProgress`、`addProgress`、`removeProgress`、`evaluate`、`refresh`、`refreshAll`
- 新增 Modonomicon 解锁条件类型 `modonomicon_tasks:kjs`，可用于书页、条目、分类与任务条件；带条件的解锁状态会定期刷新（仅在变化时同步客户端）
- KubeJS 条件与任务修改同步支持游戏内可视化编辑器（新增「KubeJS 条件」解锁/自动完成选项）
- 兼容 ProbeJS：`ModonomiconTasks` 绑定与 `TaskView` / `TaskEditor` / `ConditionContext` 均为公开类型，经 `/probejs dump` 自动生成类型提示
- 修复专用服务端上读取任务标题/描述时误用客户端本地化接口的问题
- 新增 KubeJS 示例脚本：`examples/kubejs/server_scripts/modonomicon_tasks_example.js`

## 1.0.2

- 新增游戏内可视化任务页编辑器：
  - 入口：任务页右上角「编辑」按钮（需权限等级 2）或 `/modonomicon_tasks editor` 命令
  - 支持新建、编辑、删除、恢复任务页，以及任务的增删改、上移/下移与页面内任务排序
  - 支持编辑页面标题、简介、页面解锁条件，以及任务的图标、提交要求、前置任务、自动完成条件等
  - 修改保存到世界存档并自动同步所有在线玩家，重建 Modonomicon 书数据后无需重新进入存档
- 新增编辑器相关网络载荷、存档持久化（`modonomicon_tasks_editor`）与中英文本地化
- 更新示例书文案以匹配新的底部物品图标 + 完成按钮交互

## 1.0.1

- 重做任务提交交互：移除 `-` / `+` 与常驻提交按钮
- 任务页底部改为显示所需物品图标、剩余需求与背包持有数量，背包备齐后出现「完成」按钮
- 点击「完成」由服务端扣除物品、完成任务并同步

## 1.0.0

- 首个版本
- 数据驱动任务页（`modonomicon_tasks:task`）与可交互任务板渲染
- 支持单物品、物品标签、物品列表提交，以及是否消耗、数量等配置
- 新增解锁条件 `modonomicon_tasks:task_completed`、`all_tasks_completed`、`any_tasks_completed`
- 支持用任务完成与进度作为书页 / 条目解锁条件，完成任务解锁后续页面与节点
- 提供 `/modonomicon_tasks` 管理命令（列表、状态、完成、重置、进度调整、同步）