# 更新日志

## 未发布（文档与示例）

- 将 KubeJS 全 API 示例重构为「每个文件一个方法」：
  - 新增 `examples/kubejs/by_method/<方法名>/<API类型>.js`，共 181 个方法名、221 个单方法示例文件；同名方法聚合到同一个方法目录，目录内按 13 个 API 类型分文件，同名重载集中在同一个文件内全部展示
  - 覆盖 `ModonomiconTasks`、`TaskEditor`、`TaskView`、`ConditionContext`、`ModonomiconBooks`、`BookEditor`、`CategoryEditor`、`EntryEditor`、`PageEditor`、`BaseEditor`、`BookView`、`CategoryView`、`EntryView`
  - 每个文件带最小前置上下文，可单独复制到 `kubejs/server_scripts/` 后 `/reload` 使用；临时书与条件统一使用 `kjsdemo` 命名空间并按方法区分
  - 新增示例说明 `examples/kubejs/README.md` 与逐方法索引 `examples/kubejs/INDEX.md`，并同步重写 `docs/KJS_FULL_API_COVERAGE.md`
  - 移除原先合并式的 `01_modonomicon_tasks_full_api.js` / `02_modonomicon_books_full_api.js` 与 `examples/kubejs/README_FULL_API.md`、`examples/kubejs/API_COVERAGE.md`（内容已拆分到 `by_method/`）
- 修正示例书默认文字颜色：`by_method/setDefaultTextColor/BookEditor.js` 正文改为深色 `0x2B2118`、`by_method/setDefaultTitleColor/BookEditor.js` 标题改为深棕 `0x6B4A1E`（避免羊皮纸书页全白）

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