# Modonomicon Tasks 使用手册

适用版本：`1.1.4`  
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
| 需求物品图标 | 显示当前提交目标与数量角标；背包满足要求时右上角出现绿色像素对勾；已完成显示绿色对勾，自动完成任务显示沙漏 |
| 完成按钮 | 提交类任务在背包满足提交要求后弹出；设置特殊完成条件 `modonomicon_tasks:click` 且无提交要求的任务解锁后直接弹出，点击对勾即可直接完成任务并发放奖励 |
| 编辑按钮 | 权限等级 2 的玩家可见，点击进入游戏内任务页编辑器 |

### 2.2 悬停与状态

- 悬停底部提示行：展开任务标题、任务说明、提交要求、当前进度、背包持有数量、是否消耗、前置任务与自动完成条件。
- 未满足前置任务或解锁条件：任务锁定，无法提交。
- 提交类任务：背包凑齐物品后可点击「完成」；`consume: false` 只检查不扣物品。
- 点击完成任务：不设置 `submit`，并把 `complete_when` 设为 `{"type":"modonomicon_tasks:click"}`（KJS：`task.setCompleteWhenClick()`）时，解锁后底部直接弹出居中的对勾按钮，点击即可直接完成（不消耗物品，可正常配置奖励）；悬停底部提示行可查看标题、说明与「无额外要求」提示。
- 自动完成任务：不提交物品但配置了进度 / 前置任务 / KubeJS 等自动完成条件，满足条件后自动完成，图标显示沙漏。
- 既没有 `submit`、也没有 `complete_when` 的任务不会显示对勾按钮；需要点击完成时必须显式设置 `modonomicon_tasks:click` 条件。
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
| `sidebar` | 否 | 任务页右侧栏定义：可填对象 `{title, open_by_default, entries}` 或直接填条目数组；为空时任务页不显示侧栏标签 |

### 3.4 任务页右侧栏 `sidebar`

任务页打开时会在书页右边缘显示一个小标签，点击即可展开右侧栏；再次点击标签、右上角 X 或按 `Esc` 收起。侧栏内容用 `entries` 数组定义，支持三种条目：

| 条目 `type` | 字段 | 说明 |
| --- | --- | --- |
| `text` | `title`、`text` | 带标题的文本块；支持 `\n` 换行，自动换行并支持鼠标滚轮滚动 |
| `data` | `key`、`value`（也可写 `label`/`value`） | 键值对数据行：上方显示键，下方显示值 |
| `link` | `label`、`entry`、`book`（可选）、`page`（可选，0 开始，-1 为默认页）、`anchor`（可选，优先于 `page`） | 可点击的蓝色链接；点击后打开目标书/条目的指定页或锚点页，并把当前页压入返回历史；目标不存在时显示灰色并在悬停提示中说明 |
| 通用可选 | `icon`（别名 `icon_item`） | 条目左侧绘制 16×16 物品图标（物品 ID，如 `minecraft:gold_ingot`）；文本整体右移 18px，悬停图标显示物品名；留空或无效 ID 不显示图标 |
| `text` / `data` 可选 | `provider`（别名 `data_provider` / `dynamic`） | KJS 实时数据 ID（见 `ModonomiconTasks.registerSidebarData`）；已注册时用实时值替换 `text` / `value`，未注册、返回 `null` 或抛错时显示原来的 `text` / `value` 作为回退值 |

`sidebar` 顶层字段：`title`（标题，省略时显示“任务资料”）、`open_by_default`（首次打开任务页是否默认展开，默认 `false`）、`entries`（条目数组）。`entry` 省略命名空间时按所属书命名空间解析，`book` 省略时表示当前书。`provider` 建议写完整 ID；省略命名空间时 `registerSidebarData` 与侧栏页面都会按默认命名空间解析（`modonomicon_tasks` 或所属书命名空间）。

```json
{
  "type": "modonomicon_tasks:task",
  "title": "任务示例",
  "text": "任务页正文。",
  "sidebar": {
    "title": "任务资料",
    "open_by_default": false,
    "entries": [
      { "type": "data", "key": "任务类型", "value": "物品提交", "icon": "minecraft:book" },
      { "type": "data", "key": "冒险者等级", "value": "等待数据", "icon": "minecraft:experience_bottle", "provider": "yourpack:level" },
      { "type": "text", "title": "提示", "text": "先完成底部当前任务。\n\n右侧栏可上下滚动。" },
      { "type": "link", "label": "相关页面：后续任务", "entry": "modonomicon_tasks:basics/crafting_goal", "anchor": "final_tasks", "icon": "minecraft:crafting_table" }
    ]
  },
  "tasks": []
}
```

### 3.5 任务字段

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `id` | 是 | 任务 ID，可写相对路径或完整 `<命名空间>:<路径>`；相对路径按所属条目解析 |
| `title` | 否 | 任务标题，缺省为任务 ID |
| `description` | 否 | 任务说明，支持 Markdown；省略、空字符串或 `null` 均视为无说明（1.1.1 起不会崩溃） |
| `icon` | 否 | 任务图标物品栈，如 `{"item":"minecraft:oak_log"}`；缺省取提交物品的展示图标 |
| `submit` | 否 | 物品提交要求；不写时可配合 `complete_when`；要点击对勾直接完成，需把 `complete_when` 设为特殊条件 `{"type":"modonomicon_tasks:click"}`；既不写 `submit` 又不写 `complete_when` 时不会显示对勾按钮 |
| `requires` | 否 | 前置任务 ID 数组，只有全部前置完成后任务才解锁 |
| `condition` | 否 | 额外解锁条件，可写单个条件对象或条件数组；与 `requires` 同时存在时需全部满足 |
| `complete_when` | 否 | 完成条件，单个条件对象或条件数组（数组为全部满足）；设为 `{"type":"modonomicon_tasks:click"}` 且无 `submit` 时表示点击对勾直接完成（不能与 `submit` 同用） |
| `reward` | 否 | 首次完成时发放的奖励 |
| `hide_when_locked` | 否 | 未解锁时是否隐藏任务，默认 `false` |

### 3.6 提交要求 `submit`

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

### 3.7 奖励 `reward`

| 字段 | 说明 |
| --- | --- |
| `items` | 物品栈数组，如 `[{"item":"minecraft:apple","count":2}]` |
| `xp` | 经验点数，默认 `0` |
| `command` | 以权限等级 2 执行的控制台命令；`{player}` 会替换为玩家名 |

奖励仅在任务第一次完成时发放一次。

### 3.8 解锁条件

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

### 3.9 点击对勾完成条件 `modonomicon_tasks:click`

无提交物品要求的任务可以显式配置特殊完成条件，使其在解锁后直接显示底部对勾按钮，点击即完成：

```json
{
  "id": "first_step",
  "title": "第一步",
  "description": "完成一下",
  "complete_when": { "type": "modonomicon_tasks:click" }
}
```

该完成条件不能与 `submit` 同时使用，也不要用在数组里与其他条件组合。完成该任务后，后续页面或条目使用内置解锁条件即可解锁：

```json
{
  "condition": { "type": "modonomicon_tasks:task_completed", "task_id": "kubejs:first_step" }
}
```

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

脚本放入 `kubejs/server_scripts/`，保存后执行 `/reload` 生效。删除脚本或再次 `/reload` 时会恢复原任务定义并重放当前脚本。服务端全局绑定为 `ModonomiconTasks`。

> ID 规则：`ModonomiconTasks` 顶层方法中的任务/条件 ID 若省略命名空间，默认使用 `modonomicon_tasks`（例如 `'gather_logs'` 等价于 `'modonomicon_tasks:gather_logs'`）；`TaskEditor` 与书页编辑器内部解析相对 ID 时，使用当前任务/条目所在命名空间。玩家参数必须是 `ServerPlayer`，传入 `null` 时查询返回 `false` / `0`，操作类方法直接无效果。

### 6.1 修改已有任务示例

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

### 6.2 `ModonomiconTasks` 全局方法一览

#### 查询任务

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getTasks()` | `List<TaskView>` | 返回当前已加载全部任务的只读快照 |
| `getTask(taskId)` | `TaskView` 或 `null` | 按 ID 查询单个任务，不存在返回 `null` |
| `hasTask(taskId)` | `boolean` | 判断指定任务 ID 是否已加载 |
| `getTaskCount()` | `int` | 返回当前已加载任务总数 |

#### 修改任务与注册自定义条件

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `modifyTask(taskId, task => { ... })` | `boolean` | 为指定任务登记修改器，回调收到可链式调用的 `TaskEditor`；修改会在书籍构建完成后应用，并在 `/reload` 后重放。`task` 回调为 `null` 时返回 `false` |
| `registerCondition(id, player => bool)` | `boolean` | 注册无自定义 tooltip 的 KubeJS 解锁条件，回调只收到 `ServerPlayer`；注册成功返回 `true` |
| `registerCondition(id, tooltip, (player, ctx) => bool)` | `boolean` | 注册带 tooltip 的 KubeJS 解锁条件，回调收到玩家与 `ConditionContext`；`tooltip` 可传语言键或显示文本 |
| `unregisterCondition(id)` | `boolean` | 注销已注册的 KubeJS 条件，成功移除返回 `true` |
| `hasCondition(id)` | `boolean` | 判断指定 KubeJS 条件是否已注册 |
| `getConditions()` | `List<String>` | 返回当前所有已注册 KubeJS 条件的 ID 列表 |

#### 侧栏实时数据 Provider

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `registerSidebarData(providerId, player => value)` | `boolean` | 注册侧栏实时数据 provider；服务端每 10 tick（0.5 秒）为每个在线玩家调用一次回调，仅在值变化时同步给客户端。回调可返回 `String`、`Number`（整数去掉 `.0`）、`Boolean`、`Component` 或任意对象（转字符串）；返回 `null` 或抛错时侧栏显示条目静态回退值，过长截断到 512 字符。ID 不带命名空间时默认 `modonomicon_tasks:`；注册成功返回 `true` |
| `unregisterSidebarData(providerId)` | `boolean` | 注销已注册的 provider；成功移除返回 `true` 并触发重新同步，引用它的侧栏立即回退到静态值 |
| `hasSidebarData(providerId)` | `boolean` | 判断指定 provider 是否已注册 |
| `getSidebarDataIds()` | `List<String>` | 返回当前所有已注册 provider 的完整 ID（按字母序） |

> 脚本重载会清空并重新注册 provider；数据在服务端求值，客户端只接收 `providerId -> 文本` 的缓存。未注册 provider 时侧栏仍正常显示静态回退值；所有 provider 被移除（或脚本重载后没有注册任何 provider）时，服务端会在下一次同步发送空快照清空客户端旧值。

#### 玩家任务操作

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `isCompleted(player, taskId)` | `boolean` | 查询玩家是否已完成指定任务 |
| `getProgress(player, taskId)` | `int` | 查询玩家该任务已提交/累计的进度值 |
| `isAvailable(player, taskId)` | `boolean` | 判断任务是否存在且对玩家已解锁（前置任务与解锁条件均满足） |
| `complete(player, taskId)` | `boolean` | 直接完成指定任务并发放奖励（等价于 `grantRewards = true`）；任务不存在或已完成返回 `false` |
| `complete(player, taskId, grantRewards)` | `boolean` | 直接完成任务，`grantRewards` 控制是否发放物品/经验/命令奖励 |
| `reset(player, taskId)` | `boolean` | 重置玩家的任务完成状态与提交进度并立即同步；任务不存在返回 `false` |
| `setProgress(player, taskId, value)` | `boolean` | 将提交进度设为 `value`（夹在 `0` 到需求数量之间），从未完成跨到满足时自动完成并发放奖励；任务不存在或无提交要求返回 `false` |
| `setProgress(player, taskId, value, grantRewards)` | `boolean` | 同上，并指定是否发放奖励；若原本已完成且进度降到需求以下会退回未完成状态 |
| `addProgress(player, taskId, delta)` | `boolean` | 在当前进度上增加 `delta`（可为负数），等价于 `setProgress(current + delta, true)` |
| `addProgress(player, taskId, delta, grantRewards)` | `boolean` | 同上，并指定是否发放奖励；任务不存在或无提交要求返回 `false` |
| `removeProgress(player, taskId, delta)` | `boolean` | 从当前进度扣除 `delta`（`delta` 取非负值，结果不低于 `0`，不会触发完成奖励） |
| `removeProgress(player, taskId, delta, grantRewards)` | `boolean` | 同上；任务不存在或无提交要求返回 `false` |
| `evaluate(player)` | `void` | 只重新评估该玩家的自动完成任务条件（进度、进度条件等） |
| `refresh(player)` | `void` | 重新评估自动完成条件、书页/条目解锁条件，并强制向该玩家同步任务快照 |
| `refreshAll()` | `void` | 对所有在线玩家执行一遍 `refresh(player)`，常用于脚本条件注册/修改后立即刷新 |

### 6.3 `TaskEditor` 方法

`TaskEditor` 是 `modifyTask`、`TaskEditor.create`、`addTask`、`editTask` 回调中收到的编辑对象。未修改的字段保持原值；修改器最后会自动调用 `build()` 生成新定义。

#### 读取当前值

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getId()` | `String` | 当前任务的完整 ID |
| `getTitle()` | `String` | 当前任务标题文本 |
| `getDescription()` | `String` | 当前任务说明文本 |
| `hasSubmit()` | `boolean` | 当前是否配置了物品提交要求 |
| `getSubmitCount()` | `int` | 当前提交需求数量，无提交要求时为 `0` |
| `isSubmitConsume()` | `boolean` | 当前提交是否会在完成时消耗物品 |
| `getRequires()` | `List<String>` | 当前可用条件中由任务完成构成的前置任务 ID 列表 |
| `getUnlockConditions()` | `List<String>` | 当前可用条件中附加的 KubeJS 条件 ID 列表 |
| `getRewardXp()` | `int` | 当前经验奖励值 |
| `getRewardCommand()` | `String` | 当前奖励命令文本 |
| `isHideWhenLocked()` | `boolean` | 当前是否在未解锁时隐藏任务 |
| `isDirty()` | `boolean` | 本次编辑器是否发生过修改 |

#### 标题、说明与图标

| 方法 | 作用 |
| --- | --- |
| `setTitle(text)` | 设置纯文本标题，`null` 按空字符串处理 |
| `setTitleComponent(component)` | 使用 Minecraft `Component` 设置标题（支持富文本/翻译组件），传 `null` 时忽略 |
| `setDescription(text)` | 设置纯文本说明（支持 Markdown），`null` 按空字符串处理 |
| `setDescriptionComponent(component)` | 使用 `Component` 设置说明，传 `null` 时忽略 |
| `setIcon(itemId)` | 用物品 ID 设置任务提示图标，物品不存在会抛出异常 |
| `setIconStack(stack)` | 用 `ItemStack` 设置任务提示图标（会复制为数量 1），空栈会抛出异常 |

#### 物品提交要求

| 方法 | 作用 |
| --- | --- |
| `clearSubmit()` | 移除当前提交要求；若要变为点击完成任务，还需调用 `setCompleteWhenClick()`（否则不会显示对勾按钮） |
| `setSubmitItem(itemId, count)` | 要求提交指定物品 `count` 个，默认完成时消耗物品 |
| `setSubmitItem(itemId, count, consume)` | 同上，并指定是否消耗物品 |
| `setSubmitStack(stack, count)` | 要求提交与物品栈（含组件）相同的物品 `count` 个，默认消耗物品 |
| `setSubmitStack(stack, count, consume)` | 同上，并指定是否消耗物品 |
| `setSubmitTag(tagId, count)` | 要求提交属于指定物品标签（如 `minecraft:planks`）的物品 `count` 个，默认消耗物品 |
| `setSubmitTag(tagId, count, consume)` | 同上，并指定是否消耗物品 |
| `setSubmitItems(itemIds, count, consume)` | 要求提交列表内任意一种物品共 `count` 个；没有默认消耗重载，必须传第三个参数 |

> `count` 小于 `1` 时会被夹到 `1`。

#### 解锁条件与前置任务

| 方法 | 作用 |
| --- | --- |
| `setRequires(taskIds)` | 替换所有「前置任务完成」条件；保留已添加的 KubeJS 解锁条件。传 `null` 或空列表等价于清空前置任务 |
| `addRequires(taskIds)` | 追加前置任务 ID，自动去重；传 `null` 无效果 |
| `clearRequires()` | 移除全部前置任务完成条件，保留 KubeJS 解锁条件 |
| `addUnlockCondition(conditionId)` | 追加一个 KubeJS 自定义条件作为解锁条件，自动去重；条件 ID 对应 `registerCondition` 注册的 ID |
| `clearUnlockConditions()` | 移除全部 KubeJS 解锁条件，保留前置任务 |
| `clearAvailability()` | 清空全部解锁条件（前置任务 + KubeJS 条件），任务不再有额外解锁限制 |

#### 自动完成条件与特殊点击完成条件

| 方法 | 作用 |
| --- | --- |
| `clearCompleteWhen()` | 清除完成条件（包含自动完成条件与 `click` 点击完成条件） |
| `setCompleteWhenClick()` | 设置特殊完成条件 `modonomicon_tasks:click`：自动清除提交要求，解锁后底部直接显示对勾按钮，点击任务对勾即可直接完成并发放奖励 |
| `setCompleteWhenAdvancement(advancementId)` | 玩家获得指定原版/模组进度时自动完成任务 |
| `setCompleteWhenTask(taskId)` | 指定任务完成后自动完成本任务 |
| `setCompleteWhenTasks(taskIds, requireAll)` | 多任务联动：`requireAll = true` 时全部完成才自动完成，`false` 时任一完成即可；列表为空会抛出异常 |
| `setCompleteWhenCondition(conditionId)` | 满足指定 KubeJS 自定义条件时自动完成任务 |

示例：无提交要求、点击对勾直接完成，并在完成后解锁下一页：

```js
entry.addTask('first_step', task => {
    task.setTitle('第一步');
    task.setDescription('完成一下');
    task.setCompleteWhenClick();
});

entry.addTextPage(page => {
    page.setTitle('解锁页');
    page.setText('你已经完成了第一步。');
    page.setConditionTaskCompleted('kubejs:first_step');
});
```

#### 奖励与显示

| 方法 | 作用 |
| --- | --- |
| `setRewardItems(itemIds)` | 替换奖励物品列表，列表中每个物品 ID 生成 1 个该物品；`null` 会清空奖励物品 |
| `setRewardXp(xp)` | 设置经验奖励，负数会被夹到 `0` |
| `setRewardCommand(command)` | 设置首次完成时执行的服务器命令，支持 `{player}` 占位符；`null` 按空字符串处理 |
| `setHideWhenLocked(hideWhenLocked)` | 设置未解锁时是否在书页底部隐藏该任务 |

#### 内部构建方法

| 方法 | 作用 |
| --- | --- |
| `TaskEditor.create(taskId)`（静态） | 创建一个全新的空白任务编辑器，供 `PageEditor.addTask` 等内部使用；脚本通常不需要直接调用 |
| `build()` | 将当前编辑结果构造为 `TaskDefinition`；由 API 自动调用，脚本一般无需手动调用 |

### 6.4 `TaskView` 方法

`TaskView` 是任务的只读快照，由 `ModonomiconTasks.getTasks()` / `getTask()` 返回。

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getId()` | `String` | 任务完整 ID |
| `getTitle()` | `String` | 任务标题 |
| `getDescription()` | `String` | 任务说明 |
| `getIconItem()` | `String` | 任务图标物品 ID（未设置时为空字符串） |
| `hasSubmit()` | `boolean` | 是否存在提交要求 |
| `getSubmitMode()` | `String` | 提交匹配方式：`item`、`tag`、`items`，无提交时为 `none` |
| `getSubmitValue()` | `String` | 提交目标：物品 ID、标签 ID 或物品列表文本，无提交时为空字符串 |
| `getSubmitCount()` | `int` | 提交需求数量，无提交时为 `0` |
| `isSubmitConsume()` | `boolean` | 提交时是否消耗物品 |
| `getRequires()` | `List<String>` | 前置任务 ID 列表 |
| `getUnlockConditions()` | `List<String>` | 附加的 KubeJS 解锁条件 ID 列表 |
| `getCompletionType()` | `String` | 完成条件类型：`none`、`click`、`advancement`、`task_completed`、`all_tasks`、`any_tasks` 或 `kjs` |
| `getCompletionValue()` | `String` | 完成条件对应的目标值（进度/任务 ID/条件 ID 等；`click` 为空字符串） |
| `isManualCompletion()` | `boolean` | 是否为点击完成任务（无提交要求且完成条件为特殊条件 `click`） |
| `isHideWhenLocked()` | `boolean` | 未解锁时是否隐藏 |
| `getRewardItems()` | `List<String>` | 奖励物品 ID 列表 |
| `getRewardXp()` | `int` | 经验奖励 |
| `getRewardCommand()` | `String` | 奖励命令 |

### 6.5 `ConditionContext` 方法

`ConditionContext` 是注册带上下文条件时回调第二个参数收到的只读上下文。

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getType()` | `String` | 条件所在层级：`book`、`category`、`entry` 或 `page` |
| `getBookId()` | `String` | 所属书籍 ID |
| `getCategoryId()` | `String` | 所属章节 ID（不适用时为空字符串） |
| `getEntryId()` | `String` | 所属条目 ID（不适用时为空字符串） |
| `getPageNumber()` | `int` | 页面索引；条件不在页面上评估时为 `-1` |
| `hasPage()` | `boolean` | 是否存在页面上下文，等价于 `getPageNumber() >= 0` |

---

## 7. KubeJS 书籍结构 API

服务端脚本全局绑定 `ModonomiconBooks`，同时提供别名 `Modonomicon`，两者是同一套 API。快速示例见 `examples/kubejs/server_scripts/modonomicon_books_example.js`；覆盖全部公开方法的单方法示例见 `examples/kubejs/by_class/`（按 API 类型分组、同类共享一本示例书；说明见 `examples/kubejs/README.md`，索引见 `examples/kubejs/INDEX.md`），逐方法覆盖清单见 `docs/KJS_FULL_API_COVERAGE.md`。

### 7.1 生效机制

- `addBook / defineBook / modifyBook / removeBook / addCategory / ...` 不会立刻改数据，而是登记为待执行操作；Modonomicon 加载并构建书籍后统一执行，再重建书数据并同步客户端。
- `/reload` 或删除脚本时，上一次脚本修改会自动回滚，然后重放当前脚本。
- `modifyXxx` 只修改你显式调用的字段，未设置的原始数据、翻译键与组件保持不变。
- `addXxx` 要求目标不存在；`defineBook` 则允许多次运行并整本替换同 ID 书籍。
- 脚本顶层调用 `defineBook` 后立刻用 `getBook()` 查询可能返回 `null`，因为动作尚未应用；请在 `/reload` 后的后续 tick 或事件中查询。
- 运行时脚本定义的书不会重新注册创造模式物品栏条目；`setGenerateBookItem(true)` 生成的是带 `book_id` 组件的通用书籍物品，可用 `/give @s modonomicon:modonomicon[modonomicon:book_id="<书ID>"]` 获取。

### 7.2 创建整本书示例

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

### 7.3 `ModonomiconBooks` / `Modonomicon` 全局方法

#### 查询

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getBooks()` | `List<BookView>` | 返回当前已加载书籍的只读快照，按书籍 ID 排序 |
| `getBook(bookId)` | `BookView` 或 `null` | 按完整 ID 查询书籍，不存在返回 `null` |
| `getCategories(bookId)` | `List<CategoryView>` | 返回书籍内全部章节，按 `sortNumber` 再按 ID 排序 |
| `getCategory(bookId, categoryId)` | `CategoryView` 或 `null` | 查询指定章节，章节 ID 可省略命名空间使用书籍命名空间 |
| `getEntries(bookId, categoryId)` | `List<EntryView>` | 返回条目列表；`categoryId` 为 `null` 或空白时返回全书所有条目，否则只返回该章节内条目；按 `sortNumber` 再按 ID 排序 |
| `getEntry(bookId, entryId)` | `EntryView` 或 `null` | 按条目 ID 查询条目，条目 ID 可省略命名空间使用书籍命名空间 |

#### 书籍操作

| 方法 | 作用 |
| --- | --- |
| `addBook(bookId, book => { ... })` | 使用默认书籍模板创建一本新书并交给 `BookEditor` 配置；同 ID 已存在时执行阶段抛出异常。`book` 回调可为 `null` |
| `defineBook(bookId, book => { ... })` | 使用默认模板新建书籍；同 ID 已存在时会先移除旧书再替换为全新书籍，适合完整定义或覆盖书籍 |
| `modifyBook(bookId, book => { ... })` | 修改已存在书籍，未调用 setter 的字段保持原值；书籍不存在时抛出异常 |
| `removeBook(bookId)` | 从 Modonomicon 数据中移除整本书；不存在时抛出异常 |

#### 章节操作

| 方法 | 作用 |
| --- | --- |
| `addCategory(bookId, categoryId, category => { ... })` | 在指定书籍下创建章节，默认名称取路径、图标书、默认背景/滚动参数；重复 ID 抛出异常 |
| `modifyCategory(bookId, categoryId, category => { ... })` | 修改已有章节，未设置的字段保持原值；章节不存在时抛出异常 |
| `removeCategory(bookId, categoryId)` | 删除章节，同时删除该章节下的全部条目；章节不存在时抛出异常 |

#### 条目操作

| 方法 | 作用 |
| --- | --- |
| `addEntry(bookId, categoryId, entryId, entry => { ... })` | 在指定章节下创建空条目（默认图标书、坐标 0,0、无页面）；章节不存在或条目已存在时抛出异常 |
| `modifyEntry(bookId, entryId, entry => { ... })` | 修改已有内容条目及其页面；非内容条目（如分类入口）不支持页面编辑时会抛出异常 |
| `removeEntry(bookId, entryId)` | 从所属章节与书籍索引中移除条目；条目不存在或无章节时抛出异常 |

### 7.4 只读视图

#### `BookView`

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getId()` | `String` | 书籍完整 ID |
| `getName()` | `String` | 书籍名称/名称键 |
| `getTooltip()` | `String` | 书籍提示文本/提示键 |
| `getCategoryIds()` | `List<String>` | 该书全部章节 ID 列表 |

#### `CategoryView`

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getId()` | `String` | 章节完整 ID |
| `getName()` | `String` | 章节名称 |
| `getSortNumber()` | `int` | 章节排序号 |
| `getEntryIds()` | `List<String>` | 章节内全部条目 ID 列表 |

#### `EntryView`

| 方法 | 返回值 | 作用 |
| --- | --- | --- |
| `getId()` | `String` | 条目完整 ID |
| `getCategoryId()` | `String` | 条目所属章节 ID |
| `getName()` | `String` | 条目名称 |
| `getDescription()` | `String` | 条目描述 |
| `getX()` | `int` | 条目在章节地图上的 X 坐标 |
| `getY()` | `int` | 条目在章节地图上的 Y 坐标 |
| `getSortNumber()` | `int` | 条目排序号 |
| `getPageTypes()` | `List<String>` | 该条目所有页面的类型 ID 列表，按页面顺序排列 |

### 7.5 `BookEditor` 方法

`BookEditor` 用于 `addBook` / `defineBook` / `modifyBook` 回调；所有 setter 返回自身以支持链式调用。

| 方法 | 作用 |
| --- | --- |
| `getId()` | 返回当前编辑书籍的完整 ID（只读） |
| `setName(name)` | 设置书籍名称（显示名/语言键），`null` 按空字符串处理 |
| `setDescription(description)` | 设置书籍描述文本，`null` 按空字符串处理 |
| `setTooltip(tooltip)` | 设置书籍物品/列表中的提示文本，`null` 按空字符串处理 |
| `setCreativeTab(creativeTab)` | 设置书籍物品所属创造模式标签页 ID，例如 `misc`；`null` 按空字符串处理 |
| `setModel(model)` | 设置书籍物品模型资源位置，如 `modonomicon:modonomicon_green` |
| `setGenerateBookItem(generate)` | 是否自动生成对应的书籍物品 |
| `setCustomBookItem(itemId)` | 设置自定义书籍物品 ID；传 `null` 或空白字符串清除自定义物品 |
| `setFont(fontId)` | 设置书籍使用的字体资源位置，如 `modonomicon:default` |
| `setBookOverviewTexture(texture)` | 设置书籍总览界面背景纹理资源位置 |
| `setFrameTexture(texture)` | 设置书页外框纹理资源位置 |
| `setBookContentTexture(texture)` | 设置书页内容区域纹理资源位置 |
| `setCraftingTexture(texture)` | 设置书中合成/配方展示区域纹理资源位置 |
| `setTurnPageSound(soundId)` | 设置翻页音效资源位置，如 `modonomicon:turn_page` |
| `setDefaultTitleColor(argb)` | 设置书页默认标题颜色（RGB 整数，如深棕 `0x6B4A1E`；传 `0` 使用 Modonomicon 默认颜色） |
| `setDefaultTextColor(argb)` | 设置书页默认正文颜色（RGB 整数，如 `0x2B2118`；传 `0` 使用默认黑色。羊皮纸书页不要设成 `0xFFFFFF`，否则正文全白看不清） |
| `setCategoryButtonIconScale(scale)` | 设置章节按钮图标缩放倍率（浮点数） |
| `setAutoAddReadConditions(value)` | 是否自动为内容添加「已阅读」类解锁条件 |
| `setDisplayMode(mode)` | 设置书籍/章节总览显示模式，只接受 `node` 或 `index`，其他值抛出异常 |
| `setPageDisplayMode(mode)` | 设置书页显示模式，只接受 `double_page` 或 `single_page`，其他值抛出异常 |
| `setSinglePageTexture(texture)` | 设置单页模式下的页面纹理资源位置 |
| `setAllowOpenBooksWithInvalidLinks(value)` | 是否允许打开包含失效链接的书页/条目 |
| `setTextOffsets(x, y, width, height)` | 一次性设置书页文字区域的 X/Y 偏移与宽高偏移 |
| `setTextOffsetX(x)` | 单独设置书页文字区域 X 偏移 |
| `setTextOffsetY(y)` | 单独设置书页文字区域 Y 偏移 |
| `setTextOffsetWidth(width)` | 单独设置书页文字区域宽度偏移 |
| `setTextOffsetHeight(height)` | 单独设置书页文字区域高度偏移 |

### 7.6 `CategoryEditor` 方法

`CategoryEditor` 用于 `addCategory` / `modifyCategory` 回调，继承 `BaseEditor` 的全部条件方法（见 7.9）。

| 方法 | 作用 |
| --- | --- |
| `getId()` | 返回当前章节完整 ID（只读） |
| `getName()` | 返回当前章节名称（只读） |
| `setName(name)` | 设置章节名称，`null` 按空字符串处理 |
| `setDescription(description)` | 设置章节描述文本，`null` 按空字符串处理 |
| `setIconItem(itemId)` | 用物品 ID 设置章节按钮图标 |
| `setIconTexture(texture, width, height)` | 用纹理资源位置与宽高设置章节按钮图标 |
| `setSortNumber(sortNumber)` | 设置章节在书中的排序号（越小越靠前） |
| `setDisplayMode(mode)` | 设置章节显示模式，只接受 `node` 或 `index` |
| `setBackground(texture)` | 设置章节地图背景纹理资源位置 |
| `setBackgroundSize(width, height)` | 设置章节背景纹理的宽高尺寸 |
| `setMaxScroll(x, y)` | 设置章节地图的最大水平/垂直滚动范围 |
| `setBackgroundTextureZoomMultiplier(multiplier)` | 设置章节背景纹理缩放倍率 |
| `setEntryTextures(texture)` | 设置章节内条目节点纹理资源位置 |
| `setShowCategoryButton(show)` | 是否显示该章节的入口按钮 |
| `setEntryToOpen(entryId)` | 打开章节时自动定位/打开指定条目，ID 可省略命名空间按章节上下文解析 |
| `clearEntryToOpen()` | 取消章节自动打开的条目 |
| `setOpenEntryToOpenOnlyOnce(value)` | 自动打开指定条目是否只在首次打开章节时生效 |
| `getCondition()` | 返回当前章节的解锁条件对象（只读） |

### 7.7 `EntryEditor` 方法

`EntryEditor` 用于 `addEntry` / `modifyEntry` 回调，继承 `BaseEditor` 的全部条件方法（见 7.9）。

#### 基本字段

| 方法 | 作用 |
| --- | --- |
| `getId()` | 返回当前条目完整 ID（只读） |
| `getName()` | 返回当前条目名称（只读） |
| `setName(name)` | 设置条目名称，`null` 按空字符串处理 |
| `setDescription(description)` | 设置条目描述，`null` 按空字符串处理 |
| `setIconItem(itemId)` | 用物品 ID 设置条目节点图标 |
| `setIconTexture(texture, width, height)` | 用纹理资源位置与宽高设置条目节点图标 |
| `setPosition(x, y)` | 同时设置条目在章节地图上的 X、Y 坐标 |
| `setX(x)` | 单独设置条目 X 坐标 |
| `setY(y)` | 单独设置条目 Y 坐标 |
| `setSortNumber(sortNumber)` | 设置条目排序号 |
| `setBackgroundIndices(u, v)` | 设置条目节点在节点纹理中的背景图块索引（u, v） |
| `setHideWhileLocked(value)` | 设置条目未解锁时是否在地图上隐藏 |
| `setShowWhenAnyParentUnlocked(value)` | 设置是否在任意一个前置父条目解锁后就显示该条目 |
| `setParents(parentEntryIds)` | 替换全部前置父条目，并默认开启箭头与连接线；传 `null` 或空列表清空父条目 |
| `setParent(parentEntryId)` | 设置单个前置父条目（等价于只包含一个 ID 的 `setParents`） |
| `clearParents()` | 清空所有前置父条目 |

#### 页面管理

| 方法 | 作用 |
| --- | --- |
| `getPageCount()` | 返回当前条目页面数量 |
| `getPageTypes()` | 返回当前条目每页的类型 ID 列表 |
| `addTextPage(page => { ... })` | 在条目末尾添加原版文本页，并用 `PageEditor` 配置 |
| `addTaskPage(page => { ... })` | 在条目末尾添加任务页，可配置标题、正文与任务列表 |
| `addSpotlightPage(page => { ... })` | 在条目末尾添加聚焦物品页，默认展示书；可用 `setSpotlightItem` 修改物品 |
| `addImagePage(page => { ... })` | 在条目末尾添加图片页，可用 `setImages` / `setBorder` / `setUseLegacyRendering` 配置 |
| `addEmptyPage(page => { ... })` | 在条目末尾添加空白页 |
| `addPageJson(pageJson)` | 用页面 JSON 字符串创建任意 Modonomicon 已注册页面类型（如配方页、多方块页）；建议用 `JSON.stringify({...})` 生成字符串 |
| `editPage(index, page => { ... })` | 编辑指定索引（从 `0` 开始）的已有页面，索引越界抛出异常 |
| `insertPage(index, pageJson)` | 用页面 JSON 在指定索引处插入页面；索引会被夹在 `0` 到当前页数之间 |
| `removePage(index)` | 删除指定索引的页面，索引越界抛出异常 |
| `clearPages()` | 清空该条目的全部页面 |
| `getCondition()` | 返回当前条目的解锁条件对象（只读） |

### 7.8 `PageEditor` 方法

`PageEditor` 用于所有 `addXxxPage` 与 `editPage` 回调，继承 `BaseEditor` 的全部条件方法（见 7.9）。部分方法仅适用于特定页面类型，调用不适用的方法会抛出异常。

#### 通用页面方法

| 方法 | 作用 |
| --- | --- |
| `getType()` | 返回当前页面的类型 ID，例如 `modonomicon:text` 或 `modonomicon_tasks:task` |
| `getAnchor()` | 返回当前页面锚点 |
| `setAnchor(anchor)` | 设置页面锚点，`null` 按空字符串处理 |
| `setTitle(title)` | 设置页面标题（需页面类型支持标题字段），`null` 按空字符串处理 |
| `setText(text)` | 设置页面正文（需页面类型支持正文字段），支持 Modonomicon Markdown，`null` 按空字符串处理 |
| `setUseMarkdownTitle(value)` | 设置页面标题是否按 Markdown 渲染（需页面支持该字段） |
| `setShowTitleSeparator(value)` | 设置页面是否显示标题分隔线（需页面支持该字段） |
| `getCondition()` | 返回当前页面的解锁条件对象（只读） |

#### 任务页专用

| 方法 | 作用 |
| --- | --- |
| `getTaskCount()` | 返回当前任务页的任务数量；非任务页返回 `0` |
| `setEditorId(editorId)` | 设置任务页在游戏内编辑器使用的稳定页面 ID；`null` 或空白会清除 |
| `addTask(taskId, task => { ... })` | 在任务页末尾添加新任务，回调收到空白 `TaskEditor`；通常设置标题/说明/图标/提交或完成条件等字段；要点击底部对勾直接完成，需不设置提交要求并调用 `task.setCompleteWhenClick()`；任务 ID 按当前条目命名空间解析 |
| `editTask(index, task => { ... })` | 编辑指定索引（从 `0` 开始）的任务，未修改字段保留原值；索引越界抛出异常 |
| `removeTask(index)` | 删除指定索引的任务，索引越界抛出异常 |
| `clearTasks()` | 清空任务页上的全部任务 |

#### 任务页右侧栏（KJS）

| 方法 | 作用 |
| --- | --- |
| `setSidebarTitle(title)` | 设置右侧栏标题；传 `null` 或空白时使用默认标题“任务资料” |
| `setSidebarOpenByDefault(value)` | 设置首次打开该任务页时右侧栏是否默认展开，默认 `false`（只显示侧栏标签） |
| `addSidebarText(title, text)` | 添加文本块（`title` 可为空，`text` 支持 `\n` 换行） |
| `addSidebarText(title, text, icon)` | 添加带 16×16 物品图标的文本块，`icon` 为物品 ID（如 `minecraft:paper`），空串不显示图标 |
| `addSidebarData(key, value)` | 添加一行键值对数据（上方键、下方值） |
| `addSidebarData(key, value, icon)` | 添加带 16×16 物品图标的键值对数据 |
| `addSidebarDynamicData(key, providerId)` | 添加实时数据行，值来自 `registerSidebarData` 注册的 provider；无静态回退值 |
| `addSidebarDynamicData(key, providerId, fallback)` | 同上，provider 不可用时显示 `fallback` |
| `addSidebarDynamicData(key, providerId, fallback, icon)` | 同上，并在键左侧显示 16×16 物品图标 |
| `addSidebarDynamicText(title, providerId)` | 添加实时文本块，正文来自 provider；无静态回退正文 |
| `addSidebarDynamicText(title, providerId, fallback)` | 同上，provider 不可用时显示 `fallback` 正文 |
| `addSidebarDynamicText(title, providerId, fallback, icon)` | 同上，并在文本左侧显示 16×16 物品图标 |
| `setSidebarEntryIcon(index, icon)` | 为已有条目设置物品图标（`index` 从 0 开始，文本/数据/链接全部计数）；传 `""` 清除图标，`icon` 非空但不是合法物品 ID 时抛错；链接条目可用它补图标 |
| `addSidebarLink(label, entryId)` | 添加同书链接，打开目标条目默认/上次页面 |
| `addSidebarLink(label, entryId, page)` | 添加同书链接，打开目标条目指定 `0` 起始页码 |
| `addSidebarLink(label, bookId, entryId, page)` | 添加跨书链接，`page` 传 `-1` 表示默认页 |
| `addSidebarLinkAnchor(label, entryId, anchor)` | 添加同书链接，按目标条目页面 `anchor` 定位 |
| `addSidebarLinkAnchor(label, bookId, entryId, anchor)` | 添加跨书链接，按目标条目页面 `anchor` 定位 |
| `clearSidebar()` | 清空右侧栏全部条目、标题和默认展开设置（之后任务页不再显示侧栏标签） |

#### 聚焦页专用

| 方法 | 作用 |
| --- | --- |
| `setSpotlightItem(itemId)` | 设置聚焦页展示的物品，仅适用于 `modonomicon:spotlight` 页面 |

#### 图片页专用

| 方法 | 作用 |
| --- | --- |
| `setImages(imageIds)` | 替换图片页显示的图片资源位置列表；`null` 或空列表会清空图片 |
| `setBorder(border)` | 设置图片页是否显示边框 |
| `setUseLegacyRendering(value)` | 设置图片页是否使用旧版渲染方式 |

### 7.9 公共条件方法（`BaseEditor`）

以下方法同时存在于 `CategoryEditor`、`EntryEditor`、`PageEditor`（通过继承 `BaseEditor`）。`BookEditor` 不继承这些方法。所有 setter 返回 `BaseEditor`，因此设置条件后请不要继续链式调用子类专属方法，建议单独写一行。

| 方法 | 作用 |
| --- | --- |
| `getCondition()` | 返回当前对象已有的解锁条件对象（只读） |
| `getContextId()` | 返回解析相对 ID 使用的上下文 ID（章节/条目/页面所属条目） |
| `clearCondition()` | 清除解锁条件，等价于原版 `modonomicon:none`（始终满足） |
| `setConditionTrue()` | 将条件设为始终为真（原版 `modonomicon:true`） |
| `setConditionKjs(conditionId)` | 要求满足通过 `ModonomiconTasks.registerCondition` 注册的 KubeJS 条件 |
| `setConditionTaskCompleted(taskId)` | 要求指定任务已完成 |
| `setConditionAllTasksCompleted(taskIds)` | 要求列表中的全部任务均已完成 |
| `setConditionAnyTasksCompleted(taskIds)` | 要求列表中的任意一个任务已完成 |
| `setConditionAdvancement(advancementId)` | 要求玩家已获得指定进度 |
| `setConditionEntryUnlocked(entryId)` | 要求指定条目已解锁 |
| `setConditionEntryRead(entryId)` | 要求指定条目已阅读 |
| `setConditionModLoaded(modId)` | 要求指定模组已加载 |
| `setConditionJson(conditionJson)` | 高级入口：解析任意 Modonomicon 条件 JSON 字符串（如 `JSON.stringify({...})`）作为条件 |

### 7.10 查询与删除示例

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

### 7.11 ID 规则

- 书 ID：`<命名空间>:<bookPath>`，如 `mypack:guide`；书 ID 必须带命名空间。
- 章节 ID：完整形式 `<命名空间>:<categoryPath>`；传给 `addCategory` / `modifyCategory` / `removeCategory` 时可省略命名空间，使用所属书籍命名空间。
- 条目 ID：完整形式 `<命名空间>:<entryPath>`，如 `mypack:basics/first_steps`；查询/修改条目时可省略命名空间使用所属书籍命名空间。
- 条目 JSON 的 `category` 字段与前置条目使用不带命名空间的相对路径。
- 条件、任务、条目引用 ID 在编辑器内解析时，省略命名空间会使用当前上下文（章节/条目/页面所属条目）的命名空间。

> 构造方法、`TaskView.of(...)`、`ConditionContext.from(...)`、`TaskEditor.build()` 等属于内部桥接方法，脚本中直接使用上述全局 API 与编辑器对象即可。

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
   - 任务页：标题、正文、页面条件及完整任务列表（提交要求、前置、解锁条件、自动完成、奖励、隐藏），以及「任务页右侧栏」（标题、默认展开、文本块 / 数据行 / 页面链接，每条可设置物品图标 `icon` 与实时数据 ID `provider`，支持排序与删除）。离线预览会绘制物品图标并缩进内容，动态条目显示静态回退值（悬停提示实时数据 ID）。
4. 中间使用 **Canvas 2D 原生渲染** 实时预览游戏内画面：双页/单页书页、聚光灯页、图片页、空白页、节点概览（章节标签、连接线、未读标记、搜索/书签/全部已读按钮）与索引模式；`display_mode=node` 时点击节点进入条目，左右箭头翻页，悬停书页底部图标/按钮/节点可查看原版 tooltip。
   - 任务页预览上方可切换 **任务状态**（备齐 / 未备齐 / 未解锁 / 已完成）与 **显示编辑按钮**；点击底部图标可切换多个任务，点击完成按钮会将该任务在预览中置为已完成（仅预览状态，不改项目数据）。
   - 任务页配置了右侧栏时，书页右边缘会显示像素标签：点击展开/收起，右上角 X 或 `Esc` 可关闭；侧栏内支持鼠标滚轮滚动，点击蓝色链接会跳转当前项目内的目标条目页/锚点页，目标不存在时显示灰色并提示「关联页面不存在」。在离线编辑器中，点击预览里的侧栏标题、文本块或数据行会跳到表单对应字段，链接可 `Alt+点击` 编辑；也可使用工具栏「编辑侧栏」按钮。侧栏编辑表单位于任务列表上方。
   - 预览层按 Modonomicon 1.123.4 与 Minecraft 1.21.1 的渲染类逐坐标移植（`BookContentRenderer`、`BookPageRenderer`、`BookTextPageRenderer`、`BookSpotlightPageRenderer`、`BookImagePageRenderer`、`BookTaskPageRenderer`、`TaskButton`、`TaskSidebarController`、`GuiGraphics.blitWithBorder`、`Font` 排版等），并内嵌模组 GUI 贴图（含 `sidebar_buttons.png`）、ASCII 字体图集与 1543 个物品/方块图标；浏览器不能直接执行 Java 渲染类，因此以等价的 Canvas 2D 代码复现。预览画布按设备 DPR 自动采用 4×–6× 超采样。图片页与自定义 `raw` 页在离线预览中以占位/简化文本显示，不加载外部资源。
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
检查前置任务 `requires` 与解锁条件 `condition` 是否满足；提交物品数量是否足够；`tag` 是否属于对应物品标签。若要点击对勾直接完成，确认任务没有 `submit`、已设置 `complete_when` 为 `modonomicon_tasks:click`（KJS：`task.setCompleteWhenClick()`）且任务已解锁；只留空 `submit` 和 `complete_when` 不会显示对勾按钮。

**修改数据包或 KubeJS 后没变化？**  
执行 `/reload` 后重新打开书籍；KubeJS 脚本修改会在书籍重新构建后生效，必要时执行 `/modonomicon_tasks sync <player>`。

**重置任务后书页仍然解锁？**  
这是 Modonomicon 的解锁机制：书页与条目的解锁状态单调递增，重置任务不会回收已解锁页面。可用新存档或重置世界验证解锁流程。

**脚本中的条件方法无法继续链式调用？**  
`setConditionKjs` 等条件方法返回 `BaseEditor`，请在单独语句中调用，例如先写 `entry.setName(...)`，再写 `entry.setConditionKjs(...)`。

**KubeJS 中 `modifyTask` 没找到任务？**  
任务 ID 需使用完整 `<命名空间>:<路径>`，或与脚本所在上下文的条目 ID 匹配；可先执行 `/modonomicon_tasks list` 或 `ModonomiconTasks.getTasks()` 确认已加载的任务。