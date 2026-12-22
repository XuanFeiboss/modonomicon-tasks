# KubeJS 全 API 逐方法覆盖清单（按方法名聚合）

每个文件只演示一个 API 方法（同名重载集中在同一个文件内全部展示）；同名方法放在同一个方法目录下，目录内按 API 类型分文件。

所有示例位于 `examples/kubejs/by_method/`，可单独复制到 `kubejs/server_scripts/` 使用；使用说明见 `examples/kubejs/README.md`。

共 181 个方法名、221 个示例文件（内部桥接方法 `TaskEditor.create`、`TaskView.of`、`ConditionContext.from` 不在脚本中直接调用）。

## addBook（1 个文件）

- [`addBook/ModonomiconBooks.js`](../examples/kubejs/by_method/addBook/ModonomiconBooks.js) — `ModonomiconBooks.addBook` — `void addBook(String bookIdRaw, Consumer<BookEditor> editor)`

## addCategory（1 个文件）

- [`addCategory/ModonomiconBooks.js`](../examples/kubejs/by_method/addCategory/ModonomiconBooks.js) — `ModonomiconBooks.addCategory` — `void addCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)`

## addEmptyPage（1 个文件）

- [`addEmptyPage/EntryEditor.js`](../examples/kubejs/by_method/addEmptyPage/EntryEditor.js) — `EntryEditor.addEmptyPage` — `EntryEditor addEmptyPage(Consumer<PageEditor> config)`

## addEntry（1 个文件）

- [`addEntry/ModonomiconBooks.js`](../examples/kubejs/by_method/addEntry/ModonomiconBooks.js) — `ModonomiconBooks.addEntry` — `void addEntry(String bookIdRaw, String categoryIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)`

## addImagePage（1 个文件）

- [`addImagePage/EntryEditor.js`](../examples/kubejs/by_method/addImagePage/EntryEditor.js) — `EntryEditor.addImagePage` — `EntryEditor addImagePage(Consumer<PageEditor> config)`

## addPageJson（1 个文件）

- [`addPageJson/EntryEditor.js`](../examples/kubejs/by_method/addPageJson/EntryEditor.js) — `EntryEditor.addPageJson` — `EntryEditor addPageJson(String pageJson)`

## addProgress（1 个文件）

- [`addProgress/ModonomiconTasks.js`](../examples/kubejs/by_method/addProgress/ModonomiconTasks.js) — `ModonomiconTasks.addProgress` — `boolean addProgress(ServerPlayer player, String taskId, int delta)` / `boolean addProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards)`

## addRequires（1 个文件）

- [`addRequires/TaskEditor.js`](../examples/kubejs/by_method/addRequires/TaskEditor.js) — `TaskEditor.addRequires` — `TaskEditor addRequires(List<String> taskIds)`

## addSpotlightPage（1 个文件）

- [`addSpotlightPage/EntryEditor.js`](../examples/kubejs/by_method/addSpotlightPage/EntryEditor.js) — `EntryEditor.addSpotlightPage` — `EntryEditor addSpotlightPage(Consumer<PageEditor> config)`

## addTask（1 个文件）

- [`addTask/PageEditor.js`](../examples/kubejs/by_method/addTask/PageEditor.js) — `PageEditor.addTask` — `PageEditor addTask(String taskId, Consumer<TaskEditor> config)`

## addTaskPage（1 个文件）

- [`addTaskPage/EntryEditor.js`](../examples/kubejs/by_method/addTaskPage/EntryEditor.js) — `EntryEditor.addTaskPage` — `EntryEditor addTaskPage(Consumer<PageEditor> config)`

## addTextPage（1 个文件）

- [`addTextPage/EntryEditor.js`](../examples/kubejs/by_method/addTextPage/EntryEditor.js) — `EntryEditor.addTextPage` — `EntryEditor addTextPage(Consumer<PageEditor> config)`

## addUnlockCondition（1 个文件）

- [`addUnlockCondition/TaskEditor.js`](../examples/kubejs/by_method/addUnlockCondition/TaskEditor.js) — `TaskEditor.addUnlockCondition` — `TaskEditor addUnlockCondition(String conditionId)`

## build（1 个文件）

- [`build/TaskEditor.js`](../examples/kubejs/by_method/build/TaskEditor.js) — `TaskEditor.build` — `TaskDefinition build()`

## clearAvailability（1 个文件）

- [`clearAvailability/TaskEditor.js`](../examples/kubejs/by_method/clearAvailability/TaskEditor.js) — `TaskEditor.clearAvailability` — `TaskEditor clearAvailability()`

## clearCompleteWhen（1 个文件）

- [`clearCompleteWhen/TaskEditor.js`](../examples/kubejs/by_method/clearCompleteWhen/TaskEditor.js) — `TaskEditor.clearCompleteWhen` — `TaskEditor clearCompleteWhen()`

## clearCondition（1 个文件）

- [`clearCondition/BaseEditor.js`](../examples/kubejs/by_method/clearCondition/BaseEditor.js) — `BaseEditor.clearCondition` — `BaseEditor clearCondition()`

## clearEntryToOpen（1 个文件）

- [`clearEntryToOpen/CategoryEditor.js`](../examples/kubejs/by_method/clearEntryToOpen/CategoryEditor.js) — `CategoryEditor.clearEntryToOpen` — `CategoryEditor clearEntryToOpen()`

## clearPages（1 个文件）

- [`clearPages/EntryEditor.js`](../examples/kubejs/by_method/clearPages/EntryEditor.js) — `EntryEditor.clearPages` — `EntryEditor clearPages()`

## clearParents（1 个文件）

- [`clearParents/EntryEditor.js`](../examples/kubejs/by_method/clearParents/EntryEditor.js) — `EntryEditor.clearParents` — `EntryEditor clearParents()`

## clearRequires（1 个文件）

- [`clearRequires/TaskEditor.js`](../examples/kubejs/by_method/clearRequires/TaskEditor.js) — `TaskEditor.clearRequires` — `TaskEditor clearRequires()`

## clearSubmit（1 个文件）

- [`clearSubmit/TaskEditor.js`](../examples/kubejs/by_method/clearSubmit/TaskEditor.js) — `TaskEditor.clearSubmit` — `TaskEditor clearSubmit()`

## clearTasks（1 个文件）

- [`clearTasks/PageEditor.js`](../examples/kubejs/by_method/clearTasks/PageEditor.js) — `PageEditor.clearTasks` — `PageEditor clearTasks()`

## clearUnlockConditions（1 个文件）

- [`clearUnlockConditions/TaskEditor.js`](../examples/kubejs/by_method/clearUnlockConditions/TaskEditor.js) — `TaskEditor.clearUnlockConditions` — `TaskEditor clearUnlockConditions()`

## complete（1 个文件）

- [`complete/ModonomiconTasks.js`](../examples/kubejs/by_method/complete/ModonomiconTasks.js) — `ModonomiconTasks.complete` — `boolean complete(ServerPlayer player, String taskId)` / `boolean complete(ServerPlayer player, String taskId, boolean grantRewards)`

## defineBook（1 个文件）

- [`defineBook/ModonomiconBooks.js`](../examples/kubejs/by_method/defineBook/ModonomiconBooks.js) — `ModonomiconBooks.defineBook` — `void defineBook(String bookIdRaw, Consumer<BookEditor> editor)`

## editPage（1 个文件）

- [`editPage/EntryEditor.js`](../examples/kubejs/by_method/editPage/EntryEditor.js) — `EntryEditor.editPage` — `EntryEditor editPage(int index, Consumer<PageEditor> config)`

## editTask（1 个文件）

- [`editTask/PageEditor.js`](../examples/kubejs/by_method/editTask/PageEditor.js) — `PageEditor.editTask` — `PageEditor editTask(int index, Consumer<TaskEditor> config)`

## evaluate（1 个文件）

- [`evaluate/ModonomiconTasks.js`](../examples/kubejs/by_method/evaluate/ModonomiconTasks.js) — `ModonomiconTasks.evaluate` — `void evaluate(ServerPlayer player)`

## getAnchor（1 个文件）

- [`getAnchor/PageEditor.js`](../examples/kubejs/by_method/getAnchor/PageEditor.js) — `PageEditor.getAnchor` — `String getAnchor()`

## getBook（1 个文件）

- [`getBook/ModonomiconBooks.js`](../examples/kubejs/by_method/getBook/ModonomiconBooks.js) — `ModonomiconBooks.getBook` — `BookView getBook(String bookId)`

## getBookId（1 个文件）

- [`getBookId/ConditionContext.js`](../examples/kubejs/by_method/getBookId/ConditionContext.js) — `ConditionContext.getBookId` — `String getBookId()`

## getBooks（1 个文件）

- [`getBooks/ModonomiconBooks.js`](../examples/kubejs/by_method/getBooks/ModonomiconBooks.js) — `ModonomiconBooks.getBooks` — `List<BookView> getBooks()`

## getCategories（1 个文件）

- [`getCategories/ModonomiconBooks.js`](../examples/kubejs/by_method/getCategories/ModonomiconBooks.js) — `ModonomiconBooks.getCategories` — `List<CategoryView> getCategories(String bookId)`

## getCategory（1 个文件）

- [`getCategory/ModonomiconBooks.js`](../examples/kubejs/by_method/getCategory/ModonomiconBooks.js) — `ModonomiconBooks.getCategory` — `CategoryView getCategory(String bookId, String categoryId)`

## getCategoryId（2 个文件）

- [`getCategoryId/ConditionContext.js`](../examples/kubejs/by_method/getCategoryId/ConditionContext.js) — `ConditionContext.getCategoryId` — `String getCategoryId()`
- [`getCategoryId/EntryView.js`](../examples/kubejs/by_method/getCategoryId/EntryView.js) — `EntryView.getCategoryId` — `String getCategoryId()`

## getCategoryIds（1 个文件）

- [`getCategoryIds/BookView.js`](../examples/kubejs/by_method/getCategoryIds/BookView.js) — `BookView.getCategoryIds` — `List<String> getCategoryIds()`

## getCompletionType（1 个文件）

- [`getCompletionType/TaskView.js`](../examples/kubejs/by_method/getCompletionType/TaskView.js) — `TaskView.getCompletionType` — `String getCompletionType()`

## getCompletionValue（1 个文件）

- [`getCompletionValue/TaskView.js`](../examples/kubejs/by_method/getCompletionValue/TaskView.js) — `TaskView.getCompletionValue` — `String getCompletionValue()`

## getCondition（4 个文件）

- [`getCondition/CategoryEditor.js`](../examples/kubejs/by_method/getCondition/CategoryEditor.js) — `CategoryEditor.getCondition` — `BookCondition getCondition()`
- [`getCondition/EntryEditor.js`](../examples/kubejs/by_method/getCondition/EntryEditor.js) — `EntryEditor.getCondition` — `BookCondition getCondition()`
- [`getCondition/PageEditor.js`](../examples/kubejs/by_method/getCondition/PageEditor.js) — `PageEditor.getCondition` — `BookCondition getCondition()`
- [`getCondition/BaseEditor.js`](../examples/kubejs/by_method/getCondition/BaseEditor.js) — `BaseEditor.getCondition` — `abstract BookCondition getCondition()`

## getConditions（1 个文件）

- [`getConditions/ModonomiconTasks.js`](../examples/kubejs/by_method/getConditions/ModonomiconTasks.js) — `ModonomiconTasks.getConditions` — `List<String> getConditions()`

## getContextId（1 个文件）

- [`getContextId/BaseEditor.js`](../examples/kubejs/by_method/getContextId/BaseEditor.js) — `BaseEditor.getContextId` — `String getContextId()`

## getDescription（3 个文件）

- [`getDescription/TaskEditor.js`](../examples/kubejs/by_method/getDescription/TaskEditor.js) — `TaskEditor.getDescription` — `String getDescription()`
- [`getDescription/TaskView.js`](../examples/kubejs/by_method/getDescription/TaskView.js) — `TaskView.getDescription` — `String getDescription()`
- [`getDescription/EntryView.js`](../examples/kubejs/by_method/getDescription/EntryView.js) — `EntryView.getDescription` — `String getDescription()`

## getEntries（1 个文件）

- [`getEntries/ModonomiconBooks.js`](../examples/kubejs/by_method/getEntries/ModonomiconBooks.js) — `ModonomiconBooks.getEntries` — `List<EntryView> getEntries(String bookId, @Nullable String categoryId)`

## getEntry（1 个文件）

- [`getEntry/ModonomiconBooks.js`](../examples/kubejs/by_method/getEntry/ModonomiconBooks.js) — `ModonomiconBooks.getEntry` — `EntryView getEntry(String bookId, String entryId)`

## getEntryId（1 个文件）

- [`getEntryId/ConditionContext.js`](../examples/kubejs/by_method/getEntryId/ConditionContext.js) — `ConditionContext.getEntryId` — `String getEntryId()`

## getEntryIds（1 个文件）

- [`getEntryIds/CategoryView.js`](../examples/kubejs/by_method/getEntryIds/CategoryView.js) — `CategoryView.getEntryIds` — `List<String> getEntryIds()`

## getIconItem（1 个文件）

- [`getIconItem/TaskView.js`](../examples/kubejs/by_method/getIconItem/TaskView.js) — `TaskView.getIconItem` — `String getIconItem()`

## getId（8 个文件）

- [`getId/TaskEditor.js`](../examples/kubejs/by_method/getId/TaskEditor.js) — `TaskEditor.getId` — `String getId()`
- [`getId/TaskView.js`](../examples/kubejs/by_method/getId/TaskView.js) — `TaskView.getId` — `String getId()`
- [`getId/BookEditor.js`](../examples/kubejs/by_method/getId/BookEditor.js) — `BookEditor.getId` — `String getId()`
- [`getId/CategoryEditor.js`](../examples/kubejs/by_method/getId/CategoryEditor.js) — `CategoryEditor.getId` — `String getId()`
- [`getId/EntryEditor.js`](../examples/kubejs/by_method/getId/EntryEditor.js) — `EntryEditor.getId` — `String getId()`
- [`getId/BookView.js`](../examples/kubejs/by_method/getId/BookView.js) — `BookView.getId` — `String getId()`
- [`getId/CategoryView.js`](../examples/kubejs/by_method/getId/CategoryView.js) — `CategoryView.getId` — `String getId()`
- [`getId/EntryView.js`](../examples/kubejs/by_method/getId/EntryView.js) — `EntryView.getId` — `String getId()`

## getName（5 个文件）

- [`getName/CategoryEditor.js`](../examples/kubejs/by_method/getName/CategoryEditor.js) — `CategoryEditor.getName` — `String getName()`
- [`getName/EntryEditor.js`](../examples/kubejs/by_method/getName/EntryEditor.js) — `EntryEditor.getName` — `String getName()`
- [`getName/BookView.js`](../examples/kubejs/by_method/getName/BookView.js) — `BookView.getName` — `String getName()`
- [`getName/CategoryView.js`](../examples/kubejs/by_method/getName/CategoryView.js) — `CategoryView.getName` — `String getName()`
- [`getName/EntryView.js`](../examples/kubejs/by_method/getName/EntryView.js) — `EntryView.getName` — `String getName()`

## getPageCount（1 个文件）

- [`getPageCount/EntryEditor.js`](../examples/kubejs/by_method/getPageCount/EntryEditor.js) — `EntryEditor.getPageCount` — `int getPageCount()`

## getPageNumber（1 个文件）

- [`getPageNumber/ConditionContext.js`](../examples/kubejs/by_method/getPageNumber/ConditionContext.js) — `ConditionContext.getPageNumber` — `int getPageNumber()`

## getPageTypes（2 个文件）

- [`getPageTypes/EntryEditor.js`](../examples/kubejs/by_method/getPageTypes/EntryEditor.js) — `EntryEditor.getPageTypes` — `List<String> getPageTypes()`
- [`getPageTypes/EntryView.js`](../examples/kubejs/by_method/getPageTypes/EntryView.js) — `EntryView.getPageTypes` — `List<String> getPageTypes()`

## getProgress（1 个文件）

- [`getProgress/ModonomiconTasks.js`](../examples/kubejs/by_method/getProgress/ModonomiconTasks.js) — `ModonomiconTasks.getProgress` — `int getProgress(ServerPlayer player, String taskId)`

## getRequires（2 个文件）

- [`getRequires/TaskEditor.js`](../examples/kubejs/by_method/getRequires/TaskEditor.js) — `TaskEditor.getRequires` — `List<String> getRequires()`
- [`getRequires/TaskView.js`](../examples/kubejs/by_method/getRequires/TaskView.js) — `TaskView.getRequires` — `List<String> getRequires()`

## getRewardCommand（2 个文件）

- [`getRewardCommand/TaskEditor.js`](../examples/kubejs/by_method/getRewardCommand/TaskEditor.js) — `TaskEditor.getRewardCommand` — `String getRewardCommand()`
- [`getRewardCommand/TaskView.js`](../examples/kubejs/by_method/getRewardCommand/TaskView.js) — `TaskView.getRewardCommand` — `String getRewardCommand()`

## getRewardItems（1 个文件）

- [`getRewardItems/TaskView.js`](../examples/kubejs/by_method/getRewardItems/TaskView.js) — `TaskView.getRewardItems` — `List<String> getRewardItems()`

## getRewardXp（2 个文件）

- [`getRewardXp/TaskEditor.js`](../examples/kubejs/by_method/getRewardXp/TaskEditor.js) — `TaskEditor.getRewardXp` — `int getRewardXp()`
- [`getRewardXp/TaskView.js`](../examples/kubejs/by_method/getRewardXp/TaskView.js) — `TaskView.getRewardXp` — `int getRewardXp()`

## getSortNumber（2 个文件）

- [`getSortNumber/CategoryView.js`](../examples/kubejs/by_method/getSortNumber/CategoryView.js) — `CategoryView.getSortNumber` — `int getSortNumber()`
- [`getSortNumber/EntryView.js`](../examples/kubejs/by_method/getSortNumber/EntryView.js) — `EntryView.getSortNumber` — `int getSortNumber()`

## getSubmitCount（2 个文件）

- [`getSubmitCount/TaskEditor.js`](../examples/kubejs/by_method/getSubmitCount/TaskEditor.js) — `TaskEditor.getSubmitCount` — `int getSubmitCount()`
- [`getSubmitCount/TaskView.js`](../examples/kubejs/by_method/getSubmitCount/TaskView.js) — `TaskView.getSubmitCount` — `int getSubmitCount()`

## getSubmitMode（1 个文件）

- [`getSubmitMode/TaskView.js`](../examples/kubejs/by_method/getSubmitMode/TaskView.js) — `TaskView.getSubmitMode` — `String getSubmitMode()`

## getSubmitValue（1 个文件）

- [`getSubmitValue/TaskView.js`](../examples/kubejs/by_method/getSubmitValue/TaskView.js) — `TaskView.getSubmitValue` — `String getSubmitValue()`

## getTask（1 个文件）

- [`getTask/ModonomiconTasks.js`](../examples/kubejs/by_method/getTask/ModonomiconTasks.js) — `ModonomiconTasks.getTask` — `TaskView getTask(String taskId)`

## getTaskCount（2 个文件）

- [`getTaskCount/ModonomiconTasks.js`](../examples/kubejs/by_method/getTaskCount/ModonomiconTasks.js) — `ModonomiconTasks.getTaskCount` — `int getTaskCount()`
- [`getTaskCount/PageEditor.js`](../examples/kubejs/by_method/getTaskCount/PageEditor.js) — `PageEditor.getTaskCount` — `int getTaskCount()`

## getTasks（1 个文件）

- [`getTasks/ModonomiconTasks.js`](../examples/kubejs/by_method/getTasks/ModonomiconTasks.js) — `ModonomiconTasks.getTasks` — `List<TaskView> getTasks()`

## getTitle（2 个文件）

- [`getTitle/TaskEditor.js`](../examples/kubejs/by_method/getTitle/TaskEditor.js) — `TaskEditor.getTitle` — `String getTitle()`
- [`getTitle/TaskView.js`](../examples/kubejs/by_method/getTitle/TaskView.js) — `TaskView.getTitle` — `String getTitle()`

## getTooltip（1 个文件）

- [`getTooltip/BookView.js`](../examples/kubejs/by_method/getTooltip/BookView.js) — `BookView.getTooltip` — `String getTooltip()`

## getType（2 个文件）

- [`getType/ConditionContext.js`](../examples/kubejs/by_method/getType/ConditionContext.js) — `ConditionContext.getType` — `String getType()`
- [`getType/PageEditor.js`](../examples/kubejs/by_method/getType/PageEditor.js) — `PageEditor.getType` — `String getType()`

## getUnlockConditions（2 个文件）

- [`getUnlockConditions/TaskEditor.js`](../examples/kubejs/by_method/getUnlockConditions/TaskEditor.js) — `TaskEditor.getUnlockConditions` — `List<String> getUnlockConditions()`
- [`getUnlockConditions/TaskView.js`](../examples/kubejs/by_method/getUnlockConditions/TaskView.js) — `TaskView.getUnlockConditions` — `List<String> getUnlockConditions()`

## getX（1 个文件）

- [`getX/EntryView.js`](../examples/kubejs/by_method/getX/EntryView.js) — `EntryView.getX` — `int getX()`

## getY（1 个文件）

- [`getY/EntryView.js`](../examples/kubejs/by_method/getY/EntryView.js) — `EntryView.getY` — `int getY()`

## hasCondition（1 个文件）

- [`hasCondition/ModonomiconTasks.js`](../examples/kubejs/by_method/hasCondition/ModonomiconTasks.js) — `ModonomiconTasks.hasCondition` — `boolean hasCondition(String conditionId)`

## hasPage（1 个文件）

- [`hasPage/ConditionContext.js`](../examples/kubejs/by_method/hasPage/ConditionContext.js) — `ConditionContext.hasPage` — `boolean hasPage()`

## hasSubmit（2 个文件）

- [`hasSubmit/TaskEditor.js`](../examples/kubejs/by_method/hasSubmit/TaskEditor.js) — `TaskEditor.hasSubmit` — `boolean hasSubmit()`
- [`hasSubmit/TaskView.js`](../examples/kubejs/by_method/hasSubmit/TaskView.js) — `TaskView.hasSubmit` — `boolean hasSubmit()`

## hasTask（1 个文件）

- [`hasTask/ModonomiconTasks.js`](../examples/kubejs/by_method/hasTask/ModonomiconTasks.js) — `ModonomiconTasks.hasTask` — `boolean hasTask(String taskId)`

## insertPage（1 个文件）

- [`insertPage/EntryEditor.js`](../examples/kubejs/by_method/insertPage/EntryEditor.js) — `EntryEditor.insertPage` — `EntryEditor insertPage(int index, String pageJson)`

## isAvailable（1 个文件）

- [`isAvailable/ModonomiconTasks.js`](../examples/kubejs/by_method/isAvailable/ModonomiconTasks.js) — `ModonomiconTasks.isAvailable` — `boolean isAvailable(ServerPlayer player, String taskId)`

## isCompleted（1 个文件）

- [`isCompleted/ModonomiconTasks.js`](../examples/kubejs/by_method/isCompleted/ModonomiconTasks.js) — `ModonomiconTasks.isCompleted` — `boolean isCompleted(ServerPlayer player, String taskId)`

## isDirty（1 个文件）

- [`isDirty/TaskEditor.js`](../examples/kubejs/by_method/isDirty/TaskEditor.js) — `TaskEditor.isDirty` — `boolean isDirty()`

## isHideWhenLocked（2 个文件）

- [`isHideWhenLocked/TaskEditor.js`](../examples/kubejs/by_method/isHideWhenLocked/TaskEditor.js) — `TaskEditor.isHideWhenLocked` — `boolean isHideWhenLocked()`
- [`isHideWhenLocked/TaskView.js`](../examples/kubejs/by_method/isHideWhenLocked/TaskView.js) — `TaskView.isHideWhenLocked` — `boolean isHideWhenLocked()`

## isManualCompletion（1 个文件）

- [`isManualCompletion/TaskView.js`](../examples/kubejs/by_method/isManualCompletion/TaskView.js) — `TaskView.isManualCompletion` — `boolean isManualCompletion()`

## isSubmitConsume（2 个文件）

- [`isSubmitConsume/TaskEditor.js`](../examples/kubejs/by_method/isSubmitConsume/TaskEditor.js) — `TaskEditor.isSubmitConsume` — `boolean isSubmitConsume()`
- [`isSubmitConsume/TaskView.js`](../examples/kubejs/by_method/isSubmitConsume/TaskView.js) — `TaskView.isSubmitConsume` — `boolean isSubmitConsume()`

## modifyBook（1 个文件）

- [`modifyBook/ModonomiconBooks.js`](../examples/kubejs/by_method/modifyBook/ModonomiconBooks.js) — `ModonomiconBooks.modifyBook` — `void modifyBook(String bookIdRaw, Consumer<BookEditor> editor)`

## modifyCategory（1 个文件）

- [`modifyCategory/ModonomiconBooks.js`](../examples/kubejs/by_method/modifyCategory/ModonomiconBooks.js) — `ModonomiconBooks.modifyCategory` — `void modifyCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)`

## modifyEntry（1 个文件）

- [`modifyEntry/ModonomiconBooks.js`](../examples/kubejs/by_method/modifyEntry/ModonomiconBooks.js) — `ModonomiconBooks.modifyEntry` — `void modifyEntry(String bookIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)`

## modifyTask（1 个文件）

- [`modifyTask/ModonomiconTasks.js`](../examples/kubejs/by_method/modifyTask/ModonomiconTasks.js) — `ModonomiconTasks.modifyTask` — `boolean modifyTask(String taskId, Consumer<TaskEditor> modifier)`

## refresh（1 个文件）

- [`refresh/ModonomiconTasks.js`](../examples/kubejs/by_method/refresh/ModonomiconTasks.js) — `ModonomiconTasks.refresh` — `void refresh(ServerPlayer player)`

## refreshAll（1 个文件）

- [`refreshAll/ModonomiconTasks.js`](../examples/kubejs/by_method/refreshAll/ModonomiconTasks.js) — `ModonomiconTasks.refreshAll` — `void refreshAll()`

## registerCondition（1 个文件）

- [`registerCondition/ModonomiconTasks.js`](../examples/kubejs/by_method/registerCondition/ModonomiconTasks.js) — `ModonomiconTasks.registerCondition` — `boolean registerCondition(String conditionId, Predicate<ServerPlayer> predicate)` / `boolean registerCondition(String conditionId, String tooltip, BiPredicate<ServerPlayer, ConditionContext> predicate)`

## removeBook（1 个文件）

- [`removeBook/ModonomiconBooks.js`](../examples/kubejs/by_method/removeBook/ModonomiconBooks.js) — `ModonomiconBooks.removeBook` — `void removeBook(String bookIdRaw)`

## removeCategory（1 个文件）

- [`removeCategory/ModonomiconBooks.js`](../examples/kubejs/by_method/removeCategory/ModonomiconBooks.js) — `ModonomiconBooks.removeCategory` — `void removeCategory(String bookIdRaw, String categoryIdRaw)`

## removeEntry（1 个文件）

- [`removeEntry/ModonomiconBooks.js`](../examples/kubejs/by_method/removeEntry/ModonomiconBooks.js) — `ModonomiconBooks.removeEntry` — `void removeEntry(String bookIdRaw, String entryIdRaw)`

## removePage（1 个文件）

- [`removePage/EntryEditor.js`](../examples/kubejs/by_method/removePage/EntryEditor.js) — `EntryEditor.removePage` — `EntryEditor removePage(int index)`

## removeProgress（1 个文件）

- [`removeProgress/ModonomiconTasks.js`](../examples/kubejs/by_method/removeProgress/ModonomiconTasks.js) — `ModonomiconTasks.removeProgress` — `boolean removeProgress(ServerPlayer player, String taskId, int delta)` / `boolean removeProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards)`

## removeTask（1 个文件）

- [`removeTask/PageEditor.js`](../examples/kubejs/by_method/removeTask/PageEditor.js) — `PageEditor.removeTask` — `PageEditor removeTask(int index)`

## reset（1 个文件）

- [`reset/ModonomiconTasks.js`](../examples/kubejs/by_method/reset/ModonomiconTasks.js) — `ModonomiconTasks.reset` — `boolean reset(ServerPlayer player, String taskId)`

## setAllowOpenBooksWithInvalidLinks（1 个文件）

- [`setAllowOpenBooksWithInvalidLinks/BookEditor.js`](../examples/kubejs/by_method/setAllowOpenBooksWithInvalidLinks/BookEditor.js) — `BookEditor.setAllowOpenBooksWithInvalidLinks` — `BookEditor setAllowOpenBooksWithInvalidLinks(boolean value)`

## setAnchor（1 个文件）

- [`setAnchor/PageEditor.js`](../examples/kubejs/by_method/setAnchor/PageEditor.js) — `PageEditor.setAnchor` — `PageEditor setAnchor(String anchor)`

## setAutoAddReadConditions（1 个文件）

- [`setAutoAddReadConditions/BookEditor.js`](../examples/kubejs/by_method/setAutoAddReadConditions/BookEditor.js) — `BookEditor.setAutoAddReadConditions` — `BookEditor setAutoAddReadConditions(boolean value)`

## setBackground（1 个文件）

- [`setBackground/CategoryEditor.js`](../examples/kubejs/by_method/setBackground/CategoryEditor.js) — `CategoryEditor.setBackground` — `CategoryEditor setBackground(String texture)`

## setBackgroundIndices（1 个文件）

- [`setBackgroundIndices/EntryEditor.js`](../examples/kubejs/by_method/setBackgroundIndices/EntryEditor.js) — `EntryEditor.setBackgroundIndices` — `EntryEditor setBackgroundIndices(int u, int v)`

## setBackgroundSize（1 个文件）

- [`setBackgroundSize/CategoryEditor.js`](../examples/kubejs/by_method/setBackgroundSize/CategoryEditor.js) — `CategoryEditor.setBackgroundSize` — `CategoryEditor setBackgroundSize(int width, int height)`

## setBackgroundTextureZoomMultiplier（1 个文件）

- [`setBackgroundTextureZoomMultiplier/CategoryEditor.js`](../examples/kubejs/by_method/setBackgroundTextureZoomMultiplier/CategoryEditor.js) — `CategoryEditor.setBackgroundTextureZoomMultiplier` — `CategoryEditor setBackgroundTextureZoomMultiplier(float multiplier)`

## setBookContentTexture（1 个文件）

- [`setBookContentTexture/BookEditor.js`](../examples/kubejs/by_method/setBookContentTexture/BookEditor.js) — `BookEditor.setBookContentTexture` — `BookEditor setBookContentTexture(String texture)`

## setBookOverviewTexture（1 个文件）

- [`setBookOverviewTexture/BookEditor.js`](../examples/kubejs/by_method/setBookOverviewTexture/BookEditor.js) — `BookEditor.setBookOverviewTexture` — `BookEditor setBookOverviewTexture(String texture)`

## setBorder（1 个文件）

- [`setBorder/PageEditor.js`](../examples/kubejs/by_method/setBorder/PageEditor.js) — `PageEditor.setBorder` — `PageEditor setBorder(boolean border)`

## setCategoryButtonIconScale（1 个文件）

- [`setCategoryButtonIconScale/BookEditor.js`](../examples/kubejs/by_method/setCategoryButtonIconScale/BookEditor.js) — `BookEditor.setCategoryButtonIconScale` — `BookEditor setCategoryButtonIconScale(float scale)`

## setCompleteWhenAdvancement（1 个文件）

- [`setCompleteWhenAdvancement/TaskEditor.js`](../examples/kubejs/by_method/setCompleteWhenAdvancement/TaskEditor.js) — `TaskEditor.setCompleteWhenAdvancement` — `TaskEditor setCompleteWhenAdvancement(String advancementId)`

## setCompleteWhenClick（1 个文件）

- [`setCompleteWhenClick/TaskEditor.js`](../examples/kubejs/by_method/setCompleteWhenClick/TaskEditor.js) — `TaskEditor.setCompleteWhenClick` — `TaskEditor setCompleteWhenClick()`

## setCompleteWhenCondition（1 个文件）

- [`setCompleteWhenCondition/TaskEditor.js`](../examples/kubejs/by_method/setCompleteWhenCondition/TaskEditor.js) — `TaskEditor.setCompleteWhenCondition` — `TaskEditor setCompleteWhenCondition(String conditionId)`

## setCompleteWhenTask（1 个文件）

- [`setCompleteWhenTask/TaskEditor.js`](../examples/kubejs/by_method/setCompleteWhenTask/TaskEditor.js) — `TaskEditor.setCompleteWhenTask` — `TaskEditor setCompleteWhenTask(String taskId)`

## setCompleteWhenTasks（1 个文件）

- [`setCompleteWhenTasks/TaskEditor.js`](../examples/kubejs/by_method/setCompleteWhenTasks/TaskEditor.js) — `TaskEditor.setCompleteWhenTasks` — `TaskEditor setCompleteWhenTasks(List<String> taskIds, boolean requireAll)`

## setConditionAdvancement（1 个文件）

- [`setConditionAdvancement/BaseEditor.js`](../examples/kubejs/by_method/setConditionAdvancement/BaseEditor.js) — `BaseEditor.setConditionAdvancement` — `BaseEditor setConditionAdvancement(String advancementId)`

## setConditionAllTasksCompleted（1 个文件）

- [`setConditionAllTasksCompleted/BaseEditor.js`](../examples/kubejs/by_method/setConditionAllTasksCompleted/BaseEditor.js) — `BaseEditor.setConditionAllTasksCompleted` — `BaseEditor setConditionAllTasksCompleted(List<String> taskIds)`

## setConditionAnyTasksCompleted（1 个文件）

- [`setConditionAnyTasksCompleted/BaseEditor.js`](../examples/kubejs/by_method/setConditionAnyTasksCompleted/BaseEditor.js) — `BaseEditor.setConditionAnyTasksCompleted` — `BaseEditor setConditionAnyTasksCompleted(List<String> taskIds)`

## setConditionEntryRead（1 个文件）

- [`setConditionEntryRead/BaseEditor.js`](../examples/kubejs/by_method/setConditionEntryRead/BaseEditor.js) — `BaseEditor.setConditionEntryRead` — `BaseEditor setConditionEntryRead(String entryId)`

## setConditionEntryUnlocked（1 个文件）

- [`setConditionEntryUnlocked/BaseEditor.js`](../examples/kubejs/by_method/setConditionEntryUnlocked/BaseEditor.js) — `BaseEditor.setConditionEntryUnlocked` — `BaseEditor setConditionEntryUnlocked(String entryId)`

## setConditionJson（1 个文件）

- [`setConditionJson/BaseEditor.js`](../examples/kubejs/by_method/setConditionJson/BaseEditor.js) — `BaseEditor.setConditionJson` — `BaseEditor setConditionJson(String conditionJson)`

## setConditionKjs（1 个文件）

- [`setConditionKjs/BaseEditor.js`](../examples/kubejs/by_method/setConditionKjs/BaseEditor.js) — `BaseEditor.setConditionKjs` — `BaseEditor setConditionKjs(String conditionId)`

## setConditionModLoaded（1 个文件）

- [`setConditionModLoaded/BaseEditor.js`](../examples/kubejs/by_method/setConditionModLoaded/BaseEditor.js) — `BaseEditor.setConditionModLoaded` — `BaseEditor setConditionModLoaded(String modId)`

## setConditionTaskCompleted（1 个文件）

- [`setConditionTaskCompleted/BaseEditor.js`](../examples/kubejs/by_method/setConditionTaskCompleted/BaseEditor.js) — `BaseEditor.setConditionTaskCompleted` — `BaseEditor setConditionTaskCompleted(String taskId)`

## setConditionTrue（1 个文件）

- [`setConditionTrue/BaseEditor.js`](../examples/kubejs/by_method/setConditionTrue/BaseEditor.js) — `BaseEditor.setConditionTrue` — `BaseEditor setConditionTrue()`

## setCraftingTexture（1 个文件）

- [`setCraftingTexture/BookEditor.js`](../examples/kubejs/by_method/setCraftingTexture/BookEditor.js) — `BookEditor.setCraftingTexture` — `BookEditor setCraftingTexture(String texture)`

## setCreativeTab（1 个文件）

- [`setCreativeTab/BookEditor.js`](../examples/kubejs/by_method/setCreativeTab/BookEditor.js) — `BookEditor.setCreativeTab` — `BookEditor setCreativeTab(String creativeTab)`

## setCustomBookItem（1 个文件）

- [`setCustomBookItem/BookEditor.js`](../examples/kubejs/by_method/setCustomBookItem/BookEditor.js) — `BookEditor.setCustomBookItem` — `BookEditor setCustomBookItem(String itemId)`

## setDefaultTextColor（1 个文件）

- [`setDefaultTextColor/BookEditor.js`](../examples/kubejs/by_method/setDefaultTextColor/BookEditor.js) — `BookEditor.setDefaultTextColor` — `BookEditor setDefaultTextColor(int argb)`

## setDefaultTitleColor（1 个文件）

- [`setDefaultTitleColor/BookEditor.js`](../examples/kubejs/by_method/setDefaultTitleColor/BookEditor.js) — `BookEditor.setDefaultTitleColor` — `BookEditor setDefaultTitleColor(int argb)`

## setDescription（4 个文件）

- [`setDescription/TaskEditor.js`](../examples/kubejs/by_method/setDescription/TaskEditor.js) — `TaskEditor.setDescription` — `TaskEditor setDescription(String text)`
- [`setDescription/BookEditor.js`](../examples/kubejs/by_method/setDescription/BookEditor.js) — `BookEditor.setDescription` — `BookEditor setDescription(String description)`
- [`setDescription/CategoryEditor.js`](../examples/kubejs/by_method/setDescription/CategoryEditor.js) — `CategoryEditor.setDescription` — `CategoryEditor setDescription(String description)`
- [`setDescription/EntryEditor.js`](../examples/kubejs/by_method/setDescription/EntryEditor.js) — `EntryEditor.setDescription` — `EntryEditor setDescription(String description)`

## setDescriptionComponent（1 个文件）

- [`setDescriptionComponent/TaskEditor.js`](../examples/kubejs/by_method/setDescriptionComponent/TaskEditor.js) — `TaskEditor.setDescriptionComponent` — `TaskEditor setDescriptionComponent(Component text)`

## setDisplayMode（2 个文件）

- [`setDisplayMode/BookEditor.js`](../examples/kubejs/by_method/setDisplayMode/BookEditor.js) — `BookEditor.setDisplayMode` — `BookEditor setDisplayMode(String mode)`
- [`setDisplayMode/CategoryEditor.js`](../examples/kubejs/by_method/setDisplayMode/CategoryEditor.js) — `CategoryEditor.setDisplayMode` — `CategoryEditor setDisplayMode(String mode)`

## setEditorId（1 个文件）

- [`setEditorId/PageEditor.js`](../examples/kubejs/by_method/setEditorId/PageEditor.js) — `PageEditor.setEditorId` — `PageEditor setEditorId(String editorId)`

## setEntryTextures（1 个文件）

- [`setEntryTextures/CategoryEditor.js`](../examples/kubejs/by_method/setEntryTextures/CategoryEditor.js) — `CategoryEditor.setEntryTextures` — `CategoryEditor setEntryTextures(String texture)`

## setEntryToOpen（1 个文件）

- [`setEntryToOpen/CategoryEditor.js`](../examples/kubejs/by_method/setEntryToOpen/CategoryEditor.js) — `CategoryEditor.setEntryToOpen` — `CategoryEditor setEntryToOpen(String entryId)`

## setFont（1 个文件）

- [`setFont/BookEditor.js`](../examples/kubejs/by_method/setFont/BookEditor.js) — `BookEditor.setFont` — `BookEditor setFont(String fontId)`

## setFrameTexture（1 个文件）

- [`setFrameTexture/BookEditor.js`](../examples/kubejs/by_method/setFrameTexture/BookEditor.js) — `BookEditor.setFrameTexture` — `BookEditor setFrameTexture(String texture)`

## setGenerateBookItem（1 个文件）

- [`setGenerateBookItem/BookEditor.js`](../examples/kubejs/by_method/setGenerateBookItem/BookEditor.js) — `BookEditor.setGenerateBookItem` — `BookEditor setGenerateBookItem(boolean generate)`

## setHideWhenLocked（1 个文件）

- [`setHideWhenLocked/TaskEditor.js`](../examples/kubejs/by_method/setHideWhenLocked/TaskEditor.js) — `TaskEditor.setHideWhenLocked` — `TaskEditor setHideWhenLocked(boolean hideWhenLocked)`

## setHideWhileLocked（1 个文件）

- [`setHideWhileLocked/EntryEditor.js`](../examples/kubejs/by_method/setHideWhileLocked/EntryEditor.js) — `EntryEditor.setHideWhileLocked` — `EntryEditor setHideWhileLocked(boolean value)`

## setIcon（1 个文件）

- [`setIcon/TaskEditor.js`](../examples/kubejs/by_method/setIcon/TaskEditor.js) — `TaskEditor.setIcon` — `TaskEditor setIcon(String itemId)`

## setIconItem（2 个文件）

- [`setIconItem/CategoryEditor.js`](../examples/kubejs/by_method/setIconItem/CategoryEditor.js) — `CategoryEditor.setIconItem` — `CategoryEditor setIconItem(String itemId)`
- [`setIconItem/EntryEditor.js`](../examples/kubejs/by_method/setIconItem/EntryEditor.js) — `EntryEditor.setIconItem` — `EntryEditor setIconItem(String itemId)`

## setIconStack（1 个文件）

- [`setIconStack/TaskEditor.js`](../examples/kubejs/by_method/setIconStack/TaskEditor.js) — `TaskEditor.setIconStack` — `TaskEditor setIconStack(ItemStack stack)`

## setIconTexture（2 个文件）

- [`setIconTexture/CategoryEditor.js`](../examples/kubejs/by_method/setIconTexture/CategoryEditor.js) — `CategoryEditor.setIconTexture` — `CategoryEditor setIconTexture(String texture, int width, int height)`
- [`setIconTexture/EntryEditor.js`](../examples/kubejs/by_method/setIconTexture/EntryEditor.js) — `EntryEditor.setIconTexture` — `EntryEditor setIconTexture(String texture, int width, int height)`

## setImages（1 个文件）

- [`setImages/PageEditor.js`](../examples/kubejs/by_method/setImages/PageEditor.js) — `PageEditor.setImages` — `PageEditor setImages(List<String> imageIds)`

## setMaxScroll（1 个文件）

- [`setMaxScroll/CategoryEditor.js`](../examples/kubejs/by_method/setMaxScroll/CategoryEditor.js) — `CategoryEditor.setMaxScroll` — `CategoryEditor setMaxScroll(int x, int y)`

## setModel（1 个文件）

- [`setModel/BookEditor.js`](../examples/kubejs/by_method/setModel/BookEditor.js) — `BookEditor.setModel` — `BookEditor setModel(String model)`

## setName（3 个文件）

- [`setName/BookEditor.js`](../examples/kubejs/by_method/setName/BookEditor.js) — `BookEditor.setName` — `BookEditor setName(String name)`
- [`setName/CategoryEditor.js`](../examples/kubejs/by_method/setName/CategoryEditor.js) — `CategoryEditor.setName` — `CategoryEditor setName(String name)`
- [`setName/EntryEditor.js`](../examples/kubejs/by_method/setName/EntryEditor.js) — `EntryEditor.setName` — `EntryEditor setName(String name)`

## setOpenEntryToOpenOnlyOnce（1 个文件）

- [`setOpenEntryToOpenOnlyOnce/CategoryEditor.js`](../examples/kubejs/by_method/setOpenEntryToOpenOnlyOnce/CategoryEditor.js) — `CategoryEditor.setOpenEntryToOpenOnlyOnce` — `CategoryEditor setOpenEntryToOpenOnlyOnce(boolean value)`

## setPageDisplayMode（1 个文件）

- [`setPageDisplayMode/BookEditor.js`](../examples/kubejs/by_method/setPageDisplayMode/BookEditor.js) — `BookEditor.setPageDisplayMode` — `BookEditor setPageDisplayMode(String mode)`

## setParent（1 个文件）

- [`setParent/EntryEditor.js`](../examples/kubejs/by_method/setParent/EntryEditor.js) — `EntryEditor.setParent` — `EntryEditor setParent(String parentEntryId)`

## setParents（1 个文件）

- [`setParents/EntryEditor.js`](../examples/kubejs/by_method/setParents/EntryEditor.js) — `EntryEditor.setParents` — `EntryEditor setParents(List<String> parentEntryIds)`

## setPosition（1 个文件）

- [`setPosition/EntryEditor.js`](../examples/kubejs/by_method/setPosition/EntryEditor.js) — `EntryEditor.setPosition` — `EntryEditor setPosition(int x, int y)`

## setProgress（1 个文件）

- [`setProgress/ModonomiconTasks.js`](../examples/kubejs/by_method/setProgress/ModonomiconTasks.js) — `ModonomiconTasks.setProgress` — `boolean setProgress(ServerPlayer player, String taskId, int value)` / `boolean setProgress(ServerPlayer player, String taskId, int value, boolean grantRewards)`

## setRequires（1 个文件）

- [`setRequires/TaskEditor.js`](../examples/kubejs/by_method/setRequires/TaskEditor.js) — `TaskEditor.setRequires` — `TaskEditor setRequires(List<String> taskIds)`

## setRewardCommand（1 个文件）

- [`setRewardCommand/TaskEditor.js`](../examples/kubejs/by_method/setRewardCommand/TaskEditor.js) — `TaskEditor.setRewardCommand` — `TaskEditor setRewardCommand(String command)`

## setRewardItems（1 个文件）

- [`setRewardItems/TaskEditor.js`](../examples/kubejs/by_method/setRewardItems/TaskEditor.js) — `TaskEditor.setRewardItems` — `TaskEditor setRewardItems(List<String> itemIds)`

## setRewardXp（1 个文件）

- [`setRewardXp/TaskEditor.js`](../examples/kubejs/by_method/setRewardXp/TaskEditor.js) — `TaskEditor.setRewardXp` — `TaskEditor setRewardXp(int xp)`

## setShowCategoryButton（1 个文件）

- [`setShowCategoryButton/CategoryEditor.js`](../examples/kubejs/by_method/setShowCategoryButton/CategoryEditor.js) — `CategoryEditor.setShowCategoryButton` — `CategoryEditor setShowCategoryButton(boolean show)`

## setShowTitleSeparator（1 个文件）

- [`setShowTitleSeparator/PageEditor.js`](../examples/kubejs/by_method/setShowTitleSeparator/PageEditor.js) — `PageEditor.setShowTitleSeparator` — `PageEditor setShowTitleSeparator(boolean value)`

## setShowWhenAnyParentUnlocked（1 个文件）

- [`setShowWhenAnyParentUnlocked/EntryEditor.js`](../examples/kubejs/by_method/setShowWhenAnyParentUnlocked/EntryEditor.js) — `EntryEditor.setShowWhenAnyParentUnlocked` — `EntryEditor setShowWhenAnyParentUnlocked(boolean value)`

## setSinglePageTexture（1 个文件）

- [`setSinglePageTexture/BookEditor.js`](../examples/kubejs/by_method/setSinglePageTexture/BookEditor.js) — `BookEditor.setSinglePageTexture` — `BookEditor setSinglePageTexture(String texture)`

## setSortNumber（2 个文件）

- [`setSortNumber/CategoryEditor.js`](../examples/kubejs/by_method/setSortNumber/CategoryEditor.js) — `CategoryEditor.setSortNumber` — `CategoryEditor setSortNumber(int sortNumber)`
- [`setSortNumber/EntryEditor.js`](../examples/kubejs/by_method/setSortNumber/EntryEditor.js) — `EntryEditor.setSortNumber` — `EntryEditor setSortNumber(int sortNumber)`

## setSpotlightItem（1 个文件）

- [`setSpotlightItem/PageEditor.js`](../examples/kubejs/by_method/setSpotlightItem/PageEditor.js) — `PageEditor.setSpotlightItem` — `PageEditor setSpotlightItem(String itemId)`

## setSubmitItem（1 个文件）

- [`setSubmitItem/TaskEditor.js`](../examples/kubejs/by_method/setSubmitItem/TaskEditor.js) — `TaskEditor.setSubmitItem` — `TaskEditor setSubmitItem(String itemId, int count)` / `TaskEditor setSubmitItem(String itemId, int count, boolean consume)`

## setSubmitItems（1 个文件）

- [`setSubmitItems/TaskEditor.js`](../examples/kubejs/by_method/setSubmitItems/TaskEditor.js) — `TaskEditor.setSubmitItems` — `TaskEditor setSubmitItems(List<String> itemIds, int count, boolean consume)`

## setSubmitStack（1 个文件）

- [`setSubmitStack/TaskEditor.js`](../examples/kubejs/by_method/setSubmitStack/TaskEditor.js) — `TaskEditor.setSubmitStack` — `TaskEditor setSubmitStack(ItemStack stack, int count)` / `TaskEditor setSubmitStack(ItemStack stack, int count, boolean consume)`

## setSubmitTag（1 个文件）

- [`setSubmitTag/TaskEditor.js`](../examples/kubejs/by_method/setSubmitTag/TaskEditor.js) — `TaskEditor.setSubmitTag` — `TaskEditor setSubmitTag(String tagId, int count)` / `TaskEditor setSubmitTag(String tagId, int count, boolean consume)`

## setText（1 个文件）

- [`setText/PageEditor.js`](../examples/kubejs/by_method/setText/PageEditor.js) — `PageEditor.setText` — `PageEditor setText(String text)`

## setTextOffsetHeight（1 个文件）

- [`setTextOffsetHeight/BookEditor.js`](../examples/kubejs/by_method/setTextOffsetHeight/BookEditor.js) — `BookEditor.setTextOffsetHeight` — `BookEditor setTextOffsetHeight(int height)`

## setTextOffsetWidth（1 个文件）

- [`setTextOffsetWidth/BookEditor.js`](../examples/kubejs/by_method/setTextOffsetWidth/BookEditor.js) — `BookEditor.setTextOffsetWidth` — `BookEditor setTextOffsetWidth(int width)`

## setTextOffsetX（1 个文件）

- [`setTextOffsetX/BookEditor.js`](../examples/kubejs/by_method/setTextOffsetX/BookEditor.js) — `BookEditor.setTextOffsetX` — `BookEditor setTextOffsetX(int x)`

## setTextOffsetY（1 个文件）

- [`setTextOffsetY/BookEditor.js`](../examples/kubejs/by_method/setTextOffsetY/BookEditor.js) — `BookEditor.setTextOffsetY` — `BookEditor setTextOffsetY(int y)`

## setTextOffsets（1 个文件）

- [`setTextOffsets/BookEditor.js`](../examples/kubejs/by_method/setTextOffsets/BookEditor.js) — `BookEditor.setTextOffsets` — `BookEditor setTextOffsets(int x, int y, int width, int height)`

## setTitle（2 个文件）

- [`setTitle/TaskEditor.js`](../examples/kubejs/by_method/setTitle/TaskEditor.js) — `TaskEditor.setTitle` — `TaskEditor setTitle(String text)`
- [`setTitle/PageEditor.js`](../examples/kubejs/by_method/setTitle/PageEditor.js) — `PageEditor.setTitle` — `PageEditor setTitle(String title)`

## setTitleComponent（1 个文件）

- [`setTitleComponent/TaskEditor.js`](../examples/kubejs/by_method/setTitleComponent/TaskEditor.js) — `TaskEditor.setTitleComponent` — `TaskEditor setTitleComponent(Component text)`

## setTooltip（1 个文件）

- [`setTooltip/BookEditor.js`](../examples/kubejs/by_method/setTooltip/BookEditor.js) — `BookEditor.setTooltip` — `BookEditor setTooltip(String tooltip)`

## setTurnPageSound（1 个文件）

- [`setTurnPageSound/BookEditor.js`](../examples/kubejs/by_method/setTurnPageSound/BookEditor.js) — `BookEditor.setTurnPageSound` — `BookEditor setTurnPageSound(String soundId)`

## setUseLegacyRendering（1 个文件）

- [`setUseLegacyRendering/PageEditor.js`](../examples/kubejs/by_method/setUseLegacyRendering/PageEditor.js) — `PageEditor.setUseLegacyRendering` — `PageEditor setUseLegacyRendering(boolean value)`

## setUseMarkdownTitle（1 个文件）

- [`setUseMarkdownTitle/PageEditor.js`](../examples/kubejs/by_method/setUseMarkdownTitle/PageEditor.js) — `PageEditor.setUseMarkdownTitle` — `PageEditor setUseMarkdownTitle(boolean value)`

## setX（1 个文件）

- [`setX/EntryEditor.js`](../examples/kubejs/by_method/setX/EntryEditor.js) — `EntryEditor.setX` — `EntryEditor setX(int x)`

## setY（1 个文件）

- [`setY/EntryEditor.js`](../examples/kubejs/by_method/setY/EntryEditor.js) — `EntryEditor.setY` — `EntryEditor setY(int y)`

## unregisterCondition（1 个文件）

- [`unregisterCondition/ModonomiconTasks.js`](../examples/kubejs/by_method/unregisterCondition/ModonomiconTasks.js) — `ModonomiconTasks.unregisterCondition` — `boolean unregisterCondition(String conditionId)`
