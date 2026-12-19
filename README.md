# Modonomicon Tasks

面向 Minecraft **1.21.1 / NeoForge** 的 [Modonomicon](https://github.com/klikli-dev/modonomicon) 附属模组：在模组秘典书的原版书页上加入底部任务提示、物品提交、自定义解锁条件，以及游戏内可视化任务页编辑器。

> Task page addon for Modonomicon on Minecraft 1.21.1 NeoForge: original book page text plus a bottom Thaumcraft-style task hint, inventory-checked item submission, task-based unlock conditions for pages/entries, and an in-game visual editor. Licensed under MIT.

## 功能特性

- **数据驱动任务页**：使用 `modonomicon_tasks:task` 页面类型，可在任意 Modonomicon 书籍条目中声明任务页；页面上方沿用原版 Modonomicon 的标题/分隔线与完整 Markdown 正文排版，只保留底部一行任务提示。
- **物品提交任务**：
  - 同一页有多个任务时，点击底部提示行可切换任务；已完成的任务会自动切换到下一个可进行任务
  - 支持单个物品、物品标签（如 `#minecraft:planks`）、物品列表（任意一种）三种匹配方式
  - 支持配置需求数量与是否消耗物品
  - 参考神秘时代 Thaumonomicon 交互：移除任务板列表与详情面板，任务页底部只保留一行小型需求物品提示
  - 视觉延续原版 Modonomicon 书页：原版锁头图标、奶油/金色像素图标按钮（悬停换金色）、原版调色板与原生 tooltip 排版
  - 悬停图标展开完整要求（匹配物品、需求数量、已提交进度、背包持有数量、是否消耗）
  - 背包备齐后图标角标出现绿色像素对勾，并弹出居中的像素对勾「完成」按钮，点击后由服务端扣除物品并完成任务
  - 已完成显示绿色像素对勾，条件自动完成显示沙漏图标；悬停底部提示行可查看任务状态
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
  - 支持 ProbeJS：执行 `/probejs dump` 后自动生成 `ModonomiconTasks`、`TaskView`、`TaskEditor`、`ConditionContext` 的类型提示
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

将脚本放入 `kubejs/server_scripts/`（完整示例见 `examples/kubejs/server_scripts/modonomicon_tasks_example.js`），修改后执行 `/reload` 即可生效；脚本被删除或重载后任务会恢复原定义并重新应用当前脚本。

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
| 查询 | `getTasks()` / `getTask(id)` / `hasTask(id)` / `getTaskCount()` | 返回只读 `TaskView` 快照；`TaskView` 提供 `getId/getTitle/getDescription/getSubmitMode/getSubmitValue/getSubmitCount/getRequires/getUnlockConditions/getCompletionType/getCompletionValue` 等 getter |
| 修改任务 | `modifyTask(id, task => { ... })` | `TaskEditor` 提供 `setTitle/setDescription/setIcon/setIconStack/clearSubmit/setSubmitItem/setSubmitStack/setSubmitTag/setSubmitItems/setRequires/addRequires/clearRequires/addUnlockCondition/clearUnlockConditions/clearAvailability/setCompleteWhenAdvancement/setCompleteWhenTask/setCompleteWhenTasks/setCompleteWhenCondition/clearCompleteWhen/setRewardItems/setRewardXp/setRewardCommand/setHideWhenLocked` |
| 解锁条件 | `registerCondition(id, player => bool)`；`registerCondition(id, tooltip, (player, ctx) => bool)`；`unregisterCondition(id)`；`hasCondition(id)`；`getConditions()` | `ctx` 为 `ConditionContext`，提供 `getType/getBookId/getCategoryId/getEntryId/getPageNumber/hasPage` |
| 玩家操作 | `isCompleted` / `getProgress` / `isAvailable` / `complete` / `reset` / `setProgress` / `addProgress` / `removeProgress` | 首个参数均为 `ServerPlayer`；`complete/setProgress/addProgress/removeProgress` 支持可选末尾 `grantRewards: boolean` 参数 |
| 刷新 | `evaluate(player)` / `refresh(player)` / `refreshAll()` | 重新评估自动完成条件、KJS 解锁条件并同步 |

条件也可直接写在书 JSON 中（任务、书页、条目、分类的 `condition` 字段均可用）：

```json
{"type": "modonomicon_tasks:kjs", "id": "mypack:level_ten", "tooltip": "需要 10 级经验"}
```

KJS 条件会在服务端每秒评估一次，仅在解锁状态变化时同步客户端；`modifyTask` 的修改会自动同步到已安装模组的客户端（重建书数据）。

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
├── book/        # 任务页类型 BookTaskPage、任务定义 TaskDefinition
├── condition/   # 扩展解锁条件（task_completed / all_tasks_completed / any_tasks_completed）
├── task/        # 任务目录、状态管理、背包匹配、存档与客户端缓存
├── client/      # 原版书页 + 底部任务提示渲染、按钮与编辑器界面（client/editor）
├── editor/      # 编辑器数据模型、JSON 序列化、SavedData 与服务端应用逻辑
├── network/     # 网络载荷与注册
├── command/     # /modonomicon_tasks 命令
├── event/       # 服务端 tick、进度、数据同步事件
├── script/      # KubeJS 脚本 API 与生命周期（纯 Java，不依赖 KubeJS）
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