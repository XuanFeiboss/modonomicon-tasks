# Modonomicon Tasks

面向 Minecraft **1.21.1 / NeoForge** 的 [Modonomicon](https://github.com/klikli-dev/modonomicon) 附属模组：在模组秘典书中加入可交互的任务板、物品提交、自定义解锁条件，以及游戏内可视化任务页编辑器。

> Task board addon for Modonomicon on Minecraft 1.21.1 NeoForge: data-driven task pages, inventory-checked item submission, task-based unlock conditions for pages/entries, and an in-game visual editor. Licensed under MIT.

## 功能特性

- **数据驱动任务页**：使用 `modonomicon_tasks:task` 页面类型，可在任意 Modonomicon 书籍条目中声明任务页与任务列表。
- **物品提交任务**：
  - 支持单个物品、物品标签（如 `#minecraft:planks`）、物品列表（任意一种）三种匹配方式
  - 支持配置需求数量与是否消耗物品
  - 任务页底部显示所需物品图标、剩余数量与背包持有数量；背包备齐后出现「完成」按钮，点击后由服务端扣除物品并完成任务
- **自动完成任务**：支持原版进度、指定任务完成、全部任务完成、任意任务完成等自动完成条件。
- **拓展解锁条件**：
  - `modonomicon_tasks:task_completed`
  - `modonomicon_tasks:all_tasks_completed`
  - `modonomicon_tasks:any_tasks_completed`
  - 可作为书页或条目的 `condition`，完成后解锁后一页或后一个节点
- **游戏内可视化任务页编辑器（1.0.2+）**：
  - 管理员（权限等级 2）可在任务页右上角点击「编辑」，或执行 `/modonomicon_tasks editor`
  - 新建 / 编辑 / 删除 / 恢复任务页，编辑页面标题、简介、页面解锁条件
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
- **示例内容**：模组内置一本示例任务书 `modonomicon_tasks:guide`，便于直接进入游戏体验。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x（开发环境 21.1.265） |
| Modonomicon | 1.105.0+（开发环境 1.123.4） |
| Java | 21 |

## 安装

1. 安装 Minecraft 1.21.1 与对应版本的 NeoForge。
2. 将 Modonomicon 与构建好的 `modonomicon_tasks-<version>.jar` 放入游戏 `mods/` 目录。
3. 启动游戏即可体验示例任务书与命令。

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
├── client/      # 任务板页面渲染、按钮与编辑器界面（client/editor）
├── editor/      # 编辑器数据模型、JSON 序列化、SavedData 与服务端应用逻辑
├── network/     # 网络载荷与注册
├── command/     # /modonomicon_tasks 命令
└── event/       # 服务端 tick、进度、数据同步事件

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