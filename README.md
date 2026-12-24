# Modonomicon Tasks

面向 Minecraft **1.21.1 / NeoForge** 的 [Modonomicon](https://github.com/klikli-dev/modonomicon) 附属模组：在模组秘典书的原版书页上加入底部任务提示、物品提交、自定义解锁条件，以及游戏内可视化任务页编辑器。

> Task page addon for Modonomicon on Minecraft 1.21.1 NeoForge: original book page text plus a bottom Thaumcraft-style task hint, inventory-checked item submission, task-based unlock conditions for pages/entries, and an in-game visual editor. Licensed under MIT.

> 详细安装、数据包、游戏内编辑器、KubeJS 与离线编辑器用法见 [使用手册](docs/USAGE_zh-CN.md)。

## 功能特性

- **数据驱动任务页**：使用 `modonomicon_tasks:task` 页面类型，可在任意 Modonomicon 书籍条目中声明任务页；页面上方沿用原版 Modonomicon 的标题/分隔线与完整 Markdown 正文排版，只保留底部一行任务提示。
- **任务页右侧栏（1.1.5+，1.1.6 扩展）**：任务页右侧可展开可滚动的侧栏，查看任务文本、键值对数据或点击关联书页链接；条目可带 16×16 物品图标（`icon`），文本块与数据行的值可由 KJS 注册的 provider 实时更新（`ModonomiconTasks.registerSidebarData`，每 0.5 秒同步变化值，取不到时回退到静态值）。数据包用 `sidebar` JSON 定义，KJS 用 `page.setSidebarTitle / addSidebarText / addSidebarData / addSidebarDynamicData / addSidebarDynamicText / addSidebarLink / addSidebarLinkAnchor / setSidebarEntryIcon` 定义；点击书页右侧小标签或按 Esc 收起/展开，链接跳转保留返回历史。
- **物品提交任务**：
  - 同一页有多个任务时，点击底部提示行可切换任务；已完成的任务会自动切换到下一个可进行任务
  - 支持单个物品、物品标签（如 `#minecraft:planks`）、物品列表（任意一种）三种匹配方式
  - 支持配置需求数量与是否消耗物品
  - 参考神秘时代 Thaumonomicon 交互：移除任务板列表与详情面板，任务页底部只保留一行小型需求物品提示
  - 视觉延续原版 Modonomicon 书页：原版锁头图标、奶油/金色像素图标按钮（悬停换金色）、原版调色板与原生 tooltip 排版
  - 悬停图标展开完整要求（匹配物品、需求数量、已提交进度、背包持有数量、是否消耗）
  - 背包备齐后图标角标出现绿色像素对勾，并弹出居中的像素对勾「完成」按钮，点击后由服务端扣除物品并完成任务
  - 已完成显示绿色像素对勾，条件自动完成显示沙漏图标；悬停底部提示行可查看任务状态
  - **点击对勾完成**：无提交物品要求的任务可设置特殊完成条件 `modonomicon_tasks:click`（KJS：`task.setCompleteWhenClick()`），解锁后底部直接弹出居中的对勾完成按钮，点击即可直接完成并发放奖励
- **自动完成任务**：支持原版进度、指定任务完成、全部任务完成、任意任务完成等自动完成条件。
- **拓展解锁条件**：
  - `modonomicon_tasks:task_completed`
  - `modonomicon_tasks:all_tasks_completed`
  - `modonomicon_tasks:any_tasks_completed`
  - 可作为书页或条目的 `condition`，完成后解锁后一页或后一个节点
- **游戏内可视化任务页编辑器（1.0.2+）**：
  - 管理员（权限等级 2）可在任务页右上角点击像素铅笔图标，或执行 `/modonomicon_tasks editor`
  - 新建 / 编辑 / 删除 / 恢复任务页，编辑页面标题、正文、页面解锁条件
  - 增删改任务、调整顺序，编辑任务图标（支持「取主手」）、前置任务、提交方式、数量、消耗、自动完成条件等
  - 保存到世界存档并自动同步在线玩家，自动重建 Modonomicon 书数据
- **管理命令**：
  - `/modonomicon_tasks list`
  - `/modonomicon_tasks status [player]`
  - `/modonomicon_tasks complete <player> <task>`
  - `/modonomicon_tasks reset <player> <task>`
  - `/modonomicon_tasks progress <player> <task> set|add|remove <value>`
  - `/modonomicon_tasks sync <player>`
  - `/modonomicon_tasks editor`（需权限等级 2）
- **KubeJS 脚本支持（1.0.3+，可选）**：
  - 全局绑定 `ModonomiconTasks`（`server_scripts`），可用脚本修改任务、注册自定义解锁条件、完成任务/重置/调整进度
  - 书籍结构脚本 API（1.1.0+）：全局绑定 `ModonomiconBooks`（别名 `Modonomicon`），可在服务端脚本中读取、创建、修改、删除 Modonomicon 书籍、章节、条目、页面和任务页，或基于原版书籍定义整本替换书
  - 支持 ProbeJS：执行 `/probejs dump` 后自动生成 `ModonomiconTasks`、`TaskView`、`TaskEditor`、`ConditionContext` 等类型提示
  - 单文件可视化编辑器：`tools/modonomicon-book-studio.html`，离线打开即可编辑整本书、实时预览原版书页排版，并导出数据包 ZIP 或生成可直接使用的 KubeJS 书籍脚本
  - KubeJS 不是必需依赖；未安装 KubeJS 时模组功能不受影响
- **示例内容**：模组内置一本示例任务书 `modonomicon_tasks:guide`，便于直接进入游戏体验。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x（开发环境 21.1.265） |
| Modonomicon | 1.105.0+（开发环境 1.123.4） |
| KubeJS（可选） | 1.21.1 NeoForge 2101.7.x+ |
| ProbeJS（可选） | 8.x（仅用于生成 KJS 类型提示） |
| Java | 21 |

## 安装

1. 安装 Minecraft 1.21.1 与对应版本的 NeoForge。
2. 将 Modonomicon 与构建好的 `modonomicon_tasks-<version>.jar` 放入游戏 `mods/` 目录。
3. 启动游戏即可体验示例任务书与命令。

## KubeJS 脚本 API（1.0.3+）

将脚本放入 `kubejs/server_scripts/`（快速示例见 `examples/kubejs/server_scripts/modonomicon_tasks_example.js`，覆盖全部公开方法的单方法示例见 `examples/kubejs/by_class/`（按 API 类型分组、同类共享一本示例书），说明见 `examples/kubejs/README.md`、索引见 `examples/kubejs/INDEX.md`），修改后执行 `/reload` 即可生效；脚本被删除或重载后任务会恢复原定义并重新应用当前脚本。

```js
// 注册自定义解锁条件（可作为任务解锁/自动完成条件，也可在书 JSON 中使用 modonomicon_tasks:kjs）
ModonomiconTasks.registerCondition('mypack:level_ten', '需要 10 级经验', (player, ctx) => {
    return player.experienceLevel >= 10;
});

// 修改任务：只改你调用的字段，其余字段保持原样
ModonomiconTasks.modifyTask('modonomicon_tasks:gather_logs', task => {
    task.setTitle('砍伐橡木');
    task.setDescription('收集 4 个橡木原木。');
    task.setSubmitItem('minecraft:oak_log', 4, false);
    task.setRewardXp(50);
});

// 增加解锁条件 / 自动完成条件
ModonomiconTasks.modifyTask('modonomicon_tasks:planks', task => {
    task.setRequires(['modonomicon_tasks:gather_logs']); // 前置任务
    task.addUnlockCondition('mypack:level_ten');          // 附加 KJS 条件
});
ModonomiconTasks.modifyTask('modonomicon_tasks:craft_table', task => {
    task.setCompleteWhenCondition('mypack:level_ten');    // 满足 KJS 条件自动完成
});

// 查询
const all = ModonomiconTasks.getTasks();
const task = ModonomiconTasks.getTask('modonomicon_tasks:gather_logs');
console.info(task.getTitle() + ' / requires=' + task.getRequires() + ' / kjs=' + task.getUnlockConditions());

// 操作玩家任务（在拥有 ServerPlayer 的事件中调用）
// ModonomiconTasks.complete(player, 'modonomicon_tasks:gather_logs', true);
// ModonomiconTasks.setProgress(player, 'modonomicon_tasks:planks', 2);
// ModonomiconTasks.addProgress(player, 'modonomicon_tasks:planks', 1);
// ModonomiconTasks.removeProgress(player, 'modonomicon_tasks:planks', 1);
// ModonomiconTasks.reset(player, 'modonomicon_tasks:planks');
// ModonomiconTasks.evaluate(player); // 重新评估自动完成条件
// ModonomiconTasks.refresh(player);  // 重新评估条件并强制同步任务/解锁状态
```

### API 一览

| 分类 | 方法 | 说明 |
| --- | --- | --- |
| 查询 | `getTasks()` / `getTask(id)` / `hasTask(id)` / `getTaskCount()` | 返回只读 `TaskView` 快照；`TaskView` 提供 `getId/getTitle/getDescription/getSubmitMode/getSubmitValue/getSubmitCount/getRequires/getUnlockConditions/getCompletionType/getCompletionValue/isManualCompletion` 等 getter |
| 修改任务 | `modifyTask(id, task => { ... })` | `TaskEditor` 提供 `setTitle/setDescription/setIcon/setIconStack/clearSubmit/setSubmitItem/setSubmitStack/setSubmitTag/setSubmitItems/setRequires/addRequires/clearRequires/addUnlockCondition/clearUnlockConditions/clearAvailability/setCompleteWhenClick/setCompleteWhenAdvancement/setCompleteWhenTask/setCompleteWhenTasks/setCompleteWhenCondition/clearCompleteWhen/setRewardItems/setRewardXp/setRewardCommand/setHideWhenLocked` |
| 解锁条件 | `registerCondition(id, player => bool)`；`registerCondition(id, tooltip, (player, ctx) => bool)`；`unregisterCondition(id)`；`hasCondition(id)`；`getConditions()` | `ctx` 为 `ConditionContext`，提供 `getType/getBookId/getCategoryId/getEntryId/getPageNumber/hasPage` |
| 玩家操作 | `isCompleted` / `getProgress` / `isAvailable` / `complete` / `reset` / `setProgress` / `addProgress` / `removeProgress` | 首个参数均为 `ServerPlayer`；`complete/setProgress/addProgress/removeProgress` 支持可选末尾 `grantRewards: boolean` 参数 |
| 刷新 | `evaluate(player)` / `refresh(player)` / `refreshAll()` | 重新评估自动完成条件、KJS 解锁条件并同步 |

条件也可直接写在书 JSON 中（任务、书页、条目、分类的 `condition` 字段均可用）：

```json
{"type": "modonomicon_tasks:kjs", "id": "mypack:level_ten", "tooltip": "需要 10 级经验"}
```

KJS 条件会在服务端每秒评估一次，仅在解锁状态变化时同步客户端；`modifyTask` 的修改会自动同步到已安装模组的客户端（重建书数据）。

## KubeJS 书籍与页面脚本 API（1.1.0+）

服务端脚本（`kubejs/server_scripts/`）中可使用全局绑定 `ModonomiconBooks`（别名 `Modonomicon`）在运行时修改 Modonomicon 已加载的书籍结构；脚本修改不会写回磁盘 JSON，而是排队到 Modonomicon 数据加载并构建完成后执行，随后重建书数据并同步客户端。`/reload` 或删除脚本时会自动回滚上一次脚本修改并重放当前脚本。快速示例见 `examples/kubejs/server_scripts/modonomicon_books_example.js`；覆盖全部书籍/页面/任务编辑方法的单方法示例见 `examples/kubejs/by_class/`，逐方法覆盖清单见 `docs/KJS_FULL_API_COVERAGE.md`。

```js
// 定义整本新书（同 ID 已存在时替换；仅定义当前数据里没有的书时也可用 addBook）
ModonomiconBooks.defineBook('mypack:guide', book => {
    book.setName('旅者手记');
    book.setDescription('一本记录探索与发现的随身手册。');
    book.setTooltip('旅者手记 · 探索入门');
    book.setCreativeTab('misc');
    book.setModel('modonomicon:modonomicon_green');
    book.setDisplayMode('node');
    book.setPageDisplayMode('double_page');
    book.setTextOffsets(5, 0, -5, 0);
});

ModonomiconBooks.addCategory('mypack:guide', 'mypack:basics', category => {
    category.setName('最初的摸索');
    category.setIconItem('minecraft:oak_log');
    category.setSortNumber(0);
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
    category.setBackgroundSize(512, 512);
    category.setMaxScroll(512, 256);
    category.setBackgroundTextureZoomMultiplier(1.0);
    category.setEntryTextures('modonomicon:textures/gui/entry_textures.png');
});

ModonomiconBooks.addEntry('mypack:guide', 'mypack:basics', 'mypack:basics/first_steps', entry => {
    entry.setName('启程');
    entry.setDescription('收集木头并制作第一张工作台。');
    entry.setIconItem('minecraft:oak_log');
    entry.setPosition(0, 0);
    entry.setSortNumber(0);
    entry.setShowWhenAnyParentUnlocked(false);

    entry.addTextPage(page => {
        page.setAnchor('welcome');
        page.setTitle('欢迎，旅者');
        page.setText('欢迎来到 **旅者手记**。\n\n- 翻动书页阅读正文\n- 悬停在底部图标查看任务要求');
    });

    entry.addTaskPage(page => {
        page.setTitle('最初的准备');
        page.setText('先收集一些基础物资，再制作工作台。');
        page.addTask('gather_logs', task => {
            task.setTitle('收集橡木原木');
            task.setDescription('砍伐橡木并带回 8 个橡木原木。');
            task.setIcon('minecraft:oak_log');
            task.setSubmitItem('minecraft:oak_log', 8, true);
            task.setRewardXp(5);
        });
    });
});
```

### 修改原版 / 已有书籍

```js
// 修改任意已加载的 Modonomicon 书籍（保留未设置的字段与原数据）
ModonomiconBooks.modifyBook('modonomicon_tasks:guide', book => {
    book.setName('模组秘典：任务（脚本版）');
    book.setDefaultTitleColor(0xFFAA00);
});

ModonomiconBooks.modifyCategory('modonomicon_tasks:guide', 'modonomicon_tasks:basics', category => {
    category.setName('任务入门（已修改）');
    category.setSortNumber(2);
    category.setConditionKjs('mypack:level_ten');
});

ModonomiconBooks.modifyEntry('modonomicon_tasks:guide', 'modonomicon_tasks:basics/first_steps', entry => {
    entry.setName('第一步（已修改）');
    entry.setPosition(1, 0);
    entry.clearPages(); // 或 addTextPage(...) / insertPage(index, json) 等重建页面
    entry.addTextPage(page => {
        page.setTitle('由 KubeJS 生成的页面');
        page.setText('这一页完全由脚本定义。');
    });
});
```

### 查询与删除

```js
const books = ModonomiconBooks.getBooks();                          // BookView 列表
const book = ModonomiconBooks.getBook('modonomicon_tasks:guide');   // BookView 或 null
const categories = ModonomiconBooks.getCategories('modonomicon_tasks:guide');
const entries = ModonomiconBooks.getEntries('modonomicon_tasks:guide', null); // 不传 categoryId 时返回全部条目
const entry = ModonomiconBooks.getEntry('modonomicon_tasks:guide', 'basics/first_steps');

// ModonomiconBooks.removeEntry('mypack:guide', 'mypack:basics/first_steps');
// ModonomiconBooks.removeCategory('mypack:guide', 'mypack:basics');
// ModonomiconBooks.removeBook('mypack:guide');
```

### 书籍脚本 API 一览

| 分类 | 方法 | 说明 |
| --- | --- | --- |
| 查询 | `getBooks()` / `getBook(id)` / `getCategories(bookId)` / `getCategory(bookId, categoryId)` / `getEntries(bookId, categoryId)` / `getEntry(bookId, entryId)` | 返回只读 `BookView` / `CategoryView` / `EntryView` 快照；ID 可写完整命名空间或相对路径 |
| 书籍 | `addBook(bookId, book => {})` / `defineBook(bookId, book => {})` / `modifyBook(bookId, book => {})` / `removeBook(bookId)` | `addBook` 要求 ID 不存在；`defineBook` 新建或替换同 ID 书；`BookEditor` 支持 `setName/setDescription/setTooltip/setCreativeTab/setModel/setGenerateBookItem/setCustomBookItem/setFont/setBookOverviewTexture/setFrameTexture/setBookContentTexture/setCraftingTexture/setTurnPageSound/setSinglePageTexture/setDefaultTitleColor/setDefaultTextColor/setCategoryButtonIconScale/setAutoAddReadConditions/setDisplayMode/setPageDisplayMode/setAllowOpenBooksWithInvalidLinks/setTextOffsets` |
| 章节 | `addCategory(bookId, categoryId, c => {})` / `modifyCategory(...)` / `removeCategory(bookId, categoryId)` | `CategoryEditor` 支持 `setName/setDescription/setIconItem/setIconTexture/setSortNumber/setDisplayMode/setBackground/setBackgroundSize/setMaxScroll/setBackgroundTextureZoomMultiplier/setEntryTextures/setShowCategoryButton/setEntryToOpen/clearEntryToOpen/setOpenEntryToOpenOnlyOnce` |
| 条目 | `addEntry(bookId, categoryId, entryId, e => {})` / `modifyEntry(bookId, entryId, e => {})` / `removeEntry(bookId, entryId)` | `EntryEditor` 支持 `setName/setDescription/setIconItem/setIconTexture/setPosition/setX/setY/setSortNumber/setBackgroundIndices/setHideWhileLocked/setShowWhenAnyParentUnlocked/setParents/setParent/clearParents`；页面方法 `getPageCount/getPageTypes/addTextPage/addTaskPage/addSpotlightPage/addImagePage/addEmptyPage/addPageJson/editPage/insertPage/removePage/clearPages` |
| 页面 | 在 `addXxxPage(page => {})` / `editPage(index, page => {})` 中配置 | 通用 `setAnchor/setTitle/setText/setUseMarkdownTitle/setShowTitleSeparator`；任务页 `setEditorId/addTask/editTask/removeTask/clearTasks`；任务页右侧栏 `setSidebarTitle/setSidebarOpenByDefault/addSidebarText/addSidebarData/addSidebarDynamicData/addSidebarDynamicText/addSidebarLink/addSidebarLinkAnchor/setSidebarEntryIcon/clearSidebar`；实时数据 provider `ModonomiconTasks.registerSidebarData/unregisterSidebarData/hasSidebarData/getSidebarDataIds`；聚焦页 `setSpotlightItem`；图片页 `setImages/setBorder/setUseLegacyRendering`；任意原生页面 JSON 可用 `addPageJson(json) / insertPage(index, json)` |
| 任务 | 在任务页 `addTask(taskId, task => {})` / `editTask(index, task => {})` 中配置 | `TaskEditor.create(taskId)` 新建任务；支持 `setTitle/setDescription/setIcon/setSubmitItem/setSubmitTag/setSubmitItems/clearSubmit/setRequires/addRequires/clearRequires/addUnlockCondition/clearUnlockConditions/setCompleteWhenAdvancement/setCompleteWhenTask/setCompleteWhenTasks/setCompleteWhenCondition/clearCompleteWhen/setRewardItems/setRewardXp/setRewardCommand/setHideWhenLocked` |
| 条件 | 任意 `BookEditor` / `CategoryEditor` / `EntryEditor` / `PageEditor` 可用 | `clearCondition` / `setConditionTrue` / `setConditionKjs` / `setConditionTaskCompleted` / `setConditionAllTasksCompleted` / `setConditionAnyTasksCompleted` / `setConditionAdvancement` / `setConditionEntryUnlocked` / `setConditionEntryRead` / `setConditionModLoaded` / `setConditionJson` |

> ID 规则：书 ID 为 `<命名空间>:<bookPath>`；章节 ID、条目 ID 为 `<命名空间>:<categoryPath>` / `<命名空间>:<entryPath>`，也可省略前缀使用当前书籍命名空间；条目 JSON 的 `category` 字段与前置条目使用不带命名空间的相对路径。脚本中设置的修改会在 `BookScriptService` 重放阶段执行，Modonomicon 重载书籍数据后也会自动重新应用。

## 单文件可视化书籍编辑器

仓库内提供离线单文件工具 `tools/modonomicon-book-studio.html`（无需联网、无外部依赖，直接用浏览器打开）：

- 树状导航编辑 **书籍 → 章节 → 条目 → 页面**，支持新增、删除、排序与切换
- 编辑书籍纹理/模型/字体/颜色/偏移，章节背景与滚动区域，条目坐标/图标/前置条件
- 支持文本、任务、聚焦、图片、空白与任意原生 JSON 页面，并可编辑页面条件、完整任务体系（提交要求、自动完成、前置任务、奖励等）以及任务页右侧栏（文本块 / 数据行 / 页面链接，可设置物品图标与实时数据 ID，自动导出 `sidebar` JSON 与 KJS 侧栏方法）
- 右侧使用 **Canvas 2D 原生渲染** 1:1 还原游戏内界面（按 DPR 自动 4×–6× 超采样）：双页/单页书页、聚光灯页、图片页、空白页、节点概览（章节标签/连接线/搜索与书签按钮/未读标记）、索引模式、底部任务提示行与任务页右侧栏（标签展开/收起、滚轮滚动、物品图标与缩进、链接跳转、缺失链接提示；离线预览动态条目显示回退值）；支持悬停原版 tooltip、点击翻页/进入条目，并可切换任务状态（备齐/未备齐/未解锁/已完成）与显示编辑按钮。所有 GUI 贴图、ASCII 字体图集和物品图标均已内嵌，离线可用
- 一键导出 **数据包 ZIP**（可直接解压到 `datapacks/`）、保存/导入项目 JSON、从已有数据包文件夹导入，或生成/复制/下载 **KubeJS 书籍脚本**

## 构建

需要 JDK 21：

```bash
./gradlew build
```

构建产物位于 `build/libs/modonomicon_tasks-<version>.jar`。

本地调试可运行客户端或服务端：

```bash
./gradlew runClient
./gradlew runServer
```

## 项目结构

```text
src/main/java/com/xuanfeiboss/modonomicon_tasks/
├── book/        # 任务页类型 BookTaskPage、任务定义 TaskDefinition、右侧栏 TaskSidebar
├── condition/   # 扩展解锁条件（task_completed / all_tasks_completed / any_tasks_completed）
├── task/        # 任务目录、状态管理、背包匹配、存档与客户端缓存
├── client/      # 原版书页 + 底部任务提示渲染、按钮与编辑器界面（client/editor）
├── editor/      # 编辑器数据模型、JSON 序列化、SavedData 与服务端应用逻辑
├── network/     # 网络载荷与注册
├── command/     # /modonomicon_tasks 命令
├── event/       # 服务端 tick、进度、数据同步事件
├── script/      # KubeJS 任务脚本 API 与生命周期（纯 Java，不依赖 KubeJS）
├── bookscript/  # 书籍/章节/条目/页面运行时编辑与 KJS 书籍 API
└── kubejs/      # KubeJS 插件入口（仅安装 KubeJS 时由 kubejs.plugins.txt 加载）

src/main/resources/
├── assets/modonomicon_tasks/lang/   # 中英文语言文件
└── data/modonomicon_tasks/          # 示例书、任务页 JSON 定义
```

## 说明

- 编辑器修改按世界存档分别保存（`modonomicon_tasks_editor` SavedData），不会改动模组 jar 内的原始书籍 JSON。
- 删除原任务页时保留可恢复记录，可在保存前随时点击「恢复」撤销；已删除并保存的原页也可以在编辑器中再次恢复。
- 书页解锁状态在 Modonomicon 中本身是单调的：重置任务进度不会重新锁上已解锁的书页或条目。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。