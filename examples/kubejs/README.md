# Modonomicon Tasks · KubeJS 单方法示例库（按 API 类型分组 / 同类共享示例书）

适用版本：`Modonomicon Tasks 1.1.6+`  
适用环境：Minecraft `1.21.1` / NeoForge / KubeJS `2101.7.x` / Modonomicon `1.123.4`

本库把全部 KubeJS 公开 API 拆成 **235 个方法示例文件**，按 **13 个 API 类型**分目录（`by_class/<API类型>/<方法名>.js`）；每个文件只演示一个方法（同名重载集中在同一个文件内全部展示）。**同一个 API 类型目录中的方法示例指向同一本共享示例书**，不再每个方法各建一本书。

```text
by_class/
├── TaskEditor/
│   ├── 00_shared_taskeditor.js   # 定义共享示例书 kjsdemo:taskeditor_demo
│   ├── addRequires.js
│   ├── setSubmitItem.js
│   └── ...                       # 40 个方法示例，全部写入同一本书
├── BookEditor/
│   ├── 00_shared_bookeditor.js   # 定义共享示例书 kjsdemo:bookeditor_demo
│   ├── setName.js
│   ├── setDefaultTextColor.js
│   └── ...                       # 27 个方法示例，全部修改同一本书
├── CategoryEditor/
│   ├── 00_shared_categoryeditor.js
│   └── ...
├── EntryEditor/
├── PageEditor/
├── BaseEditor/
├── ConditionContext/
├── ModonomiconBooks/
├── ModonomiconTasks/
├── TaskView/
├── BookView/
├── CategoryView/
└── EntryView/
```

## 各类型指向的书籍

| API 类型 | 共享示例书 | 说明 |
|---|---|---|
| `TaskEditor` | `kjsdemo:taskeditor_demo` | 40 个方法各生成同一本书中的一个条目/任务页，打开一本书即可看完 |
| `EntryEditor` | `kjsdemo:entryeditor_demo` | 每个方法对应共享书中的一个条目示例 |
| `PageEditor` | `kjsdemo:pageeditor_demo` | 28 个方法对应共享书中的页面示例条目（含任务页右侧栏 10 个方法） |
| `BaseEditor` | `kjsdemo:baseeditor_demo` | 每个方法对应共享书中的一个条件示例条目 |
| `ConditionContext` | `kjsdemo:conditioncontext_demo` | 每个方法注册条件并挂到共享书对应条目页面 |
| `BookEditor` | `kjsdemo:bookeditor_demo` | 27 个方法全部修改同一本书的字段 |
| `CategoryEditor` | `kjsdemo:cateditor_demo` | 18 个方法全部修改同一本书的 `demo` 章节 |
| `ModonomiconBooks` | `kjsdemo:books_demo` | `modifyBook / addCategory / modifyCategory / addEntry / modifyEntry` 指向共享书；查询方法统一查内置 `modonomicon_tasks:guide`；`defineBook / addBook / removeBook / removeCategory / removeEntry` 本身是建书/删书操作，使用各自临时书 ID |
| `TaskView` / `BookView` / `CategoryView` / `EntryView` | 内置 `modonomicon_tasks:guide` | 只读查询，同目录所有方法都查询同一本内置书 |
| `ModonomiconTasks` | 内置 `modonomicon_tasks:guide` | 任务/条件/侧栏实时数据 provider 操作围绕内置任务与条件；任务 ID 使用 `modonomicon_tasks:gather_logs` 等内置任务（侧栏 provider 示例注册 `kjsdemo:*` 演示 ID） |

## 使用方法

1. **按类复制**：把需要的 API 类型目录整体复制到 `kubejs/server_scripts/` 下，保持目录名，例如：
   ```text
   kubejs/server_scripts/TaskEditor/00_shared_taskeditor.js
   kubejs/server_scripts/TaskEditor/setSubmitItem.js
   ...
   ```
   目录内的 `00_shared_*.js` 必须一起复制，且文件名以 `00_` 开头，保证先加载并创建共享示例书。
2. 执行 `/reload`。
3. 获取对应共享示例书：
   ```mcfunction
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:taskeditor_demo"]
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:entryeditor_demo"]
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:pageeditor_demo"]
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:baseeditor_demo"]
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:conditioncontext_demo"]
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:bookeditor_demo"]
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:cateditor_demo"]
   /give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:books_demo"]
   ```
4. 每个文件顶部注释列出方法签名与作用；主体里用 `// ★ 本文件演示的方法` 标出唯一目标方法。
5. 只想看单个方法时也可以只复制该文件 **加上同目录的 `00_shared_*.js`**；只复制方法文件而不带共享书引导文件时，`modifyBook / addEntry / modifyCategory` 等会找不到共享书而报错。

## 注意事项

- **同一类共用一本书**：每个类型目录下只有一个 `00_shared_*.js`，目录内方法示例不再各自 `defineBook`，而是往这本共享书里添加条目或修改同一本书/同一个章节。
- **不要混用旧版文件**：请只使用新的 `by_class/<类型>/` 目录；旧版按方法名分散、每文件独立建书的示例已移除。
- **玩家操作示例会真实执行**：`ModonomiconTasks/complete.js`、`reset.js`、`setProgress.js` 等文件在 `PlayerEvents.loggedIn` 中直接调用，玩家登录时会改动内置 `modonomicon_tasks:gather_logs` 的进度；请只在测试存档使用或自行改为条件触发。
- **ModonomiconBooks 的建书/删书方法**：`defineBook`、`addBook`、`removeBook`、`removeCategory`、`removeEntry` 本身会创建或删除书籍，无法共用同一本共享书，因此这些文件各自使用独立的临时书 ID；其余书籍管理方法统一指向 `kjsdemo:books_demo`。
- **示例 ID 前缀**：临时书、章节、条目、条件统一使用 `kjsdemo` 命名空间且按类型/方法区分，避免不同示例互相覆盖。
- **默认文字颜色**：共享书引导文件与示例使用深棕色标题 `0x6B4A1E`、深色正文 `0x2B2118`；传 `0` 可恢复 Modonomicon 默认颜色，不要把正文设成 `0xFFFFFF`，否则羊皮纸书页正文会全白。
- **重载方法**：`registerCondition`、`complete`、`setProgress`、`addProgress`、`removeProgress`、`setSubmitItem`、`setSubmitStack`、`setSubmitTag` 的多个重载在同一个 `<方法名>.js` 中全部调用展示。
- **继承方法**：`CategoryEditor`、`EntryEditor`、`PageEditor` 继承自 `BaseEditor` 的条件方法统一在 `BaseEditor/` 目录演示，并在 `kjsdemo:baseeditor_demo` 共享书中生成对应条件条目。
- **内部方法**：`TaskEditor.create`、`TaskView.of`、`ConditionContext.from` 属于内部桥接，KubeJS 脚本不直接调用，因此未生成示例文件；`TaskEditor.build()` 正常由 API 自动调用，示例中调用一次仅作展示。
