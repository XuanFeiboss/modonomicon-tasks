# KubeJS 全 API 逐方法覆盖清单（按 API 类型分组 / 同类共享示例书）

每个文件只演示一个 API 方法（同名重载集中在同一个文件内全部展示）；同一个 API 类型目录中的示例方法统一指向同一本示例书（或统一查询内置示例书）。

所有示例位于 `examples/kubejs/by_class/`，每个类型目录自带 `00_shared_*.js` 共享书引导文件；使用说明见 `examples/kubejs/README.md`。

共 13 个 API 类型、235 个方法示例文件；每个共享类目录额外包含一个 `00_shared_*.js` 用于定义共享示例书，请连同方法文件一起复制。

## ModonomiconTasks（24 个方法）

- 共享书籍：统一操作内置示例书 `modonomicon_tasks:guide` 中的任务/条件

- [`ModonomiconTasks/addProgress.js`](../examples/kubejs/by_class/ModonomiconTasks/addProgress.js) — `ModonomiconTasks.addProgress` — `boolean addProgress(ServerPlayer player, String taskId, int delta)` / `boolean addProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards)`
- [`ModonomiconTasks/complete.js`](../examples/kubejs/by_class/ModonomiconTasks/complete.js) — `ModonomiconTasks.complete` — `boolean complete(ServerPlayer player, String taskId)` / `boolean complete(ServerPlayer player, String taskId, boolean grantRewards)`
- [`ModonomiconTasks/evaluate.js`](../examples/kubejs/by_class/ModonomiconTasks/evaluate.js) — `ModonomiconTasks.evaluate` — `void evaluate(ServerPlayer player)`
- [`ModonomiconTasks/getConditions.js`](../examples/kubejs/by_class/ModonomiconTasks/getConditions.js) — `ModonomiconTasks.getConditions` — `List<String> getConditions()`
- [`ModonomiconTasks/getSidebarDataIds.js`](../examples/kubejs/by_class/ModonomiconTasks/getSidebarDataIds.js) — `ModonomiconTasks.getSidebarDataIds` — `List<String> getSidebarDataIds()`
- [`ModonomiconTasks/getProgress.js`](../examples/kubejs/by_class/ModonomiconTasks/getProgress.js) — `ModonomiconTasks.getProgress` — `int getProgress(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/getTask.js`](../examples/kubejs/by_class/ModonomiconTasks/getTask.js) — `ModonomiconTasks.getTask` — `TaskView getTask(String taskId)`
- [`ModonomiconTasks/getTaskCount.js`](../examples/kubejs/by_class/ModonomiconTasks/getTaskCount.js) — `ModonomiconTasks.getTaskCount` — `int getTaskCount()`
- [`ModonomiconTasks/getTasks.js`](../examples/kubejs/by_class/ModonomiconTasks/getTasks.js) — `ModonomiconTasks.getTasks` — `List<TaskView> getTasks()`
- [`ModonomiconTasks/hasCondition.js`](../examples/kubejs/by_class/ModonomiconTasks/hasCondition.js) — `ModonomiconTasks.hasCondition` — `boolean hasCondition(String conditionId)`
- [`ModonomiconTasks/hasSidebarData.js`](../examples/kubejs/by_class/ModonomiconTasks/hasSidebarData.js) — `ModonomiconTasks.hasSidebarData` — `boolean hasSidebarData(String providerId)`
- [`ModonomiconTasks/hasTask.js`](../examples/kubejs/by_class/ModonomiconTasks/hasTask.js) — `ModonomiconTasks.hasTask` — `boolean hasTask(String taskId)`
- [`ModonomiconTasks/isAvailable.js`](../examples/kubejs/by_class/ModonomiconTasks/isAvailable.js) — `ModonomiconTasks.isAvailable` — `boolean isAvailable(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/isCompleted.js`](../examples/kubejs/by_class/ModonomiconTasks/isCompleted.js) — `ModonomiconTasks.isCompleted` — `boolean isCompleted(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/modifyTask.js`](../examples/kubejs/by_class/ModonomiconTasks/modifyTask.js) — `ModonomiconTasks.modifyTask` — `boolean modifyTask(String taskId, Consumer<TaskEditor> modifier)`
- [`ModonomiconTasks/refresh.js`](../examples/kubejs/by_class/ModonomiconTasks/refresh.js) — `ModonomiconTasks.refresh` — `void refresh(ServerPlayer player)`
- [`ModonomiconTasks/refreshAll.js`](../examples/kubejs/by_class/ModonomiconTasks/refreshAll.js) — `ModonomiconTasks.refreshAll` — `void refreshAll()`
- [`ModonomiconTasks/registerCondition.js`](../examples/kubejs/by_class/ModonomiconTasks/registerCondition.js) — `ModonomiconTasks.registerCondition` — `boolean registerCondition(String conditionId, Predicate<ServerPlayer> predicate)` / `boolean registerCondition(String conditionId, String tooltip, BiPredicate<ServerPlayer, ConditionContext> predicate)`
- [`ModonomiconTasks/registerSidebarData.js`](../examples/kubejs/by_class/ModonomiconTasks/registerSidebarData.js) — `ModonomiconTasks.registerSidebarData` — `boolean registerSidebarData(String providerId, Function<ServerPlayer, Object> provider)`
- [`ModonomiconTasks/removeProgress.js`](../examples/kubejs/by_class/ModonomiconTasks/removeProgress.js) — `ModonomiconTasks.removeProgress` — `boolean removeProgress(ServerPlayer player, String taskId, int delta)` / `boolean removeProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards)`
- [`ModonomiconTasks/reset.js`](../examples/kubejs/by_class/ModonomiconTasks/reset.js) — `ModonomiconTasks.reset` — `boolean reset(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/setProgress.js`](../examples/kubejs/by_class/ModonomiconTasks/setProgress.js) — `ModonomiconTasks.setProgress` — `boolean setProgress(ServerPlayer player, String taskId, int value)` / `boolean setProgress(ServerPlayer player, String taskId, int value, boolean grantRewards)`
- [`ModonomiconTasks/unregisterCondition.js`](../examples/kubejs/by_class/ModonomiconTasks/unregisterCondition.js) — `ModonomiconTasks.unregisterCondition` — `boolean unregisterCondition(String conditionId)`
- [`ModonomiconTasks/unregisterSidebarData.js`](../examples/kubejs/by_class/ModonomiconTasks/unregisterSidebarData.js) — `ModonomiconTasks.unregisterSidebarData` — `boolean unregisterSidebarData(String providerId)`

## TaskEditor（40 个方法）

- 共享书籍：共享示例书 `kjsdemo:taskeditor_demo`（由 `00_shared_taskeditor.js` 创建）
- 共享书引导文件：[`TaskEditor/00_shared_taskeditor.js`](../examples/kubejs/by_class/TaskEditor/00_shared_taskeditor.js)

- [`TaskEditor/addRequires.js`](../examples/kubejs/by_class/TaskEditor/addRequires.js) — `TaskEditor.addRequires` — `TaskEditor addRequires(List<String> taskIds)`
- [`TaskEditor/addUnlockCondition.js`](../examples/kubejs/by_class/TaskEditor/addUnlockCondition.js) — `TaskEditor.addUnlockCondition` — `TaskEditor addUnlockCondition(String conditionId)`
- [`TaskEditor/build.js`](../examples/kubejs/by_class/TaskEditor/build.js) — `TaskEditor.build` — `TaskDefinition build()`
- [`TaskEditor/clearAvailability.js`](../examples/kubejs/by_class/TaskEditor/clearAvailability.js) — `TaskEditor.clearAvailability` — `TaskEditor clearAvailability()`
- [`TaskEditor/clearCompleteWhen.js`](../examples/kubejs/by_class/TaskEditor/clearCompleteWhen.js) — `TaskEditor.clearCompleteWhen` — `TaskEditor clearCompleteWhen()`
- [`TaskEditor/clearRequires.js`](../examples/kubejs/by_class/TaskEditor/clearRequires.js) — `TaskEditor.clearRequires` — `TaskEditor clearRequires()`
- [`TaskEditor/clearSubmit.js`](../examples/kubejs/by_class/TaskEditor/clearSubmit.js) — `TaskEditor.clearSubmit` — `TaskEditor clearSubmit()`
- [`TaskEditor/clearUnlockConditions.js`](../examples/kubejs/by_class/TaskEditor/clearUnlockConditions.js) — `TaskEditor.clearUnlockConditions` — `TaskEditor clearUnlockConditions()`
- [`TaskEditor/getDescription.js`](../examples/kubejs/by_class/TaskEditor/getDescription.js) — `TaskEditor.getDescription` — `String getDescription()`
- [`TaskEditor/getId.js`](../examples/kubejs/by_class/TaskEditor/getId.js) — `TaskEditor.getId` — `String getId()`
- [`TaskEditor/getRequires.js`](../examples/kubejs/by_class/TaskEditor/getRequires.js) — `TaskEditor.getRequires` — `List<String> getRequires()`
- [`TaskEditor/getRewardCommand.js`](../examples/kubejs/by_class/TaskEditor/getRewardCommand.js) — `TaskEditor.getRewardCommand` — `String getRewardCommand()`
- [`TaskEditor/getRewardXp.js`](../examples/kubejs/by_class/TaskEditor/getRewardXp.js) — `TaskEditor.getRewardXp` — `int getRewardXp()`
- [`TaskEditor/getSubmitCount.js`](../examples/kubejs/by_class/TaskEditor/getSubmitCount.js) — `TaskEditor.getSubmitCount` — `int getSubmitCount()`
- [`TaskEditor/getTitle.js`](../examples/kubejs/by_class/TaskEditor/getTitle.js) — `TaskEditor.getTitle` — `String getTitle()`
- [`TaskEditor/getUnlockConditions.js`](../examples/kubejs/by_class/TaskEditor/getUnlockConditions.js) — `TaskEditor.getUnlockConditions` — `List<String> getUnlockConditions()`
- [`TaskEditor/hasSubmit.js`](../examples/kubejs/by_class/TaskEditor/hasSubmit.js) — `TaskEditor.hasSubmit` — `boolean hasSubmit()`
- [`TaskEditor/isDirty.js`](../examples/kubejs/by_class/TaskEditor/isDirty.js) — `TaskEditor.isDirty` — `boolean isDirty()`
- [`TaskEditor/isHideWhenLocked.js`](../examples/kubejs/by_class/TaskEditor/isHideWhenLocked.js) — `TaskEditor.isHideWhenLocked` — `boolean isHideWhenLocked()`
- [`TaskEditor/isSubmitConsume.js`](../examples/kubejs/by_class/TaskEditor/isSubmitConsume.js) — `TaskEditor.isSubmitConsume` — `boolean isSubmitConsume()`
- [`TaskEditor/setCompleteWhenAdvancement.js`](../examples/kubejs/by_class/TaskEditor/setCompleteWhenAdvancement.js) — `TaskEditor.setCompleteWhenAdvancement` — `TaskEditor setCompleteWhenAdvancement(String advancementId)`
- [`TaskEditor/setCompleteWhenClick.js`](../examples/kubejs/by_class/TaskEditor/setCompleteWhenClick.js) — `TaskEditor.setCompleteWhenClick` — `TaskEditor setCompleteWhenClick()`
- [`TaskEditor/setCompleteWhenCondition.js`](../examples/kubejs/by_class/TaskEditor/setCompleteWhenCondition.js) — `TaskEditor.setCompleteWhenCondition` — `TaskEditor setCompleteWhenCondition(String conditionId)`
- [`TaskEditor/setCompleteWhenTask.js`](../examples/kubejs/by_class/TaskEditor/setCompleteWhenTask.js) — `TaskEditor.setCompleteWhenTask` — `TaskEditor setCompleteWhenTask(String taskId)`
- [`TaskEditor/setCompleteWhenTasks.js`](../examples/kubejs/by_class/TaskEditor/setCompleteWhenTasks.js) — `TaskEditor.setCompleteWhenTasks` — `TaskEditor setCompleteWhenTasks(List<String> taskIds, boolean requireAll)`
- [`TaskEditor/setDescription.js`](../examples/kubejs/by_class/TaskEditor/setDescription.js) — `TaskEditor.setDescription` — `TaskEditor setDescription(String text)`
- [`TaskEditor/setDescriptionComponent.js`](../examples/kubejs/by_class/TaskEditor/setDescriptionComponent.js) — `TaskEditor.setDescriptionComponent` — `TaskEditor setDescriptionComponent(Component text)`
- [`TaskEditor/setHideWhenLocked.js`](../examples/kubejs/by_class/TaskEditor/setHideWhenLocked.js) — `TaskEditor.setHideWhenLocked` — `TaskEditor setHideWhenLocked(boolean hideWhenLocked)`
- [`TaskEditor/setIcon.js`](../examples/kubejs/by_class/TaskEditor/setIcon.js) — `TaskEditor.setIcon` — `TaskEditor setIcon(String itemId)`
- [`TaskEditor/setIconStack.js`](../examples/kubejs/by_class/TaskEditor/setIconStack.js) — `TaskEditor.setIconStack` — `TaskEditor setIconStack(ItemStack stack)`
- [`TaskEditor/setRequires.js`](../examples/kubejs/by_class/TaskEditor/setRequires.js) — `TaskEditor.setRequires` — `TaskEditor setRequires(List<String> taskIds)`
- [`TaskEditor/setRewardCommand.js`](../examples/kubejs/by_class/TaskEditor/setRewardCommand.js) — `TaskEditor.setRewardCommand` — `TaskEditor setRewardCommand(String command)`
- [`TaskEditor/setRewardItems.js`](../examples/kubejs/by_class/TaskEditor/setRewardItems.js) — `TaskEditor.setRewardItems` — `TaskEditor setRewardItems(List<String> itemIds)`
- [`TaskEditor/setRewardXp.js`](../examples/kubejs/by_class/TaskEditor/setRewardXp.js) — `TaskEditor.setRewardXp` — `TaskEditor setRewardXp(int xp)`
- [`TaskEditor/setSubmitItem.js`](../examples/kubejs/by_class/TaskEditor/setSubmitItem.js) — `TaskEditor.setSubmitItem` — `TaskEditor setSubmitItem(String itemId, int count)` / `TaskEditor setSubmitItem(String itemId, int count, boolean consume)`
- [`TaskEditor/setSubmitItems.js`](../examples/kubejs/by_class/TaskEditor/setSubmitItems.js) — `TaskEditor.setSubmitItems` — `TaskEditor setSubmitItems(List<String> itemIds, int count, boolean consume)`
- [`TaskEditor/setSubmitStack.js`](../examples/kubejs/by_class/TaskEditor/setSubmitStack.js) — `TaskEditor.setSubmitStack` — `TaskEditor setSubmitStack(ItemStack stack, int count)` / `TaskEditor setSubmitStack(ItemStack stack, int count, boolean consume)`
- [`TaskEditor/setSubmitTag.js`](../examples/kubejs/by_class/TaskEditor/setSubmitTag.js) — `TaskEditor.setSubmitTag` — `TaskEditor setSubmitTag(String tagId, int count)` / `TaskEditor setSubmitTag(String tagId, int count, boolean consume)`
- [`TaskEditor/setTitle.js`](../examples/kubejs/by_class/TaskEditor/setTitle.js) — `TaskEditor.setTitle` — `TaskEditor setTitle(String text)`
- [`TaskEditor/setTitleComponent.js`](../examples/kubejs/by_class/TaskEditor/setTitleComponent.js) — `TaskEditor.setTitleComponent` — `TaskEditor setTitleComponent(Component text)`

## TaskView（18 个方法）

- 共享书籍：

- [`TaskView/getCompletionType.js`](../examples/kubejs/by_class/TaskView/getCompletionType.js) — `TaskView.getCompletionType` — `String getCompletionType()`
- [`TaskView/getCompletionValue.js`](../examples/kubejs/by_class/TaskView/getCompletionValue.js) — `TaskView.getCompletionValue` — `String getCompletionValue()`
- [`TaskView/getDescription.js`](../examples/kubejs/by_class/TaskView/getDescription.js) — `TaskView.getDescription` — `String getDescription()`
- [`TaskView/getIconItem.js`](../examples/kubejs/by_class/TaskView/getIconItem.js) — `TaskView.getIconItem` — `String getIconItem()`
- [`TaskView/getId.js`](../examples/kubejs/by_class/TaskView/getId.js) — `TaskView.getId` — `String getId()`
- [`TaskView/getRequires.js`](../examples/kubejs/by_class/TaskView/getRequires.js) — `TaskView.getRequires` — `List<String> getRequires()`
- [`TaskView/getRewardCommand.js`](../examples/kubejs/by_class/TaskView/getRewardCommand.js) — `TaskView.getRewardCommand` — `String getRewardCommand()`
- [`TaskView/getRewardItems.js`](../examples/kubejs/by_class/TaskView/getRewardItems.js) — `TaskView.getRewardItems` — `List<String> getRewardItems()`
- [`TaskView/getRewardXp.js`](../examples/kubejs/by_class/TaskView/getRewardXp.js) — `TaskView.getRewardXp` — `int getRewardXp()`
- [`TaskView/getSubmitCount.js`](../examples/kubejs/by_class/TaskView/getSubmitCount.js) — `TaskView.getSubmitCount` — `int getSubmitCount()`
- [`TaskView/getSubmitMode.js`](../examples/kubejs/by_class/TaskView/getSubmitMode.js) — `TaskView.getSubmitMode` — `String getSubmitMode()`
- [`TaskView/getSubmitValue.js`](../examples/kubejs/by_class/TaskView/getSubmitValue.js) — `TaskView.getSubmitValue` — `String getSubmitValue()`
- [`TaskView/getTitle.js`](../examples/kubejs/by_class/TaskView/getTitle.js) — `TaskView.getTitle` — `String getTitle()`
- [`TaskView/getUnlockConditions.js`](../examples/kubejs/by_class/TaskView/getUnlockConditions.js) — `TaskView.getUnlockConditions` — `List<String> getUnlockConditions()`
- [`TaskView/hasSubmit.js`](../examples/kubejs/by_class/TaskView/hasSubmit.js) — `TaskView.hasSubmit` — `boolean hasSubmit()`
- [`TaskView/isHideWhenLocked.js`](../examples/kubejs/by_class/TaskView/isHideWhenLocked.js) — `TaskView.isHideWhenLocked` — `boolean isHideWhenLocked()`
- [`TaskView/isManualCompletion.js`](../examples/kubejs/by_class/TaskView/isManualCompletion.js) — `TaskView.isManualCompletion` — `boolean isManualCompletion()`
- [`TaskView/isSubmitConsume.js`](../examples/kubejs/by_class/TaskView/isSubmitConsume.js) — `TaskView.isSubmitConsume` — `boolean isSubmitConsume()`

## ConditionContext（6 个方法）

- 共享书籍：共享示例书 `kjsdemo:conditioncontext_demo`（由 `00_shared_conditioncontext.js` 创建）
- 共享书引导文件：[`ConditionContext/00_shared_conditioncontext.js`](../examples/kubejs/by_class/ConditionContext/00_shared_conditioncontext.js)

- [`ConditionContext/getBookId.js`](../examples/kubejs/by_class/ConditionContext/getBookId.js) — `ConditionContext.getBookId` — `String getBookId()`
- [`ConditionContext/getCategoryId.js`](../examples/kubejs/by_class/ConditionContext/getCategoryId.js) — `ConditionContext.getCategoryId` — `String getCategoryId()`
- [`ConditionContext/getEntryId.js`](../examples/kubejs/by_class/ConditionContext/getEntryId.js) — `ConditionContext.getEntryId` — `String getEntryId()`
- [`ConditionContext/getPageNumber.js`](../examples/kubejs/by_class/ConditionContext/getPageNumber.js) — `ConditionContext.getPageNumber` — `int getPageNumber()`
- [`ConditionContext/getType.js`](../examples/kubejs/by_class/ConditionContext/getType.js) — `ConditionContext.getType` — `String getType()`
- [`ConditionContext/hasPage.js`](../examples/kubejs/by_class/ConditionContext/hasPage.js) — `ConditionContext.hasPage` — `boolean hasPage()`

## ModonomiconBooks（16 个方法）

- 共享书籍：共享示例书 `kjsdemo:books_demo`（由 `00_shared_modonomiconbooks.js` 创建）；查询类查内置 `modonomicon_tasks:guide`，建书/删书类使用各自临时书
- 共享书引导文件：[`ModonomiconBooks/00_shared_modonomiconbooks.js`](../examples/kubejs/by_class/ModonomiconBooks/00_shared_modonomiconbooks.js)

- [`ModonomiconBooks/addBook.js`](../examples/kubejs/by_class/ModonomiconBooks/addBook.js) — `ModonomiconBooks.addBook` — `void addBook(String bookIdRaw, Consumer<BookEditor> editor)`
- [`ModonomiconBooks/addCategory.js`](../examples/kubejs/by_class/ModonomiconBooks/addCategory.js) — `ModonomiconBooks.addCategory` — `void addCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)`
- [`ModonomiconBooks/addEntry.js`](../examples/kubejs/by_class/ModonomiconBooks/addEntry.js) — `ModonomiconBooks.addEntry` — `void addEntry(String bookIdRaw, String categoryIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)`
- [`ModonomiconBooks/defineBook.js`](../examples/kubejs/by_class/ModonomiconBooks/defineBook.js) — `ModonomiconBooks.defineBook` — `void defineBook(String bookIdRaw, Consumer<BookEditor> editor)`
- [`ModonomiconBooks/getBook.js`](../examples/kubejs/by_class/ModonomiconBooks/getBook.js) — `ModonomiconBooks.getBook` — `BookView getBook(String bookId)`
- [`ModonomiconBooks/getBooks.js`](../examples/kubejs/by_class/ModonomiconBooks/getBooks.js) — `ModonomiconBooks.getBooks` — `List<BookView> getBooks()`
- [`ModonomiconBooks/getCategories.js`](../examples/kubejs/by_class/ModonomiconBooks/getCategories.js) — `ModonomiconBooks.getCategories` — `List<CategoryView> getCategories(String bookId)`
- [`ModonomiconBooks/getCategory.js`](../examples/kubejs/by_class/ModonomiconBooks/getCategory.js) — `ModonomiconBooks.getCategory` — `CategoryView getCategory(String bookId, String categoryId)`
- [`ModonomiconBooks/getEntries.js`](../examples/kubejs/by_class/ModonomiconBooks/getEntries.js) — `ModonomiconBooks.getEntries` — `List<EntryView> getEntries(String bookId, @Nullable String categoryId)`
- [`ModonomiconBooks/getEntry.js`](../examples/kubejs/by_class/ModonomiconBooks/getEntry.js) — `ModonomiconBooks.getEntry` — `EntryView getEntry(String bookId, String entryId)`
- [`ModonomiconBooks/modifyBook.js`](../examples/kubejs/by_class/ModonomiconBooks/modifyBook.js) — `ModonomiconBooks.modifyBook` — `void modifyBook(String bookIdRaw, Consumer<BookEditor> editor)`
- [`ModonomiconBooks/modifyCategory.js`](../examples/kubejs/by_class/ModonomiconBooks/modifyCategory.js) — `ModonomiconBooks.modifyCategory` — `void modifyCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)`
- [`ModonomiconBooks/modifyEntry.js`](../examples/kubejs/by_class/ModonomiconBooks/modifyEntry.js) — `ModonomiconBooks.modifyEntry` — `void modifyEntry(String bookIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)`
- [`ModonomiconBooks/removeBook.js`](../examples/kubejs/by_class/ModonomiconBooks/removeBook.js) — `ModonomiconBooks.removeBook` — `void removeBook(String bookIdRaw)`
- [`ModonomiconBooks/removeCategory.js`](../examples/kubejs/by_class/ModonomiconBooks/removeCategory.js) — `ModonomiconBooks.removeCategory` — `void removeCategory(String bookIdRaw, String categoryIdRaw)`
- [`ModonomiconBooks/removeEntry.js`](../examples/kubejs/by_class/ModonomiconBooks/removeEntry.js) — `ModonomiconBooks.removeEntry` — `void removeEntry(String bookIdRaw, String entryIdRaw)`

## BookEditor（27 个方法）

- 共享书籍：共享示例书 `kjsdemo:bookeditor_demo`（由 `00_shared_bookeditor.js` 创建）
- 共享书引导文件：[`BookEditor/00_shared_bookeditor.js`](../examples/kubejs/by_class/BookEditor/00_shared_bookeditor.js)

- [`BookEditor/getId.js`](../examples/kubejs/by_class/BookEditor/getId.js) — `BookEditor.getId` — `String getId()`
- [`BookEditor/setAllowOpenBooksWithInvalidLinks.js`](../examples/kubejs/by_class/BookEditor/setAllowOpenBooksWithInvalidLinks.js) — `BookEditor.setAllowOpenBooksWithInvalidLinks` — `BookEditor setAllowOpenBooksWithInvalidLinks(boolean value)`
- [`BookEditor/setAutoAddReadConditions.js`](../examples/kubejs/by_class/BookEditor/setAutoAddReadConditions.js) — `BookEditor.setAutoAddReadConditions` — `BookEditor setAutoAddReadConditions(boolean value)`
- [`BookEditor/setBookContentTexture.js`](../examples/kubejs/by_class/BookEditor/setBookContentTexture.js) — `BookEditor.setBookContentTexture` — `BookEditor setBookContentTexture(String texture)`
- [`BookEditor/setBookOverviewTexture.js`](../examples/kubejs/by_class/BookEditor/setBookOverviewTexture.js) — `BookEditor.setBookOverviewTexture` — `BookEditor setBookOverviewTexture(String texture)`
- [`BookEditor/setCategoryButtonIconScale.js`](../examples/kubejs/by_class/BookEditor/setCategoryButtonIconScale.js) — `BookEditor.setCategoryButtonIconScale` — `BookEditor setCategoryButtonIconScale(float scale)`
- [`BookEditor/setCraftingTexture.js`](../examples/kubejs/by_class/BookEditor/setCraftingTexture.js) — `BookEditor.setCraftingTexture` — `BookEditor setCraftingTexture(String texture)`
- [`BookEditor/setCreativeTab.js`](../examples/kubejs/by_class/BookEditor/setCreativeTab.js) — `BookEditor.setCreativeTab` — `BookEditor setCreativeTab(String creativeTab)`
- [`BookEditor/setCustomBookItem.js`](../examples/kubejs/by_class/BookEditor/setCustomBookItem.js) — `BookEditor.setCustomBookItem` — `BookEditor setCustomBookItem(String itemId)`
- [`BookEditor/setDefaultTextColor.js`](../examples/kubejs/by_class/BookEditor/setDefaultTextColor.js) — `BookEditor.setDefaultTextColor` — `BookEditor setDefaultTextColor(int argb)`
- [`BookEditor/setDefaultTitleColor.js`](../examples/kubejs/by_class/BookEditor/setDefaultTitleColor.js) — `BookEditor.setDefaultTitleColor` — `BookEditor setDefaultTitleColor(int argb)`
- [`BookEditor/setDescription.js`](../examples/kubejs/by_class/BookEditor/setDescription.js) — `BookEditor.setDescription` — `BookEditor setDescription(String description)`
- [`BookEditor/setDisplayMode.js`](../examples/kubejs/by_class/BookEditor/setDisplayMode.js) — `BookEditor.setDisplayMode` — `BookEditor setDisplayMode(String mode)`
- [`BookEditor/setFont.js`](../examples/kubejs/by_class/BookEditor/setFont.js) — `BookEditor.setFont` — `BookEditor setFont(String fontId)`
- [`BookEditor/setFrameTexture.js`](../examples/kubejs/by_class/BookEditor/setFrameTexture.js) — `BookEditor.setFrameTexture` — `BookEditor setFrameTexture(String texture)`
- [`BookEditor/setGenerateBookItem.js`](../examples/kubejs/by_class/BookEditor/setGenerateBookItem.js) — `BookEditor.setGenerateBookItem` — `BookEditor setGenerateBookItem(boolean generate)`
- [`BookEditor/setModel.js`](../examples/kubejs/by_class/BookEditor/setModel.js) — `BookEditor.setModel` — `BookEditor setModel(String model)`
- [`BookEditor/setName.js`](../examples/kubejs/by_class/BookEditor/setName.js) — `BookEditor.setName` — `BookEditor setName(String name)`
- [`BookEditor/setPageDisplayMode.js`](../examples/kubejs/by_class/BookEditor/setPageDisplayMode.js) — `BookEditor.setPageDisplayMode` — `BookEditor setPageDisplayMode(String mode)`
- [`BookEditor/setSinglePageTexture.js`](../examples/kubejs/by_class/BookEditor/setSinglePageTexture.js) — `BookEditor.setSinglePageTexture` — `BookEditor setSinglePageTexture(String texture)`
- [`BookEditor/setTextOffsetHeight.js`](../examples/kubejs/by_class/BookEditor/setTextOffsetHeight.js) — `BookEditor.setTextOffsetHeight` — `BookEditor setTextOffsetHeight(int height)`
- [`BookEditor/setTextOffsetWidth.js`](../examples/kubejs/by_class/BookEditor/setTextOffsetWidth.js) — `BookEditor.setTextOffsetWidth` — `BookEditor setTextOffsetWidth(int width)`
- [`BookEditor/setTextOffsetX.js`](../examples/kubejs/by_class/BookEditor/setTextOffsetX.js) — `BookEditor.setTextOffsetX` — `BookEditor setTextOffsetX(int x)`
- [`BookEditor/setTextOffsetY.js`](../examples/kubejs/by_class/BookEditor/setTextOffsetY.js) — `BookEditor.setTextOffsetY` — `BookEditor setTextOffsetY(int y)`
- [`BookEditor/setTextOffsets.js`](../examples/kubejs/by_class/BookEditor/setTextOffsets.js) — `BookEditor.setTextOffsets` — `BookEditor setTextOffsets(int x, int y, int width, int height)`
- [`BookEditor/setTooltip.js`](../examples/kubejs/by_class/BookEditor/setTooltip.js) — `BookEditor.setTooltip` — `BookEditor setTooltip(String tooltip)`
- [`BookEditor/setTurnPageSound.js`](../examples/kubejs/by_class/BookEditor/setTurnPageSound.js) — `BookEditor.setTurnPageSound` — `BookEditor setTurnPageSound(String soundId)`

## CategoryEditor（18 个方法）

- 共享书籍：共享示例书 `kjsdemo:cateditor_demo`（由 `00_shared_categoryeditor.js` 创建）
- 共享书引导文件：[`CategoryEditor/00_shared_categoryeditor.js`](../examples/kubejs/by_class/CategoryEditor/00_shared_categoryeditor.js)

- [`CategoryEditor/clearEntryToOpen.js`](../examples/kubejs/by_class/CategoryEditor/clearEntryToOpen.js) — `CategoryEditor.clearEntryToOpen` — `CategoryEditor clearEntryToOpen()`
- [`CategoryEditor/getCondition.js`](../examples/kubejs/by_class/CategoryEditor/getCondition.js) — `CategoryEditor.getCondition` — `BookCondition getCondition()`
- [`CategoryEditor/getId.js`](../examples/kubejs/by_class/CategoryEditor/getId.js) — `CategoryEditor.getId` — `String getId()`
- [`CategoryEditor/getName.js`](../examples/kubejs/by_class/CategoryEditor/getName.js) — `CategoryEditor.getName` — `String getName()`
- [`CategoryEditor/setBackground.js`](../examples/kubejs/by_class/CategoryEditor/setBackground.js) — `CategoryEditor.setBackground` — `CategoryEditor setBackground(String texture)`
- [`CategoryEditor/setBackgroundSize.js`](../examples/kubejs/by_class/CategoryEditor/setBackgroundSize.js) — `CategoryEditor.setBackgroundSize` — `CategoryEditor setBackgroundSize(int width, int height)`
- [`CategoryEditor/setBackgroundTextureZoomMultiplier.js`](../examples/kubejs/by_class/CategoryEditor/setBackgroundTextureZoomMultiplier.js) — `CategoryEditor.setBackgroundTextureZoomMultiplier` — `CategoryEditor setBackgroundTextureZoomMultiplier(float multiplier)`
- [`CategoryEditor/setDescription.js`](../examples/kubejs/by_class/CategoryEditor/setDescription.js) — `CategoryEditor.setDescription` — `CategoryEditor setDescription(String description)`
- [`CategoryEditor/setDisplayMode.js`](../examples/kubejs/by_class/CategoryEditor/setDisplayMode.js) — `CategoryEditor.setDisplayMode` — `CategoryEditor setDisplayMode(String mode)`
- [`CategoryEditor/setEntryTextures.js`](../examples/kubejs/by_class/CategoryEditor/setEntryTextures.js) — `CategoryEditor.setEntryTextures` — `CategoryEditor setEntryTextures(String texture)`
- [`CategoryEditor/setEntryToOpen.js`](../examples/kubejs/by_class/CategoryEditor/setEntryToOpen.js) — `CategoryEditor.setEntryToOpen` — `CategoryEditor setEntryToOpen(String entryId)`
- [`CategoryEditor/setIconItem.js`](../examples/kubejs/by_class/CategoryEditor/setIconItem.js) — `CategoryEditor.setIconItem` — `CategoryEditor setIconItem(String itemId)`
- [`CategoryEditor/setIconTexture.js`](../examples/kubejs/by_class/CategoryEditor/setIconTexture.js) — `CategoryEditor.setIconTexture` — `CategoryEditor setIconTexture(String texture, int width, int height)`
- [`CategoryEditor/setMaxScroll.js`](../examples/kubejs/by_class/CategoryEditor/setMaxScroll.js) — `CategoryEditor.setMaxScroll` — `CategoryEditor setMaxScroll(int x, int y)`
- [`CategoryEditor/setName.js`](../examples/kubejs/by_class/CategoryEditor/setName.js) — `CategoryEditor.setName` — `CategoryEditor setName(String name)`
- [`CategoryEditor/setOpenEntryToOpenOnlyOnce.js`](../examples/kubejs/by_class/CategoryEditor/setOpenEntryToOpenOnlyOnce.js) — `CategoryEditor.setOpenEntryToOpenOnlyOnce` — `CategoryEditor setOpenEntryToOpenOnlyOnce(boolean value)`
- [`CategoryEditor/setShowCategoryButton.js`](../examples/kubejs/by_class/CategoryEditor/setShowCategoryButton.js) — `CategoryEditor.setShowCategoryButton` — `CategoryEditor setShowCategoryButton(boolean show)`
- [`CategoryEditor/setSortNumber.js`](../examples/kubejs/by_class/CategoryEditor/setSortNumber.js) — `CategoryEditor.setSortNumber` — `CategoryEditor setSortNumber(int sortNumber)`

## EntryEditor（29 个方法）

- 共享书籍：共享示例书 `kjsdemo:entryeditor_demo`（由 `00_shared_entryeditor.js` 创建）
- 共享书引导文件：[`EntryEditor/00_shared_entryeditor.js`](../examples/kubejs/by_class/EntryEditor/00_shared_entryeditor.js)

- [`EntryEditor/addEmptyPage.js`](../examples/kubejs/by_class/EntryEditor/addEmptyPage.js) — `EntryEditor.addEmptyPage` — `EntryEditor addEmptyPage(Consumer<PageEditor> config)`
- [`EntryEditor/addImagePage.js`](../examples/kubejs/by_class/EntryEditor/addImagePage.js) — `EntryEditor.addImagePage` — `EntryEditor addImagePage(Consumer<PageEditor> config)`
- [`EntryEditor/addPageJson.js`](../examples/kubejs/by_class/EntryEditor/addPageJson.js) — `EntryEditor.addPageJson` — `EntryEditor addPageJson(String pageJson)`
- [`EntryEditor/addSpotlightPage.js`](../examples/kubejs/by_class/EntryEditor/addSpotlightPage.js) — `EntryEditor.addSpotlightPage` — `EntryEditor addSpotlightPage(Consumer<PageEditor> config)`
- [`EntryEditor/addTaskPage.js`](../examples/kubejs/by_class/EntryEditor/addTaskPage.js) — `EntryEditor.addTaskPage` — `EntryEditor addTaskPage(Consumer<PageEditor> config)`
- [`EntryEditor/addTextPage.js`](../examples/kubejs/by_class/EntryEditor/addTextPage.js) — `EntryEditor.addTextPage` — `EntryEditor addTextPage(Consumer<PageEditor> config)`
- [`EntryEditor/clearPages.js`](../examples/kubejs/by_class/EntryEditor/clearPages.js) — `EntryEditor.clearPages` — `EntryEditor clearPages()`
- [`EntryEditor/clearParents.js`](../examples/kubejs/by_class/EntryEditor/clearParents.js) — `EntryEditor.clearParents` — `EntryEditor clearParents()`
- [`EntryEditor/editPage.js`](../examples/kubejs/by_class/EntryEditor/editPage.js) — `EntryEditor.editPage` — `EntryEditor editPage(int index, Consumer<PageEditor> config)`
- [`EntryEditor/getCondition.js`](../examples/kubejs/by_class/EntryEditor/getCondition.js) — `EntryEditor.getCondition` — `BookCondition getCondition()`
- [`EntryEditor/getId.js`](../examples/kubejs/by_class/EntryEditor/getId.js) — `EntryEditor.getId` — `String getId()`
- [`EntryEditor/getName.js`](../examples/kubejs/by_class/EntryEditor/getName.js) — `EntryEditor.getName` — `String getName()`
- [`EntryEditor/getPageCount.js`](../examples/kubejs/by_class/EntryEditor/getPageCount.js) — `EntryEditor.getPageCount` — `int getPageCount()`
- [`EntryEditor/getPageTypes.js`](../examples/kubejs/by_class/EntryEditor/getPageTypes.js) — `EntryEditor.getPageTypes` — `List<String> getPageTypes()`
- [`EntryEditor/insertPage.js`](../examples/kubejs/by_class/EntryEditor/insertPage.js) — `EntryEditor.insertPage` — `EntryEditor insertPage(int index, String pageJson)`
- [`EntryEditor/removePage.js`](../examples/kubejs/by_class/EntryEditor/removePage.js) — `EntryEditor.removePage` — `EntryEditor removePage(int index)`
- [`EntryEditor/setBackgroundIndices.js`](../examples/kubejs/by_class/EntryEditor/setBackgroundIndices.js) — `EntryEditor.setBackgroundIndices` — `EntryEditor setBackgroundIndices(int u, int v)`
- [`EntryEditor/setDescription.js`](../examples/kubejs/by_class/EntryEditor/setDescription.js) — `EntryEditor.setDescription` — `EntryEditor setDescription(String description)`
- [`EntryEditor/setHideWhileLocked.js`](../examples/kubejs/by_class/EntryEditor/setHideWhileLocked.js) — `EntryEditor.setHideWhileLocked` — `EntryEditor setHideWhileLocked(boolean value)`
- [`EntryEditor/setIconItem.js`](../examples/kubejs/by_class/EntryEditor/setIconItem.js) — `EntryEditor.setIconItem` — `EntryEditor setIconItem(String itemId)`
- [`EntryEditor/setIconTexture.js`](../examples/kubejs/by_class/EntryEditor/setIconTexture.js) — `EntryEditor.setIconTexture` — `EntryEditor setIconTexture(String texture, int width, int height)`
- [`EntryEditor/setName.js`](../examples/kubejs/by_class/EntryEditor/setName.js) — `EntryEditor.setName` — `EntryEditor setName(String name)`
- [`EntryEditor/setParent.js`](../examples/kubejs/by_class/EntryEditor/setParent.js) — `EntryEditor.setParent` — `EntryEditor setParent(String parentEntryId)`
- [`EntryEditor/setParents.js`](../examples/kubejs/by_class/EntryEditor/setParents.js) — `EntryEditor.setParents` — `EntryEditor setParents(List<String> parentEntryIds)`
- [`EntryEditor/setPosition.js`](../examples/kubejs/by_class/EntryEditor/setPosition.js) — `EntryEditor.setPosition` — `EntryEditor setPosition(int x, int y)`
- [`EntryEditor/setShowWhenAnyParentUnlocked.js`](../examples/kubejs/by_class/EntryEditor/setShowWhenAnyParentUnlocked.js) — `EntryEditor.setShowWhenAnyParentUnlocked` — `EntryEditor setShowWhenAnyParentUnlocked(boolean value)`
- [`EntryEditor/setSortNumber.js`](../examples/kubejs/by_class/EntryEditor/setSortNumber.js) — `EntryEditor.setSortNumber` — `EntryEditor setSortNumber(int sortNumber)`
- [`EntryEditor/setX.js`](../examples/kubejs/by_class/EntryEditor/setX.js) — `EntryEditor.setX` — `EntryEditor setX(int x)`
- [`EntryEditor/setY.js`](../examples/kubejs/by_class/EntryEditor/setY.js) — `EntryEditor.setY` — `EntryEditor setY(int y)`

## PageEditor（28 个方法）

- 共享书籍：共享示例书 `kjsdemo:pageeditor_demo`（由 `00_shared_pageeditor.js` 创建）
- 共享书引导文件：[`PageEditor/00_shared_pageeditor.js`](../examples/kubejs/by_class/PageEditor/00_shared_pageeditor.js)

- [`PageEditor/addSidebarData.js`](../examples/kubejs/by_class/PageEditor/addSidebarData.js) — `PageEditor.addSidebarData` — `PageEditor addSidebarData(String key, String value)` / `PageEditor addSidebarData(String key, String value, String icon)`
- [`PageEditor/addSidebarDynamicData.js`](../examples/kubejs/by_class/PageEditor/addSidebarDynamicData.js) — `PageEditor.addSidebarDynamicData` — `PageEditor addSidebarDynamicData(String key, String providerId)` / `PageEditor addSidebarDynamicData(String key, String providerId, String fallback)` / `PageEditor addSidebarDynamicData(String key, String providerId, String fallback, String icon)`
- [`PageEditor/addSidebarDynamicText.js`](../examples/kubejs/by_class/PageEditor/addSidebarDynamicText.js) — `PageEditor.addSidebarDynamicText` — `PageEditor addSidebarDynamicText(String title, String providerId)` / `PageEditor addSidebarDynamicText(String title, String providerId, String fallback)` / `PageEditor addSidebarDynamicText(String title, String providerId, String fallback, String icon)`
- [`PageEditor/addSidebarLink.js`](../examples/kubejs/by_class/PageEditor/addSidebarLink.js) — `PageEditor.addSidebarLink` — `PageEditor addSidebarLink(String label, String entryId) / PageEditor addSidebarLink(String label, String entryId, int page) / PageEditor addSidebarLink(String label, String bookId, String entryId, int page)`
- [`PageEditor/addSidebarLinkAnchor.js`](../examples/kubejs/by_class/PageEditor/addSidebarLinkAnchor.js) — `PageEditor.addSidebarLinkAnchor` — `PageEditor addSidebarLinkAnchor(String label, String entryId, String anchor) / PageEditor addSidebarLinkAnchor(String label, String bookId, String entryId, String anchor)`
- [`PageEditor/addSidebarText.js`](../examples/kubejs/by_class/PageEditor/addSidebarText.js) — `PageEditor.addSidebarText` — `PageEditor addSidebarText(String title, String text)` / `PageEditor addSidebarText(String title, String text, String icon)`
- [`PageEditor/addTask.js`](../examples/kubejs/by_class/PageEditor/addTask.js) — `PageEditor.addTask` — `PageEditor addTask(String taskId, Consumer<TaskEditor> config)`
- [`PageEditor/clearSidebar.js`](../examples/kubejs/by_class/PageEditor/clearSidebar.js) — `PageEditor.clearSidebar` — `PageEditor clearSidebar()`
- [`PageEditor/clearTasks.js`](../examples/kubejs/by_class/PageEditor/clearTasks.js) — `PageEditor.clearTasks` — `PageEditor clearTasks()`
- [`PageEditor/editTask.js`](../examples/kubejs/by_class/PageEditor/editTask.js) — `PageEditor.editTask` — `PageEditor editTask(int index, Consumer<TaskEditor> config)`
- [`PageEditor/getAnchor.js`](../examples/kubejs/by_class/PageEditor/getAnchor.js) — `PageEditor.getAnchor` — `String getAnchor()`
- [`PageEditor/getCondition.js`](../examples/kubejs/by_class/PageEditor/getCondition.js) — `PageEditor.getCondition` — `BookCondition getCondition()`
- [`PageEditor/getTaskCount.js`](../examples/kubejs/by_class/PageEditor/getTaskCount.js) — `PageEditor.getTaskCount` — `int getTaskCount()`
- [`PageEditor/getType.js`](../examples/kubejs/by_class/PageEditor/getType.js) — `PageEditor.getType` — `String getType()`
- [`PageEditor/removeTask.js`](../examples/kubejs/by_class/PageEditor/removeTask.js) — `PageEditor.removeTask` — `PageEditor removeTask(int index)`
- [`PageEditor/setAnchor.js`](../examples/kubejs/by_class/PageEditor/setAnchor.js) — `PageEditor.setAnchor` — `PageEditor setAnchor(String anchor)`
- [`PageEditor/setBorder.js`](../examples/kubejs/by_class/PageEditor/setBorder.js) — `PageEditor.setBorder` — `PageEditor setBorder(boolean border)`
- [`PageEditor/setEditorId.js`](../examples/kubejs/by_class/PageEditor/setEditorId.js) — `PageEditor.setEditorId` — `PageEditor setEditorId(String editorId)`
- [`PageEditor/setImages.js`](../examples/kubejs/by_class/PageEditor/setImages.js) — `PageEditor.setImages` — `PageEditor setImages(List<String> imageIds)`
- [`PageEditor/setShowTitleSeparator.js`](../examples/kubejs/by_class/PageEditor/setShowTitleSeparator.js) — `PageEditor.setShowTitleSeparator` — `PageEditor setShowTitleSeparator(boolean value)`
- [`PageEditor/setSidebarEntryIcon.js`](../examples/kubejs/by_class/PageEditor/setSidebarEntryIcon.js) — `PageEditor.setSidebarEntryIcon` — `PageEditor setSidebarEntryIcon(int index, String icon)`
- [`PageEditor/setSidebarOpenByDefault.js`](../examples/kubejs/by_class/PageEditor/setSidebarOpenByDefault.js) — `PageEditor.setSidebarOpenByDefault` — `PageEditor setSidebarOpenByDefault(boolean value)`
- [`PageEditor/setSidebarTitle.js`](../examples/kubejs/by_class/PageEditor/setSidebarTitle.js) — `PageEditor.setSidebarTitle` — `PageEditor setSidebarTitle(String title)`
- [`PageEditor/setSpotlightItem.js`](../examples/kubejs/by_class/PageEditor/setSpotlightItem.js) — `PageEditor.setSpotlightItem` — `PageEditor setSpotlightItem(String itemId)`
- [`PageEditor/setText.js`](../examples/kubejs/by_class/PageEditor/setText.js) — `PageEditor.setText` — `PageEditor setText(String text)`
- [`PageEditor/setTitle.js`](../examples/kubejs/by_class/PageEditor/setTitle.js) — `PageEditor.setTitle` — `PageEditor setTitle(String title)`
- [`PageEditor/setUseLegacyRendering.js`](../examples/kubejs/by_class/PageEditor/setUseLegacyRendering.js) — `PageEditor.setUseLegacyRendering` — `PageEditor setUseLegacyRendering(boolean value)`
- [`PageEditor/setUseMarkdownTitle.js`](../examples/kubejs/by_class/PageEditor/setUseMarkdownTitle.js) — `PageEditor.setUseMarkdownTitle` — `PageEditor setUseMarkdownTitle(boolean value)`

## BaseEditor（13 个方法）

- 共享书籍：共享示例书 `kjsdemo:baseeditor_demo`（由 `00_shared_baseeditor.js` 创建）
- 共享书引导文件：[`BaseEditor/00_shared_baseeditor.js`](../examples/kubejs/by_class/BaseEditor/00_shared_baseeditor.js)

- [`BaseEditor/clearCondition.js`](../examples/kubejs/by_class/BaseEditor/clearCondition.js) — `BaseEditor.clearCondition` — `BaseEditor clearCondition()`
- [`BaseEditor/getCondition.js`](../examples/kubejs/by_class/BaseEditor/getCondition.js) — `BaseEditor.getCondition` — `abstract BookCondition getCondition()`
- [`BaseEditor/getContextId.js`](../examples/kubejs/by_class/BaseEditor/getContextId.js) — `BaseEditor.getContextId` — `String getContextId()`
- [`BaseEditor/setConditionAdvancement.js`](../examples/kubejs/by_class/BaseEditor/setConditionAdvancement.js) — `BaseEditor.setConditionAdvancement` — `BaseEditor setConditionAdvancement(String advancementId)`
- [`BaseEditor/setConditionAllTasksCompleted.js`](../examples/kubejs/by_class/BaseEditor/setConditionAllTasksCompleted.js) — `BaseEditor.setConditionAllTasksCompleted` — `BaseEditor setConditionAllTasksCompleted(List<String> taskIds)`
- [`BaseEditor/setConditionAnyTasksCompleted.js`](../examples/kubejs/by_class/BaseEditor/setConditionAnyTasksCompleted.js) — `BaseEditor.setConditionAnyTasksCompleted` — `BaseEditor setConditionAnyTasksCompleted(List<String> taskIds)`
- [`BaseEditor/setConditionEntryRead.js`](../examples/kubejs/by_class/BaseEditor/setConditionEntryRead.js) — `BaseEditor.setConditionEntryRead` — `BaseEditor setConditionEntryRead(String entryId)`
- [`BaseEditor/setConditionEntryUnlocked.js`](../examples/kubejs/by_class/BaseEditor/setConditionEntryUnlocked.js) — `BaseEditor.setConditionEntryUnlocked` — `BaseEditor setConditionEntryUnlocked(String entryId)`
- [`BaseEditor/setConditionJson.js`](../examples/kubejs/by_class/BaseEditor/setConditionJson.js) — `BaseEditor.setConditionJson` — `BaseEditor setConditionJson(String conditionJson)`
- [`BaseEditor/setConditionKjs.js`](../examples/kubejs/by_class/BaseEditor/setConditionKjs.js) — `BaseEditor.setConditionKjs` — `BaseEditor setConditionKjs(String conditionId)`
- [`BaseEditor/setConditionModLoaded.js`](../examples/kubejs/by_class/BaseEditor/setConditionModLoaded.js) — `BaseEditor.setConditionModLoaded` — `BaseEditor setConditionModLoaded(String modId)`
- [`BaseEditor/setConditionTaskCompleted.js`](../examples/kubejs/by_class/BaseEditor/setConditionTaskCompleted.js) — `BaseEditor.setConditionTaskCompleted` — `BaseEditor setConditionTaskCompleted(String taskId)`
- [`BaseEditor/setConditionTrue.js`](../examples/kubejs/by_class/BaseEditor/setConditionTrue.js) — `BaseEditor.setConditionTrue` — `BaseEditor setConditionTrue()`

## BookView（4 个方法）

- 共享书籍：统一查询内置示例书 `modonomicon_tasks:guide`

- [`BookView/getCategoryIds.js`](../examples/kubejs/by_class/BookView/getCategoryIds.js) — `BookView.getCategoryIds` — `List<String> getCategoryIds()`
- [`BookView/getId.js`](../examples/kubejs/by_class/BookView/getId.js) — `BookView.getId` — `String getId()`
- [`BookView/getName.js`](../examples/kubejs/by_class/BookView/getName.js) — `BookView.getName` — `String getName()`
- [`BookView/getTooltip.js`](../examples/kubejs/by_class/BookView/getTooltip.js) — `BookView.getTooltip` — `String getTooltip()`

## CategoryView（4 个方法）

- 共享书籍：统一查询内置示例书 `modonomicon_tasks:guide`

- [`CategoryView/getEntryIds.js`](../examples/kubejs/by_class/CategoryView/getEntryIds.js) — `CategoryView.getEntryIds` — `List<String> getEntryIds()`
- [`CategoryView/getId.js`](../examples/kubejs/by_class/CategoryView/getId.js) — `CategoryView.getId` — `String getId()`
- [`CategoryView/getName.js`](../examples/kubejs/by_class/CategoryView/getName.js) — `CategoryView.getName` — `String getName()`
- [`CategoryView/getSortNumber.js`](../examples/kubejs/by_class/CategoryView/getSortNumber.js) — `CategoryView.getSortNumber` — `int getSortNumber()`

## EntryView（8 个方法）

- 共享书籍：统一查询内置示例书 `modonomicon_tasks:guide`

- [`EntryView/getCategoryId.js`](../examples/kubejs/by_class/EntryView/getCategoryId.js) — `EntryView.getCategoryId` — `String getCategoryId()`
- [`EntryView/getDescription.js`](../examples/kubejs/by_class/EntryView/getDescription.js) — `EntryView.getDescription` — `String getDescription()`
- [`EntryView/getId.js`](../examples/kubejs/by_class/EntryView/getId.js) — `EntryView.getId` — `String getId()`
- [`EntryView/getName.js`](../examples/kubejs/by_class/EntryView/getName.js) — `EntryView.getName` — `String getName()`
- [`EntryView/getPageTypes.js`](../examples/kubejs/by_class/EntryView/getPageTypes.js) — `EntryView.getPageTypes` — `List<String> getPageTypes()`
- [`EntryView/getSortNumber.js`](../examples/kubejs/by_class/EntryView/getSortNumber.js) — `EntryView.getSortNumber` — `int getSortNumber()`
- [`EntryView/getX.js`](../examples/kubejs/by_class/EntryView/getX.js) — `EntryView.getX` — `int getX()`
- [`EntryView/getY.js`](../examples/kubejs/by_class/EntryView/getY.js) — `EntryView.getY` — `int getY()`
