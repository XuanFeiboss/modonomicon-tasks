# Modonomicon Tasks KubeJS API 覆盖清单

对应脚本：

- `01_modonomicon_tasks_full_api.js`（任务 API）
- `02_modonomicon_books_full_api.js`（书籍结构 API）

> 表中所有方法均在配套脚本中有实际调用（不是仅写在注释里）。条件方法 `setCondition*` 在同一示例对象上连续调用时会先后覆盖，实际使用时请只保留需要的一条。内部桥接方法见文末说明。

## 1. `ModonomiconTasks`（`TaskApi`）

| 方法 | 示例位置 / 说明 |
| --- | --- |
| `getTasks()` | `01` · 登录事件查询：任务列表 |
| `getTask(taskId)` | `01` · 登录事件查询：`modonomicon_tasks:gather_logs` |
| `hasTask(taskId)` | `01` · 登录事件查询日志 |
| `getTaskCount()` | `01` · 登录事件查询日志 |
| `modifyTask(taskId, modifier)` | `01` · 修改 `modonomicon_tasks:gather_logs`；另演示 `null` 回调返回 `false` |
| `registerCondition(id, player => bool)` | `01` · 注册 `kjsdemo:task_creative_only` |
| `registerCondition(id, tooltip, (player, ctx) => bool)` | `01` · 注册 `kjsdemo:task_level_ten`，并在回调内读取 `ConditionContext` 全部 getter |
| `unregisterCondition(id)` | `01` · 注销临时条件 `kjsdemo:task_temp_condition` |
| `hasCondition(id)` | `01` · 注册/注销前后查询 |
| `getConditions()` | `01` · 打印全部已注册条件 ID |
| `isCompleted(player, taskId)` | `01` · 登录事件内玩家操作示例（受开关控制） |
| `getProgress(player, taskId)` | `01` · 同上 |
| `isAvailable(player, taskId)` | `01` · 同上 |
| `complete(player, taskId)` | `01` · 同上，两参数重载 |
| `complete(player, taskId, grantRewards)` | `01` · 同上，三参数重载 |
| `reset(player, taskId)` | `01` · 同上 |
| `setProgress(player, taskId, value)` | `01` · 同上，三参数重载 |
| `setProgress(player, taskId, value, grantRewards)` | `01` · 同上，四参数重载 |
| `addProgress(player, taskId, delta)` | `01` · 同上，三参数重载 |
| `addProgress(player, taskId, delta, grantRewards)` | `01` · 同上，四参数重载 |
| `removeProgress(player, taskId, delta)` | `01` · 同上，三参数重载 |
| `removeProgress(player, taskId, delta, grantRewards)` | `01` · 同上，四参数重载 |
| `evaluate(player)` | `01` · 同上 |
| `refresh(player)` | `01` · 同上 |
| `refreshAll()` | `01` · 同上 |

> 玩家写操作示例默认被 `ENABLE_PLAYER_OPERATION_EXAMPLES = false` 包裹，避免登录即改动进度；把开关改成 `true` 即可实际执行。

## 2. `TaskEditor`

`01` 中 `modifyTask` 演示了 getter 与常用 setter；全部 getter/setter 重载在 `02` 的总览条目任务页 `main_task` 回调里完整调用。

| 方法 | 示例位置 / 说明 |
| --- | --- |
| `getId()` | `01` 修改前/后日志；`02` `main_task` 回调 |
| `getTitle()` | 同上 |
| `getDescription()` | 同上 |
| `hasSubmit()` | 同上 |
| `getSubmitCount()` | 同上 |
| `isSubmitConsume()` | 同上 |
| `getRequires()` | 同上 |
| `getUnlockConditions()` | 同上 |
| `getRewardXp()` | 同上 |
| `getRewardCommand()` | 同上 |
| `isHideWhenLocked()` | 同上 |
| `isDirty()` | 同上 |
| `setTitle(text)` | `01` `modifyTask`；`02` `main_task` |
| `setTitleComponent(component)` | `02` `main_task`，使用 `Text.of(...)` |
| `setDescription(text)` | `01` / `02` |
| `setDescriptionComponent(component)` | `02` `main_task`，使用 `Text.of(...)` |
| `setIcon(itemId)` | `02` `main_task` / `other_task` / `third_task` |
| `setIconStack(stack)` | `02` `main_task`，使用 `Item.of('minecraft:oak_log')` |
| `clearSubmit()` | `02` `other_task` / `third_task`，以及 `main_task` 中 `clearCompleteWhen` 前的演示 |
| `setSubmitItem(itemId, count)` | `02` `main_task` 两参数重载 |
| `setSubmitItem(itemId, count, consume)` | `01` `modifyTask`；`02` `main_task` 三参数重载 |
| `setSubmitStack(stack, count)` | `02` `main_task` 两参数重载 |
| `setSubmitStack(stack, count, consume)` | `02` `main_task` 三参数重载 |
| `setSubmitTag(tagId, count)` | `02` `main_task` 两参数重载 |
| `setSubmitTag(tagId, count, consume)` | `02` `main_task` 三参数重载 |
| `setSubmitItems(itemIds, count, consume)` | `02` `main_task` |
| `setRequires(taskIds)` | `02` `main_task` / `other_task` / `third_task` |
| `addRequires(taskIds)` | `02` `main_task` |
| `clearRequires()` | `02` `main_task` |
| `addUnlockCondition(conditionId)` | `02` `main_task` / `other_task` |
| `clearUnlockConditions()` | `02` `main_task` |
| `clearAvailability()` | `02` `main_task` |
| `clearCompleteWhen()` | `02` `main_task` |
| `setCompleteWhenClick()` | `02` `other_task`（点击对勾完成）及 `lab_a/lab_b/lab_c/lab_reborn` |
| `setCompleteWhenAdvancement(advancementId)` | `02` `main_task` |
| `setCompleteWhenTask(taskId)` | `02` `main_task` / `third_task` |
| `setCompleteWhenTasks(taskIds, requireAll)` | `02` `main_task`，`requireAll = true` 与 `false` 各调用一次 |
| `setCompleteWhenCondition(conditionId)` | `02` `main_task` |
| `setRewardItems(itemIds)` | `02` `main_task` / `other_task` |
| `setRewardXp(xp)` | `01` `modifyTask`；`02` 多个任务 |
| `setRewardCommand(command)` | `02` `main_task` / `other_task` |
| `setHideWhenLocked(hideWhenLocked)` | `02` `main_task` / `other_task` |
| `build()` | `02` `main_task` 末尾调用一次并注释说明由 API 自动调用 |

内部静态方法 `TaskEditor.create(ResourceLocation)` 不直接暴露给 KubeJS 脚本，示例通过 `page.addTask(...)` 获取 `TaskEditor`，未直接调用。

## 3. `TaskView`

`01` 登录事件中查询内置任务 `modonomicon_tasks:gather_logs`，一次性调用全部 getter；`02` 查询 `kjsdemo:main_task` 再调用一遍。

| 方法 | 方法 | 方法 |
| --- | --- | --- |
| `getId()` | `getTitle()` | `getDescription()` |
| `getIconItem()` | `hasSubmit()` | `getSubmitMode()` |
| `getSubmitValue()` | `getSubmitCount()` | `isSubmitConsume()` |
| `getRequires()` | `getUnlockConditions()` | `getCompletionType()` |
| `getCompletionValue()` | `isManualCompletion()` | `isHideWhenLocked()` |
| `getRewardItems()` | `getRewardXp()` | `getRewardCommand()` |

内部桥接 `TaskView.of(...)` 不直接调用。

## 4. `ConditionContext`

在 `01` 注册 `kjsdemo:task_level_ten` 的 `(player, ctx) => ...` 回调中逐一读取：

`getType()`、`getBookId()`、`getCategoryId()`、`getEntryId()`、`getPageNumber()`、`hasPage()`。

内部桥接 `ConditionContext.from(...)` 不直接调用。

## 5. `ModonomiconBooks` / `Modonomicon`（`BookApi`）

| 方法 | 示例位置 / 说明 |
| --- | --- |
| `getBooks()` | `02` 登录事件查询 |
| `getBook(bookId)` | `02` 登录事件查询 `kjsdemo:all_api`，覆盖 `BookView` 全部 getter |
| `getCategories(bookId)` | `02` 通过别名 `Modonomicon.getCategories(...)` 调用 |
| `getCategory(bookId, categoryId)` | `02` 登录事件查询 `basics`，覆盖 `CategoryView` 全部 getter |
| `getEntries(bookId, categoryId)` | `02` 分别传 `null` 与 `'basics'` 调用 |
| `getEntry(bookId, entryId)` | `02` 查询 `basics/overview`，覆盖 `EntryView` 全部 getter |
| `addBook(bookId, editor)` | `02` 创建临时书 `kjsdemo:crud_lab` |
| `defineBook(bookId, editor)` | `02` 创建主示例书 `kjsdemo:all_api` |
| `modifyBook(bookId, editor)` | `02` 修改 `kjsdemo:crud_lab` 书名与 tooltip |
| `removeBook(bookId)` | `02` 清理 `kjsdemo:crud_lab` |
| `addCategory(bookId, categoryId, editor)` | `02` 主书 `basics` / `conditions` 章节，以及临时书 `lab_cat` |
| `modifyCategory(bookId, categoryId, editor)` | `02` 修改临时书 `lab_cat` 描述 |
| `removeCategory(bookId, categoryId)` | `02` 删除临时书 `lab_cat` |
| `addEntry(bookId, categoryId, entryId, editor)` | `02` 主书各条目，以及临时书 `lab_cat/lab_entry` |
| `modifyEntry(bookId, entryId, editor)` | `02` 页面实验室、任务实验室、总览 JSON 页编辑，以及临时条目修改 |
| `removeEntry(bookId, entryId)` | `02` 删除临时书 `lab_cat/lab_entry` |

## 6. `BookEditor`

全部在 `02` · `defineBook('kjsdemo:all_api', book => ...)` 中调用；`getId()` 另在 `addBook` 回调中调用一次。

- 读取：`getId()`
- 基础信息：`setName(name)`、`setDescription(description)`、`setTooltip(tooltip)`、`setCreativeTab(creativeTab)`、`setModel(model)`、`setGenerateBookItem(generate)`、`setCustomBookItem(itemId)`（先设为 `modonomicon_tasks:guide_book`，再传 `null` 清除）
- 字体与纹理：`setFont(fontId)`、`setBookOverviewTexture(texture)`、`setFrameTexture(texture)`、`setBookContentTexture(texture)`、`setCraftingTexture(texture)`、`setTurnPageSound(soundId)`、`setSinglePageTexture(texture)`
- 颜色与按钮：`setDefaultTitleColor(argb)`、`setDefaultTextColor(argb)`、`setCategoryButtonIconScale(scale)`、`setAutoAddReadConditions(value)`
- 显示模式：`setDisplayMode(mode)`（`index` → `node`）、`setPageDisplayMode(mode)`（`single_page` → `double_page`）
- 其他：`setAllowOpenBooksWithInvalidLinks(value)`、`setTextOffsets(x, y, width, height)`、`setTextOffsetX(x)`、`setTextOffsetY(y)`、`setTextOffsetWidth(width)`、`setTextOffsetHeight(height)`

## 7. `CategoryEditor`

`02` · `addCategory('kjsdemo:all_api', 'basics', category => ...)` 中调用全部方法：

- 读取：`getId()`、`getName()`、`getCondition()`
- 内容与图标：`setName(name)`、`setDescription(description)`、`setIconItem(itemId)`、`setIconTexture(texture, width, height)`
- 排序与显示：`setSortNumber(sortNumber)`、`setDisplayMode(mode)`（`index` → `node`）
- 背景与滚动：`setBackground(texture)`、`setBackgroundSize(width, height)`、`setMaxScroll(x, y)`、`setBackgroundTextureZoomMultiplier(multiplier)`、`setEntryTextures(texture)`
- 入口行为：`setShowCategoryButton(show)`、`setEntryToOpen(entryId)`、`clearEntryToOpen()`、`setOpenEntryToOpenOnlyOnce(value)`
- 继承自 `BaseEditor` 的条件方法见第 10 节（在 `basics` 章节回调中全部调用）

## 8. `EntryEditor`

`02` 中分散在 `basics/overview`、`basics/conditions`、`basics/page_ops_lab`、`basics/task_lab` 及临时书 `lab_cat/lab_entry` 的创建/修改回调中：

- 读取：`getId()`、`getName()`、`getCondition()`
- 基本字段：`setName(name)`、`setDescription(description)`、`setIconItem(itemId)`、`setIconTexture(texture, width, height)`
- 位置与排序：`setPosition(x, y)`、`setX(x)`、`setY(y)`、`setSortNumber(sortNumber)`、`setBackgroundIndices(u, v)`
- 锁定与父条目：`setHideWhileLocked(value)`、`setShowWhenAnyParentUnlocked(value)`、`setParents(parentEntryIds)`、`setParent(parentEntryId)`、`clearParents()`
- 页面查询：`getPageCount()`、`getPageTypes()`
- 添加页面：`addTextPage(config)`、`addTaskPage(config)`、`addSpotlightPage(config)`、`addImagePage(config)`、`addEmptyPage(config)`、`addPageJson(pageJson)`
- 页面编辑：`editPage(index, config)`（总览 JSON 页 + 页面实验室）、`insertPage(index, pageJson)`、`removePage(index)`、`clearPages()`
- 继承自 `BaseEditor` 的条件方法见第 10 节（在 `basics/conditions` 条目回调中全部调用）

## 9. `PageEditor`

`02` 中各页面/任务回调中调用：

- 通用：`getType()`、`getAnchor()`、`setAnchor(anchor)`、`setTitle(title)`、`setText(text)`、`setUseMarkdownTitle(value)`、`setShowTitleSeparator(value)`、`getCondition()`
- 任务页：`getTaskCount()`、`setEditorId(editorId)`、`addTask(taskId, config)`、`editTask(index, config)`、`removeTask(index)`、`clearTasks()`
- 聚焦页：`setSpotlightItem(itemId)`
- 图片页：`setImages(imageIds)`、`setBorder(border)`、`setUseLegacyRendering(value)`
- 继承自 `BaseEditor` 的条件方法见第 10 节（在 `conditions` 条目的首个文本页回调中全部调用）

## 10. `BaseEditor`（CategoryEditor / EntryEditor / PageEditor 共用）

以下 13 个方法在 `CategoryEditor`（`basics` 章节）、`EntryEditor`（`basics/conditions` 条目）、`PageEditor`（`conditions` 条目首文本页）三种编辑器回调中各完整调用一遍：

| 方法 | 说明 |
| --- | --- |
| `getCondition()` | 读取当前条件 |
| `getContextId()` | 读取相对 ID 解析上下文 |
| `clearCondition()` | 清除条件（`modonomicon:none`） |
| `setConditionTrue()` | 始终为真（`modonomicon:true`） |
| `setConditionKjs(conditionId)` | 引用 `registerCondition` 注册的 KJS 条件 |
| `setConditionTaskCompleted(taskId)` | 要求指定任务已完成 |
| `setConditionAllTasksCompleted(taskIds)` | 要求全部任务已完成 |
| `setConditionAnyTasksCompleted(taskIds)` | 要求任意任务已完成 |
| `setConditionAdvancement(advancementId)` | 要求已获得进度 |
| `setConditionEntryUnlocked(entryId)` | 要求条目已解锁 |
| `setConditionEntryRead(entryId)` | 要求条目已阅读 |
| `setConditionModLoaded(modId)` | 要求模组已加载 |
| `setConditionJson(conditionJson)` | 原生 Modonomicon 条件 JSON 字符串 |

> 条件 setter 返回 `BaseEditor`，示例中均为独立语句调用，避免在条件 setter 后链式调用子类专属方法（文档也建议如此）。

## 11. 只读视图

| 视图 | 方法 | 示例位置 |
| --- | --- | --- |
| `BookView` | `getId()`、`getName()`、`getTooltip()`、`getCategoryIds()` | `02` 登录事件查询 `kjsdemo:all_api` |
| `CategoryView` | `getId()`、`getName()`、`getSortNumber()`、`getEntryIds()` | `02` 登录事件查询 `basics` |
| `EntryView` | `getId()`、`getCategoryId()`、`getName()`、`getDescription()`、`getX()`、`getY()`、`getSortNumber()`、`getPageTypes()` | `02` 登录事件查询 `basics/overview` |

## 12. 内部桥接方法（无需直接调用）

以下方法属于模组内部桥接，KubeJS 脚本不会直接实例化这些类，因此示例不直接调用：

- `TaskEditor.create(ResourceLocation)`：由 `PageEditor.addTask` 内部调用
- `TaskView.of(TaskDefinition)`：由 `ModonomiconTasks.getTasks/getTask` 内部调用
- `ConditionContext.from(...)`：由条件评估系统内部构造
- `TaskEditor.build()`：虽然公开且示例在 `main_task` 中调用了一次作展示，但正常由 `addTask/editTask/modifyTask` 自动调用，脚本无需手动使用返回值