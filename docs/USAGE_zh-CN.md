# Modonomicon Tasks 使用手册

适用版本：`1.1.1`  
适用环境：Minecraft `1.21.1` / NeoForge `21.1.x` / Modonomicon `1.105.0+`

---

## 1. 安装与启用

1. 安装 Minecraft 1.21.1、对应版本的 NeoForge 与 Modonomicon。
2. 将 `modonomicon_tasks-<版本>.jar` 放入游戏或服务端的 `mods/` 目录。
3. 启动游戏。模组内置示例书 `modonomicon_tasks:guide`，可在创造模式物品栏或通过命令拿到示例书查阅。

可选依赖：

| 依赖 | 用途 |
| --- | --- |
| KubeJS 2101.7.x+ | 使用 `ModonomiconTasks` / `ModonomiconBooks` 脚本 API |
| ProbeJS 8.x | `/probejs dump` 后生成脚本类型提示 |
| 浏览器（Chrome / Edge 等） | 离线打开 `tools/modonomicon-book-studio.html` 编辑书籍 |

> 未安装 KubeJS 时，模组本体、数据包任务页、游戏内编辑器与离线编辑器均可正常工作。

---

## 2. 书页交互说明（玩家视角）

任务页 `modonomicon_tasks:task` 的上半部分沿用原版 Modonomicon 文本页：标题、分隔线、Markdown 正文全部照常显示；任务系统只占用页面底部的一行提示。

### 2.1 底部提示行

从左到右依次为：

| 元素 | 说明 |
| --- | --- |
| 任务图标 | 默认取提交物品图标，也可在任务中单独指定 `icon`；未解锁时显示原版锁头 |
| 需求物品图标 | 显示当前提交目标与数量角标；背包满足要求时右上角出现绿色像素对勾 |
| 完成按钮 | 背包满足提交要求后弹出，点击后由服务端扣除物品（若配置为消耗）并完成任务 |
| 编辑按钮 | 权限等级 2 的玩家可见，点击进入游戏内任务页编辑器 |

### 2.2 悬停与状态

- 悬停底部提示行：展开任务标题、任务说明、提交要求、当前进度、背包持有数量、是否消耗、前置任务与自动完成条件。
- 未满足前置任务或解锁条件：任务锁定，无法提交。
- 提交类任务：背包凑齐物品后可点击「完成」；`consume: false` 只检查不扣物品。
- 自动完成任务：不需要提交物品，满足进度 / 前置任务 / KubeJS 条件后自动完成。
- 已完成：图标显示绿色像素对勾；悬停可查看完成状态。
- 同一任务页有多个任务时：点击底部提示行可在任务间切换；完成当前任务后自动跳到下一个可进行的任务。
- `hide_when_locked: true` 时，任务在未解锁前不出现在底部提示行。

---

## 3. 使用数据包编写任务页

### 3.1 文件位置

任务页写在任意 Modonomicon 条目的 `pages` 数组中：

```text
data/<命名空间>/modonomicon/books/<书路径>/entries/<条目路径>.json
```

将数据包放入世界或服务端的 `datapacks/` 后，执行 `/reload`（客户端可能需要重新打开世界或书籍）。

### 3.2 完整任务页示例

```json
{
  "type": "modonomicon_tasks:task",
  "id": "tasks_main",
  "anchor": "tasks",
  "title": "最初的准备",
  "text": "先收集一些基础物资，再制作工作台。",
  "use_markdown_title": false,
  "show_title_separator": true,
  "tasks": [
    {
      "id": "gather_logs",
      "title": "收集橡木原木",
      "description": "砍伐橡木并带回 8 个橡木原木。",
      "icon": { "item": "minecraft:oak_log" },
      "submit": {
        "item": "minecraft:oak_log",
        "count": 8,
        "consume": true
      },
      "reward": {
        "items": [
          { "item": "minecraft:apple", "count": 2 }
        ],
        "xp": 5,
        "command": "say {player} 完成了收集橡木任务"
      }
    },
    {
      "id": "planks",
      "title": "制作木板",
      "description": "提交任意 4 个木板。",
      "requires": ["gather_logs"],
      "submit": {
        "tag": "minecraft:planks",
        "count": 4
      }
    },
    {
      "id": "craft_table",
      "title": "制作工作台",
      "description": "获得进度「石器时代」后自动完成。",
      "icon": { "item": "minecraft:crafting_table" },
      "requires": ["planks"],
      "complete_when": {
        "type": "modonomicon:advancement",
        "advancement_id": "minecraft:story/root"
      }
    }
  ]
}
```

### 3.3 页面字段

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `type` | 是 | 固定为 `modonomicon_tasks:task` |
| `title` | 否 | 页面标题；可写普通文本或语言键，缺省为空 |
| `text` | 否 | 页面上方正文，支持 Modonomicon Markdown |
| `use_markdown_title` | 否 | 标题是否按 Markdown 渲染，默认 `false` |
| `show_title_separator` | 否 | 是否显示标题分隔线，默认 `true` |
| `anchor` | 否 | 页面锚点，默认空字符串 |
| `id` | 否 | 游戏内编辑器使用的稳定页面 ID |
| `condition` | 否 | 页面解锁条件，与原版 Modonomicon 条件语法一致 |
| `tasks` | 否 | 任务数组，每个元素为一个任务定义 |

### 3.4 任务字段

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `id` | 是 | 任务 ID，可写相对路径或完整 `<命名空间>:<路径>`；相对路径按所属条目解析 |
| `title` | 否 | 任务标题，缺省为任务 ID |
| `description` | 否 | 任务说明，支持 Markdown；省略、空字符串或 `null` 均视为无说明（1.1.1 起不会崩溃） |
| `icon` | 否 | 任务图标物品栈，如 `{"item":"minecraft:oak_log"}`；缺省取提交物品的展示图标 |
| `submit` | 否 | 物品提交要求；不写时请配合 `complete_when` 自动完成，否则该任务不会在底部提示行生成提交图标 |
| `requires` | 否 | 前置任务 ID 数组，只有全部前置完成后任务才解锁 |
| `condition` | 否 | 额外解锁条件，可写单个条件对象或条件数组；与 `requires` 同时存在时需全部满足 |
| `complete_when` | 否 | 自动完成条件，单个条件对象或条件数组（数组为全部满足） |
| `reward` | 否 | 首次完成时发放的奖励 |
| `hide_when_locked` | 否 | 未解锁时是否隐藏任务，默认 `false` |

### 3.5 提交要求 `submit`

三选一，必须且只能使用其中一种匹配方式：

```json
{ "item": "minecraft:oak_log", "count": 8, "consume": true }
```

```json
{ "tag": "minecraft:planks", "count": 4, "consume": true }
```

```json
{ "items": ["minecraft:oak_planks", "minecraft:spruce_planks"], "count": 2, "consume": false }
```

| 字段 | 说明 |
| --- | --- |
| `item` | 单个物品（支持物品栈 JSON，可带组件）；填物品栈时可省略 `count`，默认取物品栈数量 |
| `tag` | 物品标签 ID，任意属于该标签的物品均可计入 |
| `items` | 可接受的物品列表，任意一种均可计入 |
| `count` | 需求数量，默认 `1`（`item` 为带数量物品栈时默认取其数量） |
| `consume` | 完成时是否扣除物品，默认 `true` |

### 3.6 奖励 `reward`

| 字段 | 说明 |
| --- | --- |
| `items` | 物品栈数组，如 `[{"item":"minecraft:apple","count":2}]` |
| `xp` | 经验点数，默认 `0` |
| `command` | 以权限等级 2 执行的控制台命令；`{player}` 会替换为玩家名 |

奖励仅在任务第一次完成时发放一次。

### 3.7 解锁条件

模组新增三种条件，可用于任务页 `condition`、条目 / 章节 / 分类的 `condition`，以及任务的 `condition` / `complete_when`：

```json
{ "type": "modonomicon_tasks:task_completed", "task_id": "modonomicon_tasks:gather_logs" }
```

```json
{
  "type": "modonomicon_tasks:all_tasks_completed",
  "tasks": ["modonomicon_tasks:gather_logs", "modonomicon_tasks:planks"]
}
```

```json
{
  "type": "modonomicon_tasks:any_tasks_completed",
  "tasks": ["modonomicon_tasks:gather_logs", "modonomicon_tasks:planks"]
}
```

KubeJS 自定义条件在 JSON 中这样引用：

```json
{ "type": "modonomicon_tasks:kjs", "id": "mypack:level_ten", "tooltip": "需要 10 级经验" }
```

`tooltip` 可省略，省略时使用脚本注册条件时提供的提示文本。任务 ID 省略命名空间时会按所在条目解析。

---

## 4. 游戏内任务页编辑器

### 4.1 打开方式

需要权限等级 2（OP / 创造模式管理员）：

- 打开带任务页的书，点击任务页右上角像素铅笔图标；
- 或执行 `/modonomicon_tasks editor` 打开任务页浏览器。

### 4.2 可编辑内容

- 新建、编辑、删除、恢复任务页；
- 页面标题、正文、锚点、页面解锁条件；
- 任务的增删、排序与全部字段：图标（支持「取主手」）、标题、说明、提交物品 / 标签 / 物品列表、数量、是否消耗、前置任务、KubeJS 条件、自动完成条件、奖励、锁定隐藏；
- 保存后自动写入世界存档并同步在线玩家，同时重建 Modonomicon 书数据。

### 4.3 存档与恢复

- 编辑器修改保存在当前世界存档的 `modonomicon_tasks_editor` SavedData 中，不会改写模组 jar 或数据包原始 JSON。
- 删除任务页后会保留可恢复记录；保存前可随时撤销，保存后也能在编辑器中再次恢复已删除的原页。
- 书页 / 条目的解锁在 Modonomicon 中是单调的：重置任务不会重新锁上已经解锁的书页或条目。

---

## 5. 管理命令

所有命令需要相应权限等级。

| 命令 | 说明 |
| --- | --- |
| `/modonomicon_tasks list` | 列出当前已加载的全部任务及提交要求 |
| `/modonomicon_tasks status [player]` | 查看自己或指定玩家的任务完成状态与进度 |
| `/modonomicon_tasks complete <player> <task>` | 直接完成任务并跳过提交检查 |
| `/modonomicon_tasks reset <player> <task>` | 重置任务完成状态与进度 |
| `/modonomicon_tasks progress <player> <task> set <value>` | 设置任务提交进度 |
| `/modonomicon_tasks progress <player> <task> add <value>` | 增加任务提交进度 |
| `/modonomicon_tasks progress <player> <task> remove <value>` | 减少任务提交进度 |
| `/modonomicon_tasks sync <player>` | 重新同步该玩家的任务状态与解锁条件 |
| `/modonomicon_tasks editor` | 打开游戏内任务页编辑器（权限等级 2） |

---

## 6. KubeJS 任务脚本 API

脚本放入 `kubejs/server_scripts/`，保存后执行 `/reload` 生效。删除脚本或再次 `/reload` 时会恢复原任务定义并重放当前脚本。

### 6.1 修改已有任务

```js
ModonomiconTasks.modifyTask('modonomicon_tasks:gather_logs', task => {
    task.setTitle('砍伐橡木');
    task.setDescription('收集 8 个橡木原木。');
    task.setIcon('minecraft:oak_log');
    task.setSubmitItem('minecraft:oak_log', 8, true);
    task.setRewardXp(50);
});

ModonomiconTasks.modifyTask('modonomicon_tasks:planks', task => {
    task.setRequires(['modonomicon_tasks:gather_logs']);
    task.addUnlockCondition('mypack:level_ten');
});

ModonomiconTasks.modifyTask('modonomicon_tasks:craft_table', task => {
    task.setCompleteWhenCondition('mypack:level_ten');
});
```

### 6.2 注册自定义条件

```js
ModonomiconTasks.registerCondition('mypack:level_ten', '需要 10 级经验', (player, ctx) => {
    return player.experienceLevel >= 10;
});

// 简化写法（无自定义 tooltip）
ModonomiconTasks.registerCondition('mypack:in_nether', (player, ctx) => {
    return player.level.dimension().location().toString() === 'minecraft:the_nether';
});
```

`ctx` 为 `ConditionContext`，提供：

- `getType()`
- `getBookId()`
- `getCategoryId()`
- `getEntryId()`
- `getPageNumber()`
- `hasPage()`

条件每秒在服务端评估一次，只在解锁状态变化时同步客户端。可在任何服务端脚本事件中按需调用 `ModonomiconTasks.refresh(player)` 立即刷新。

### 6.3 查询与玩家操作

```js
const all = ModonomiconTasks.getTasks();
const task = ModonomiconTasks.getTask('modonomicon_tasks:gather_logs');
if (task) {
    console.info(task.getTitle() + ' / requires=' + task.getRequires());
}

// 以下方法需要 ServerPlayer，例如在 PlayerEvents.loggedIn 中调用
// ModonomiconTasks.isCompleted(player, 'modonomicon_tasks:gather_logs');
// ModonomiconTasks.getProgress(player, 'modonomicon_tasks:planks');
// ModonomiconTasks.isAvailable(player, 'modonomicon_tasks:planks');
// ModonomiconTasks.complete(player, 'modonomicon_tasks:gather_logs', true);
// ModonomiconTasks.setProgress(player, 'modonomicon_tasks:planks', 2, true);
// ModonomiconTasks.addProgress(player, 'modonomicon_tasks:planks', 1, true);
// ModonomiconTasks.removeProgress(player, 'modonomicon_tasks:planks', 1, true);
// ModonomiconTasks.reset(player, 'modonomicon_tasks:planks');
// ModonomiconTasks.evaluate(player); // 重新评估自动完成条件
// ModonomiconTasks.refresh(player);  // 重新评估并强制同步
```

`complete / setProgress / addProgress / removeProgress` 的末尾 `grantRewards` 省略时默认为 `true`。

### 6.4 `TaskEditor` 常用方法

| 分类 | 方法 |
| --- | --- |
| 标题与图标 | `setTitle(text)`、`setTitleComponent(component)`、`setDescription(text)`、`setDescriptionComponent(component)`、`setIcon(itemId)`、`setIconStack(stack)` |
| 提交要求 | `setSubmitItem(itemId, count[, consume])`、`setSubmitStack(stack, count[, consume])`、`setSubmitTag(tagId, count[, consume])`、`setSubmitItems(itemIds, count, consume)`、`clearSubmit()` |
| 前置与解锁 | `setRequires(ids)`、`addRequires(ids)`、`clearRequires()`、`addUnlockCondition(conditionId)`、`clearUnlockConditions()`、`clearAvailability()` |
| 自动完成 | `setCompleteWhenAdvancement(advancementId)`、`setCompleteWhenTask(taskId)`、`setCompleteWhenTasks(taskIds, requireAll)`、`setCompleteWhenCondition(conditionId)`、`clearCompleteWhen()` |
| 奖励与显示 | `setRewardItems(itemIds)`、`setRewardXp(xp)`、`setRewardCommand(command)`、`setHideWhenLocked(boolean)` |

### 6.5 `TaskView` 只读属性

`getTasks()` / `getTask(id)` 返回 `TaskView`：

- `getId()` / `getTitle()` / `getDescription()` / `getIconItem()`
- `hasSubmit()` / `getSubmitMode()` / `getSubmitValue()` / `getSubmitCount()` / `isSubmitConsume()`
- `getRequires()` / `getUnlockConditions()`
- `getCompletionType()` / `getCompletionValue()`
- `getRewardItems()` / `getRewardXp()` / `getRewardCommand()`
- `isHideWhenLocked()`

---

## 7. KubeJS 书籍结构 API

服务端脚本全局绑定 `ModonomiconBooks`（别名 `Modonomicon`），用于在运行时读取、创建、修改、删除 Modonomicon 书籍、章节、条目、页面和任务页。完整示例见 `examples/kubejs/server_scripts/modonomicon_books_example.js`。

### 7.1 脚本生效机制

- 脚本修改不写回磁盘 JSON，而是在 Modonomicon 加载并构建书籍后执行，随后重建书数据并同步客户端。
- `/reload` 或删除脚本时，上一次脚本修改会自动回滚，再重放当前脚本。
- `modifyXxx` 只修改你显式调用的字段，其余原数据保留。
- `defineBook` 新建或整本替换同 ID 书籍；`addBook` 仅在 ID 不存在时可用。

### 7.2 创建整本书

```js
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

### 7.3 修改已有书籍

```js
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
    entry.clearPages();
    entry.addTextPage(page => {
        page.setTitle('由 KubeJS 生成的页面');
        page.setText('这一页完全由脚本定义。');
    });
});
```

> 条件设置方法（`setConditionKjs` 等）定义在基类 `BaseEditor` 上，返回 `BaseEditor`。请单独调用，不要在这些方法后面继续链式调用 `addTextPage` 等子类方法。

### 7.4 查询与删除

```js
const books = ModonomiconBooks.getBooks();
const book = ModonomiconBooks.getBook('modonomicon_tasks:guide');
const categories = ModonomiconBooks.getCategories('modonomicon_tasks:guide');
const allEntries = ModonomiconBooks.getEntries('modonomicon_tasks:guide', null);
const categoryEntries = ModonomiconBooks.getEntries('modonomicon_tasks:guide', 'basics');
const entry = ModonomiconBooks.getEntry('modonomicon_tasks:guide', 'basics/first_steps');

// ModonomiconBooks.removeEntry('mypack:guide', 'mypack:basics/first_steps');
// ModonomiconBooks.removeCategory('mypack:guide', 'mypack:basics');
// ModonomiconBooks.removeBook('mypack:guide');
```

### 7.5 ID 规则

- 书 ID：`<命名空间>:<bookPath>`，如 `mypack:guide`。
- 章节 ID：`<命名空间>:<categoryPath>` 或当前命名空间下的相对路径 `basics`。
- 条目 ID：完整形式为 `<命名空间>:<entryPath>`，如 `mypack:basics/first_steps`；也支持相对路径。
- 条目 JSON 中的 `category` 字段与前置条目使用不带命名空间的相对路径。
- 页面中的条件、任务 ID 若省略命名空间，会按当前条目的上下文解析。

### 7.6 API 分类速查

| 分类 | 方法 |
| --- | --- |
| 查询 | `getBooks()` / `getBook(id)` / `getCategories(bookId)` / `getCategory(bookId, categoryId)` / `getEntries(bookId[, categoryId])` / `getEntry(bookId, entryId)` |
| 书籍 | `addBook(id, editor)` / `defineBook(id, editor)` / `modifyBook(id, editor)` / `removeBook(id)` |
| 章节 | `addCategory(bookId, categoryId, editor)` / `modifyCategory(bookId, categoryId, editor)` / `removeCategory(bookId, categoryId)` |
| 条目 | `addEntry(bookId, categoryId, entryId, editor)` / `modifyEntry(bookId, entryId, editor)` / `removeEntry(bookId, entryId)` |
| 页面 | 在 `addXxxPage` / `editPage(index, editor)` 中配置 |

`BookEditor` 方法：

- 基本信息：`setName` / `setDescription` / `setTooltip` / `setCreativeTab` / `setSortNumber`
- 模型与物品：`setModel` / `setGenerateBookItem` / `setCustomBookItem`
- 视觉：`setFont` / `setBookOverviewTexture` / `setFrameTexture` / `setBookContentTexture` / `setCraftingTexture` / `setSinglePageTexture` / `setTurnPageSound` / `setDefaultTitleColor` / `setDefaultTextColor` / `setCategoryButtonIconScale` / `setTextOffsets`
- 行为：`setAutoAddReadConditions` / `setDisplayMode` / `setPageDisplayMode` / `setAllowOpenBooksWithInvalidLinks`

`CategoryEditor` 方法：

- `setName` / `setDescription` / `setIconItem` / `setIconTexture` / `setSortNumber` / `setDisplayMode`
- `setBackground` / `setBackgroundSize` / `setMaxScroll` / `setBackgroundTextureZoomMultiplier` / `setEntryTextures`
- `setShowCategoryButton` / `setEntryToOpen` / `clearEntryToOpen` / `setOpenEntryToOpenOnlyOnce`

`EntryEditor` 方法：

- `setName` / `setDescription` / `setIconItem` / `setIconTexture` / `setPosition` / `setX` / `setY` / `setSortNumber`
- `setBackgroundIndices` / `setHideWhileLocked` / `setShowWhenAnyParentUnlocked` / `setParents` / `setParent` / `clearParents`
- 页面：`getPageCount` / `getPageTypes` / `addTextPage` / `addTaskPage` / `addSpotlightPage` / `addImagePage` / `addEmptyPage` / `addPageJson` / `editPage(index, editor)` / `insertPage(index, json)` / `removePage(index)` / `clearPages`

`PageEditor` 方法：

- 通用：`setAnchor` / `setTitle` / `setText` / `setUseMarkdownTitle` / `setShowTitleSeparator`
- 任务页：`getTaskCount` / `setEditorId` / `addTask(taskId, editor)` / `editTask(index, editor)` / `removeTask(index)` / `clearTasks`
- 聚焦页：`setSpotlightItem`
- 图片页：`setImages` / `setBorder` / `setUseLegacyRendering`

条件方法（`BookEditor` / `CategoryEditor` / `EntryEditor` / `PageEditor` 通用）：

- `clearCondition` / `setConditionTrue` / `setConditionJson(json)`
- `setConditionKjs(id)` / `setConditionTaskCompleted(taskId)`
- `setConditionAllTasksCompleted(taskIds)` / `setConditionAnyTasksCompleted(taskIds)`
- `setConditionAdvancement(advancementId)` / `setConditionEntryUnlocked(entryId)` / `setConditionEntryRead(entryId)` / `setConditionModLoaded(modId)`

---

## 8. 离线单文件书籍编辑器

文件：`tools/modonomicon-book-studio.html`（`1.1.0+` 随仓库和 Release 提供）。无需联网、无需安装，直接用浏览器打开。

### 8.1 工作流程

1. 浏览器打开 `modonomicon-book-studio.html`。
2. 左侧树状导航编辑 `书籍 → 章节 → 条目 → 页面`：可新增、删除、切换章节 / 条目 / 页面，并调整页面与任务顺序。
3. 右侧表单编辑当前对象：
   - 书籍：命名空间、书路径、名称、模型、纹理、字体、默认颜色、偏移等；
   - 章节：名称、图标、背景、滚动区域、排序；
   - 条目：名称、图标、坐标、前置条目、条件；
   - 页面：文本页、任务页、聚焦页、图片页、空白页或自定义 JSON 页；
   - 任务页：标题、正文、页面条件及完整任务列表（提交要求、前置、解锁条件、自动完成、奖励、隐藏）。
4. 中间实时预览原版 Modonomicon 书页排版与底部任务提示行。
5. 编辑内容会自动保存在浏览器本地存储中。

### 8.2 导入与导出

| 按钮 | 作用 |
| --- | --- |
| 导入项目 | 读取本工具导出的项目 JSON，继续编辑 |
| 导入数据包 | 选择已有 Modonomicon 数据包文件夹，解析成可编辑项目 |
| 保存项目 | 下载项目 JSON 备份 |
| 生成 KJS 脚本 | 生成使用 `ModonomiconBooks.defineBook` 的完整服务端脚本，可复制或下载 |
| 导出数据包 ZIP | 生成标准 Modonomicon 数据包 ZIP，解压到 `datapacks/` 即可使用 |

导出的 KJS 脚本放入 `kubejs/server_scripts/` 后执行 `/reload`；导出的数据包 ZIP 解压到存档或服务端的 `datapacks/` 后执行 `/reload`。

---

## 9. 常见问题与排查

**任务说明为空会导致崩溃吗？**  
`1.1.1` 已修复：`description` 省略、空字符串或 `null` 都会按「无说明」处理。请确保使用 `1.1.1` 或更新版本。

**任务页不显示任务？**  
确认页面 `type` 为 `modonomicon_tasks:task`、`tasks` 数组内每项都有唯一的 `id`，并检查条目文件是否位于对应书籍的 `entries/` 目录。

**完成按钮不出现？**  
检查前置任务 `requires` 与解锁条件 `condition` 是否满足；提交物品数量是否足够；`tag` 是否属于对应物品标签。

**修改数据包或 KubeJS 后没变化？**  
执行 `/reload` 后重新打开书籍；KubeJS 脚本修改会在书籍重新构建后生效，必要时执行 `/modonomicon_tasks sync <player>`。

**重置任务后书页仍然解锁？**  
这是 Modonomicon 的解锁机制：书页与条目的解锁状态单调递增，重置任务不会回收已解锁页面。可用新存档或重置世界验证解锁流程。

**脚本中的条件方法无法继续链式调用？**  
`setConditionKjs` 等条件方法返回 `BaseEditor`，请在单独语句中调用，例如先写 `entry.setName(...)`，再写 `entry.setConditionKjs(...)`。

**KubeJS 中 `modifyTask` 没找到任务？**  
任务 ID 需使用完整 `<命名空间>:<路径>`，或与脚本所在上下文的条目 ID 匹配；可先执行 `/modonomicon_tasks list` 或 `ModonomiconTasks.getTasks()` 确认已加载的任务。