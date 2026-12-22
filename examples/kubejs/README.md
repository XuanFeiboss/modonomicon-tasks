# Modonomicon Tasks · KubeJS 单方法示例库（按方法名聚合）

适用版本：`Modonomicon Tasks 1.1.4+`  
适用环境：Minecraft `1.21.1` / NeoForge / KubeJS `2101.7.x` / Modonomicon `1.123.4`

本库把全部 KubeJS 公开 API 拆成 **221 个独立示例文件（181 个方法名）**：每个文件只演示一个 API 方法（同名重载集中在同一个文件内展示），**同名方法放在同一个方法目录下**，目录内再按 API 类型分文件。

```text
by_method/
├── addProgress/
│   └── ModonomiconTasks.js
├── getId/                  # 同名方法跨类型聚合在同一目录
│   ├── BookEditor.js
│   ├── BookView.js
│   ├── CategoryEditor.js
│   ├── CategoryView.js
│   ├── EntryEditor.js
│   ├── EntryView.js
│   ├── TaskEditor.js
│   └── TaskView.js
├── setTitle/               # 同名方法也在一起
│   ├── PageEditor.js
│   └── TaskEditor.js
└── ...
```

- 目录名 = 方法名（如 `setSubmitItem`）。
- 文件名 = 声明该方法的 API 类型（如 `TaskEditor.js`）。
- 文件名路径格式：`by_method/<方法名>/<API 类型>.js`。
- 涉及 API 类型：`ModonomiconTasks`、`TaskEditor`、`TaskView`、`ConditionContext`、`ModonomiconBooks`、`BookEditor`、`CategoryEditor`、`EntryEditor`、`PageEditor`、`BaseEditor`、`BookView`、`CategoryView`、`EntryView`。

完整方法索引（按方法名排列，列出每个同名方法对应哪些类型）见 `INDEX.md`。

## 使用方法

1. 在 `by_method/` 下按方法名找到目录（例如 `by_method/setSubmitItem/`），再按 API 类型打开文件（例如 `TaskEditor.js`）。
2. 只复制需要的文件到 `kubejs/server_scripts/`，执行 `/reload`。
3. 每个文件顶部注释列出方法签名与作用；主体里用 `// ★ 本文件演示的方法` 标出唯一的目标方法。
4. 为了让单个文件可以独立加载运行，编辑器/视图类示例会带最小「前置上下文」（如 `defineBook`、`addCategory`、`addEntry`、`PlayerEvents.loggedIn`），这些只是让示例成立的最小包装，不是本文件要演示的方法。

## 注意事项

- **不要一次把整个 `by_method/` 都复制进 `server_scripts/`**：每个文件都会创建自己的示例书（ID 前缀 `kjsdemo:`）或在登录事件输出日志，全部同时加载会产生大量示例书和登录日志。按需复制单个文件即可。
- **玩家操作示例会真实执行**：`by_method/complete/ModonomiconTasks.js`、`by_method/reset/ModonomiconTasks.js`、`by_method/setProgress/ModonomiconTasks.js` 等文件在 `PlayerEvents.loggedIn` 中直接调用，玩家登录时会改动 `modonomicon_tasks:gather_logs` 的进度；请只在测试存档使用或自行改为条件触发。
- **示例 ID 前缀**：所有临时书、章节、条件都使用 `kjsdemo` 命名空间且带类型/方法名，避免不同示例之间互相覆盖。
- **默认文字颜色**：`by_method/setDefaultTitleColor/BookEditor.js` 使用深棕色 `0x6B4A1E`，`by_method/setDefaultTextColor/BookEditor.js` 使用 `0x2B2118`；传 `0` 可恢复 Modonomicon 默认颜色，不要把正文设成 `0xFFFFFF`，否则羊皮纸书页正文会全白。
- **重载方法**：`registerCondition`、`complete`、`setProgress`、`addProgress`、`removeProgress`、`setSubmitItem`、`setSubmitStack`、`setSubmitTag` 的多个重载在同一个 `by_method/<方法名>/<类型>.js` 文件中全部调用展示。
- **继承方法**：`CategoryEditor`、`EntryEditor`、`PageEditor` 继承自 `BaseEditor` 的条件方法（`setConditionKjs`、`setConditionTrue` 等）统一放在 `BaseEditor.js` 文件中（例如 `by_method/setConditionKjs/BaseEditor.js`）；`getCondition` 则在 `BaseEditor.js`、`CategoryEditor.js`、`EntryEditor.js`、`PageEditor.js` 中分别有对应示例，放在同一个 `getCondition/` 目录。
- **内部方法**：`TaskEditor.create`、`TaskView.of`、`ConditionContext.from` 属于内部桥接，KubeJS 脚本不直接调用，因此未生成示例文件；`TaskEditor.build()` 正常由 API 自动调用，示例中调用一次仅作展示。
- **Component / ItemStack**：示例使用 KubeJS 2101 的 `Text.of('...')` 与 `Item.of('minecraft:oak_log')`，可自行替换为 `Text.translate('语言键')` 或带组件的物品栈。
