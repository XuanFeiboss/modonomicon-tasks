# 更新日志

## 1.0.5

- 重构游戏内可视化编辑器界面：改为与 Modonomicon 书页一致的羊皮书本双页风格
- 复用原模组 `book_content.png` 书本贴图与标题分隔装饰，新增契合书页的输入框、按钮与文字配色
- 任务编辑界面新增右侧「任务概要」页，实时展示任务 ID、标题、图标、前置/提交/自动完成条件与奖励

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