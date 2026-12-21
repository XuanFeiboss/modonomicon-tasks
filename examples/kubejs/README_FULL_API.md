# Modonomicon Tasks · KubeJS 全 API 示例包

适用版本：`Modonomicon Tasks 1.1.4+`  
适用环境：Minecraft `1.21.1` / NeoForge / KubeJS `2101.7.x` / Modonomicon `1.123.4`

本包提供两份可直接放进 `kubejs/server_scripts/` 的服务端脚本，**逐一覆盖** `ModonomiconTasks`、`TaskEditor`、`TaskView`、`ConditionContext`、`ModonomiconBooks`、`BookEditor`、`CategoryEditor`、`EntryEditor`、`PageEditor`、`BaseEditor`、`BookView`、`CategoryView`、`EntryView` 的全部公开方法（含重载）。

## 文件说明

| 文件 | 内容 |
| --- | --- |
| `kubejs/server_scripts/01_modonomicon_tasks_full_api.js` | `ModonomiconTasks` 全部方法、条件注册/注销、`modifyTask`、`TaskView` 全部 getter、`ConditionContext` 全部 getter、玩家任务操作（默认关闭写操作）、`TaskEditor` 全部 getter 与部分常用 setter |
| `kubejs/server_scripts/02_modonomicon_books_full_api.js` | `ModonomiconBooks` 全部方法、`BookView/CategoryView/EntryView` 全部 getter、`BookEditor`/`CategoryEditor`/`EntryEditor`/`PageEditor` 全部方法、`BaseEditor` 全部条件方法（在三种编辑器上各演示一遍）、`TaskEditor` 全部 setter（含所有重载）、所有页面类型、临时书的 CRUD/删除演示 |
| `API_COVERAGE.md` | 逐类方法覆盖清单，方便核对“每个方法在哪一段示例里” |

## 安装与使用

1. 把本包的 `kubejs` 文件夹合并复制到你的游戏/服务端目录（或只把两个 `.js` 文件复制到 `kubejs/server_scripts/`）。
2. 启动游戏或执行 `/reload`。
3. 获取示例书：

   ```mcfunction
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:all_api"]
   ```

   示例书 ID 为 `kjsdemo:all_api`，包含两个章节：

   - **全书 API 示例**：总览条目（文本页 / 任务页 / 聚焦页 / 图片页 / 空白页 / JSON 页面）、条件与前置条目示例。
   - **条件与操作实验室**：页面增删改实验室、任务增删改实验室。

4. 在服务端日志中搜索 `[KJS-Tasks-AllAPI]` / `[KJS-Books-AllAPI]` 可看到各 getter、条件回调上下文、页面/任务数量的输出示例。

## 使用前注意

- **旧示例脚本**：如果你原本同时放着旧的 `modonomicon_tasks_example.js` / `modonomicon_books_example.js`，它们与本包不冲突（书籍 ID 不同），但会重复修改内置 `modonomicon_tasks:gather_logs` 任务，也会各自注册不同的条件 ID。想要干净体验时建议先移除旧示例，只保留本包两个脚本。
- **内置任务修改**：`01` 脚本用 `modifyTask('modonomicon_tasks:gather_logs', ...)` 修改了内置示例书任务的标题/描述/提交要求，用于演示 `modifyTask`；删除脚本或 `/reload` 后会恢复原始定义再重新应用当前脚本。
- **玩家写操作默认关闭**：`01` 脚本顶部的 `ENABLE_PLAYER_OPERATION_EXAMPLES = false` 控制 `complete/reset/setProgress/addProgress/removeProgress/evaluate/refresh/refreshAll` 的演示。设为 `true` 后玩家每次登录都会实际改动 `modonomicon_tasks:gather_logs` 的进度，请只在测试存档开启。
- **临时 CRUD 书**：`02` 脚本会创建 `kjsdemo:crud_lab`，在同一批脚本动作里依次演示 `modifyBook / modifyCategory / modifyEntry / removeEntry / removeCategory / removeBook`，执行完后不会留下这本书。
- **脚本动作是排队的**：`defineBook / addCategory / addEntry ...` 不会立即生效，而是在 Modonomicon 构建书数据时统一执行；脚本顶层的 `getBooks()/getBook()` 可能还看不到刚定义的书。示例把 `ModonomiconBooks` 的查询放在 `PlayerEvents.loggedIn` 中，此时动作已经执行完毕。
- **Component / ItemStack 写法**：示例使用 KubeJS 2101 的 `Text.of('...')` 与 `Item.of('minecraft:oak_log')` 传入 `setTitleComponent`、`setDescriptionComponent`、`setIconStack`、`setSubmitStack`。如需翻译文本，可把 `Text.of(...)` 换成 `Text.translate('你的语言键')`。
- **内部桥接方法**：`TaskEditor.create(ResourceLocation)`、`TaskView.of(...)`、`ConditionContext.from(...)` 属于模组内部桥接，KubeJS 脚本不需要也不应直接调用；示例通过 `addTask`、`getTask`、条件回调自然拿到对应对象。`TaskEditor.build()` 正常由 API 自动调用，示例里只调用一次以展示该方法存在，不会用返回值覆盖任务。

## 命名空间约定

示例统一使用 `kjsdemo` 命名空间，避免和你的整合包命名空间冲突：

- 书：`kjsdemo:all_api`
- 章节：`kjsdemo:basics`、`kjsdemo:conditions`
- 条目：`kjsdemo:basics/overview`、`kjsdemo:basics/conditions`、`kjsdemo:basics/page_ops_lab`、`kjsdemo:basics/task_lab`
- 任务：`kjsdemo:main_task`、`kjsdemo:other_task`、`kjsdemo:third_task`、`kjsdemo:lab_reborn`
- 条件：`kjsdemo:task_level_ten`、`kjsdemo:task_creative_only`、`kjsdemo:book_always_true`、`kjsdemo:book_level_ten`

需要改成自己的命名空间时，全文替换 `kjsdemo` 即可（书、章节、条目、任务、条件 ID 会一起变化）。