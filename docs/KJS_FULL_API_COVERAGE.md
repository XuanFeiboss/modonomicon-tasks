# KubeJS 全 API 逐方法覆盖清单

每个文件只演示一个 API 方法（重载方法在同一个文件内同时列出各重载）。

所有示例位于 `examples/kubejs/by_method/`，可单独复制到 `kubejs/server_scripts/` 使用；使用说明见 `examples/kubejs/README.md`。

共 221 个方法文件（内部桥接方法 `TaskEditor.create`、`TaskView.of`、`ConditionContext.from` 不在脚本中直接调用）。

## ModonomiconTasks（20 个方法）

- [`ModonomiconTasks/addProgress.js`](../examples/kubejs/by_method/ModonomiconTasks/addProgress.js) — `boolean addProgress(ServerPlayer player, String taskId, int delta)` / `boolean addProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards)`
- [`ModonomiconTasks/complete.js`](../examples/kubejs/by_method/ModonomiconTasks/complete.js) — `boolean complete(ServerPlayer player, String taskId)` / `boolean complete(ServerPlayer player, String taskId, boolean grantRewards)`
- [`ModonomiconTasks/evaluate.js`](../examples/kubejs/by_method/ModonomiconTasks/evaluate.js) — `void evaluate(ServerPlayer player)`
- [`ModonomiconTasks/getConditions.js`](../examples/kubejs/by_method/ModonomiconTasks/getConditions.js) — `List<String> getConditions()`
- [`ModonomiconTasks/getProgress.js`](../examples/kubejs/by_method/ModonomiconTasks/getProgress.js) — `int getProgress(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/getTask.js`](../examples/kubejs/by_method/ModonomiconTasks/getTask.js) — `TaskView getTask(String taskId)`
- [`ModonomiconTasks/getTaskCount.js`](../examples/kubejs/by_method/ModonomiconTasks/getTaskCount.js) — `int getTaskCount()`
- [`ModonomiconTasks/getTasks.js`](../examples/kubejs/by_method/ModonomiconTasks/getTasks.js) — `List<TaskView> getTasks()`
- [`ModonomiconTasks/hasCondition.js`](../examples/kubejs/by_method/ModonomiconTasks/hasCondition.js) — `boolean hasCondition(String conditionId)`
- [`ModonomiconTasks/hasTask.js`](../examples/kubejs/by_method/ModonomiconTasks/hasTask.js) — `boolean hasTask(String taskId)`
- [`ModonomiconTasks/isAvailable.js`](../examples/kubejs/by_method/ModonomiconTasks/isAvailable.js) — `boolean isAvailable(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/isCompleted.js`](../examples/kubejs/by_method/ModonomiconTasks/isCompleted.js) — `boolean isCompleted(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/modifyTask.js`](../examples/kubejs/by_method/ModonomiconTasks/modifyTask.js) — `boolean modifyTask(String taskId, Consumer<TaskEditor> modifier)`
- [`ModonomiconTasks/refresh.js`](../examples/kubejs/by_method/ModonomiconTasks/refresh.js) — `void refresh(ServerPlayer player)`
- [`ModonomiconTasks/refreshAll.js`](../examples/kubejs/by_method/ModonomiconTasks/refreshAll.js) — `void refreshAll()`
- [`ModonomiconTasks/registerCondition.js`](../examples/kubejs/by_method/ModonomiconTasks/registerCondition.js) — `boolean registerCondition(String conditionId, Predicate<ServerPlayer> predicate)` / `boolean registerCondition(String conditionId, String tooltip, BiPredicate<ServerPlayer, ConditionContext> predicate)`
- [`ModonomiconTasks/removeProgress.js`](../examples/kubejs/by_method/ModonomiconTasks/removeProgress.js) — `boolean removeProgress(ServerPlayer player, String taskId, int delta)` / `boolean removeProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards)`
- [`ModonomiconTasks/reset.js`](../examples/kubejs/by_method/ModonomiconTasks/reset.js) — `boolean reset(ServerPlayer player, String taskId)`
- [`ModonomiconTasks/setProgress.js`](../examples/kubejs/by_method/ModonomiconTasks/setProgress.js) — `boolean setProgress(ServerPlayer player, String taskId, int value)` / `boolean setProgress(ServerPlayer player, String taskId, int value, boolean grantRewards)`
- [`ModonomiconTasks/unregisterCondition.js`](../examples/kubejs/by_method/ModonomiconTasks/unregisterCondition.js) — `boolean unregisterCondition(String conditionId)`

## TaskEditor（40 个方法）

- [`TaskEditor/addRequires.js`](../examples/kubejs/by_method/TaskEditor/addRequires.js) — `TaskEditor addRequires(List<String> taskIds)`
- [`TaskEditor/addUnlockCondition.js`](../examples/kubejs/by_method/TaskEditor/addUnlockCondition.js) — `TaskEditor addUnlockCondition(String conditionId)`
- [`TaskEditor/build.js`](../examples/kubejs/by_method/TaskEditor/build.js) — `TaskDefinition build()`
- [`TaskEditor/clearAvailability.js`](../examples/kubejs/by_method/TaskEditor/clearAvailability.js) — `TaskEditor clearAvailability()`
- [`TaskEditor/clearCompleteWhen.js`](../examples/kubejs/by_method/TaskEditor/clearCompleteWhen.js) — `TaskEditor clearCompleteWhen()`
- [`TaskEditor/clearRequires.js`](../examples/kubejs/by_method/TaskEditor/clearRequires.js) — `TaskEditor clearRequires()`
- [`TaskEditor/clearSubmit.js`](../examples/kubejs/by_method/TaskEditor/clearSubmit.js) — `TaskEditor clearSubmit()`
- [`TaskEditor/clearUnlockConditions.js`](../examples/kubejs/by_method/TaskEditor/clearUnlockConditions.js) — `TaskEditor clearUnlockConditions()`
- [`TaskEditor/getDescription.js`](../examples/kubejs/by_method/TaskEditor/getDescription.js) — `String getDescription()`
- [`TaskEditor/getId.js`](../examples/kubejs/by_method/TaskEditor/getId.js) — `String getId()`
- [`TaskEditor/getRequires.js`](../examples/kubejs/by_method/TaskEditor/getRequires.js) — `List<String> getRequires()`
- [`TaskEditor/getRewardCommand.js`](../examples/kubejs/by_method/TaskEditor/getRewardCommand.js) — `String getRewardCommand()`
- [`TaskEditor/getRewardXp.js`](../examples/kubejs/by_method/TaskEditor/getRewardXp.js) — `int getRewardXp()`
- [`TaskEditor/getSubmitCount.js`](../examples/kubejs/by_method/TaskEditor/getSubmitCount.js) — `int getSubmitCount()`
- [`TaskEditor/getTitle.js`](../examples/kubejs/by_method/TaskEditor/getTitle.js) — `String getTitle()`
- [`TaskEditor/getUnlockConditions.js`](../examples/kubejs/by_method/TaskEditor/getUnlockConditions.js) — `List<String> getUnlockConditions()`
- [`TaskEditor/hasSubmit.js`](../examples/kubejs/by_method/TaskEditor/hasSubmit.js) — `boolean hasSubmit()`
- [`TaskEditor/isDirty.js`](../examples/kubejs/by_method/TaskEditor/isDirty.js) — `boolean isDirty()`
- [`TaskEditor/isHideWhenLocked.js`](../examples/kubejs/by_method/TaskEditor/isHideWhenLocked.js) — `boolean isHideWhenLocked()`
- [`TaskEditor/isSubmitConsume.js`](../examples/kubejs/by_method/TaskEditor/isSubmitConsume.js) — `boolean isSubmitConsume()`
- [`TaskEditor/setCompleteWhenAdvancement.js`](../examples/kubejs/by_method/TaskEditor/setCompleteWhenAdvancement.js) — `TaskEditor setCompleteWhenAdvancement(String advancementId)`
- [`TaskEditor/setCompleteWhenClick.js`](../examples/kubejs/by_method/TaskEditor/setCompleteWhenClick.js) — `TaskEditor setCompleteWhenClick()`
- [`TaskEditor/setCompleteWhenCondition.js`](../examples/kubejs/by_method/TaskEditor/setCompleteWhenCondition.js) — `TaskEditor setCompleteWhenCondition(String conditionId)`
- [`TaskEditor/setCompleteWhenTask.js`](../examples/kubejs/by_method/TaskEditor/setCompleteWhenTask.js) — `TaskEditor setCompleteWhenTask(String taskId)`
- [`TaskEditor/setCompleteWhenTasks.js`](../examples/kubejs/by_method/TaskEditor/setCompleteWhenTasks.js) — `TaskEditor setCompleteWhenTasks(List<String> taskIds, boolean requireAll)`
- [`TaskEditor/setDescription.js`](../examples/kubejs/by_method/TaskEditor/setDescription.js) — `TaskEditor setDescription(String text)`
- [`TaskEditor/setDescriptionComponent.js`](../examples/kubejs/by_method/TaskEditor/setDescriptionComponent.js) — `TaskEditor setDescriptionComponent(Component text)`
- [`TaskEditor/setHideWhenLocked.js`](../examples/kubejs/by_method/TaskEditor/setHideWhenLocked.js) — `TaskEditor setHideWhenLocked(boolean hideWhenLocked)`
- [`TaskEditor/setIcon.js`](../examples/kubejs/by_method/TaskEditor/setIcon.js) — `TaskEditor setIcon(String itemId)`
- [`TaskEditor/setIconStack.js`](../examples/kubejs/by_method/TaskEditor/setIconStack.js) — `TaskEditor setIconStack(ItemStack stack)`
- [`TaskEditor/setRequires.js`](../examples/kubejs/by_method/TaskEditor/setRequires.js) — `TaskEditor setRequires(List<String> taskIds)`
- [`TaskEditor/setRewardCommand.js`](../examples/kubejs/by_method/TaskEditor/setRewardCommand.js) — `TaskEditor setRewardCommand(String command)`
- [`TaskEditor/setRewardItems.js`](../examples/kubejs/by_method/TaskEditor/setRewardItems.js) — `TaskEditor setRewardItems(List<String> itemIds)`
- [`TaskEditor/setRewardXp.js`](../examples/kubejs/by_method/TaskEditor/setRewardXp.js) — `TaskEditor setRewardXp(int xp)`
- [`TaskEditor/setSubmitItem.js`](../examples/kubejs/by_method/TaskEditor/setSubmitItem.js) — `TaskEditor setSubmitItem(String itemId, int count)` / `TaskEditor setSubmitItem(String itemId, int count, boolean consume)`
- [`TaskEditor/setSubmitItems.js`](../examples/kubejs/by_method/TaskEditor/setSubmitItems.js) — `TaskEditor setSubmitItems(List<String> itemIds, int count, boolean consume)`
- [`TaskEditor/setSubmitStack.js`](../examples/kubejs/by_method/TaskEditor/setSubmitStack.js) — `TaskEditor setSubmitStack(ItemStack stack, int count)` / `TaskEditor setSubmitStack(ItemStack stack, int count, boolean consume)`
- [`TaskEditor/setSubmitTag.js`](../examples/kubejs/by_method/TaskEditor/setSubmitTag.js) — `TaskEditor setSubmitTag(String tagId, int count)` / `TaskEditor setSubmitTag(String tagId, int count, boolean consume)`
- [`TaskEditor/setTitle.js`](../examples/kubejs/by_method/TaskEditor/setTitle.js) — `TaskEditor setTitle(String text)`
- [`TaskEditor/setTitleComponent.js`](../examples/kubejs/by_method/TaskEditor/setTitleComponent.js) — `TaskEditor setTitleComponent(Component text)`

## TaskView（18 个方法）

- [`TaskView/getCompletionType.js`](../examples/kubejs/by_method/TaskView/getCompletionType.js) — `String getCompletionType()`
- [`TaskView/getCompletionValue.js`](../examples/kubejs/by_method/TaskView/getCompletionValue.js) — `String getCompletionValue()`
- [`TaskView/getDescription.js`](../examples/kubejs/by_method/TaskView/getDescription.js) — `String getDescription()`
- [`TaskView/getIconItem.js`](../examples/kubejs/by_method/TaskView/getIconItem.js) — `String getIconItem()`
- [`TaskView/getId.js`](../examples/kubejs/by_method/TaskView/getId.js) — `String getId()`
- [`TaskView/getRequires.js`](../examples/kubejs/by_method/TaskView/getRequires.js) — `List<String> getRequires()`
- [`TaskView/getRewardCommand.js`](../examples/kubejs/by_method/TaskView/getRewardCommand.js) — `String getRewardCommand()`
- [`TaskView/getRewardItems.js`](../examples/kubejs/by_method/TaskView/getRewardItems.js) — `List<String> getRewardItems()`
- [`TaskView/getRewardXp.js`](../examples/kubejs/by_method/TaskView/getRewardXp.js) — `int getRewardXp()`
- [`TaskView/getSubmitCount.js`](../examples/kubejs/by_method/TaskView/getSubmitCount.js) — `int getSubmitCount()`
- [`TaskView/getSubmitMode.js`](../examples/kubejs/by_method/TaskView/getSubmitMode.js) — `String getSubmitMode()`
- [`TaskView/getSubmitValue.js`](../examples/kubejs/by_method/TaskView/getSubmitValue.js) — `String getSubmitValue()`
- [`TaskView/getTitle.js`](../examples/kubejs/by_method/TaskView/getTitle.js) — `String getTitle()`
- [`TaskView/getUnlockConditions.js`](../examples/kubejs/by_method/TaskView/getUnlockConditions.js) — `List<String> getUnlockConditions()`
- [`TaskView/hasSubmit.js`](../examples/kubejs/by_method/TaskView/hasSubmit.js) — `boolean hasSubmit()`
- [`TaskView/isHideWhenLocked.js`](../examples/kubejs/by_method/TaskView/isHideWhenLocked.js) — `boolean isHideWhenLocked()`
- [`TaskView/isManualCompletion.js`](../examples/kubejs/by_method/TaskView/isManualCompletion.js) — `boolean isManualCompletion()`
- [`TaskView/isSubmitConsume.js`](../examples/kubejs/by_method/TaskView/isSubmitConsume.js) — `boolean isSubmitConsume()`

## ConditionContext（6 个方法）

- [`ConditionContext/getBookId.js`](../examples/kubejs/by_method/ConditionContext/getBookId.js) — `String getBookId()`
- [`ConditionContext/getCategoryId.js`](../examples/kubejs/by_method/ConditionContext/getCategoryId.js) — `String getCategoryId()`
- [`ConditionContext/getEntryId.js`](../examples/kubejs/by_method/ConditionContext/getEntryId.js) — `String getEntryId()`
- [`ConditionContext/getPageNumber.js`](../examples/kubejs/by_method/ConditionContext/getPageNumber.js) — `int getPageNumber()`
- [`ConditionContext/getType.js`](../examples/kubejs/by_method/ConditionContext/getType.js) — `String getType()`
- [`ConditionContext/hasPage.js`](../examples/kubejs/by_method/ConditionContext/hasPage.js) — `boolean hasPage()`

## ModonomiconBooks（16 个方法）

- [`ModonomiconBooks/addBook.js`](../examples/kubejs/by_method/ModonomiconBooks/addBook.js) — `void addBook(String bookIdRaw, Consumer<BookEditor> editor)`
- [`ModonomiconBooks/addCategory.js`](../examples/kubejs/by_method/ModonomiconBooks/addCategory.js) — `void addCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)`
- [`ModonomiconBooks/addEntry.js`](../examples/kubejs/by_method/ModonomiconBooks/addEntry.js) — `void addEntry(String bookIdRaw, String categoryIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)`
- [`ModonomiconBooks/defineBook.js`](../examples/kubejs/by_method/ModonomiconBooks/defineBook.js) — `void defineBook(String bookIdRaw, Consumer<BookEditor> editor)`
- [`ModonomiconBooks/getBook.js`](../examples/kubejs/by_method/ModonomiconBooks/getBook.js) — `BookView getBook(String bookId)`
- [`ModonomiconBooks/getBooks.js`](../examples/kubejs/by_method/ModonomiconBooks/getBooks.js) — `List<BookView> getBooks()`
- [`ModonomiconBooks/getCategories.js`](../examples/kubejs/by_method/ModonomiconBooks/getCategories.js) — `List<CategoryView> getCategories(String bookId)`
- [`ModonomiconBooks/getCategory.js`](../examples/kubejs/by_method/ModonomiconBooks/getCategory.js) — `CategoryView getCategory(String bookId, String categoryId)`
- [`ModonomiconBooks/getEntries.js`](../examples/kubejs/by_method/ModonomiconBooks/getEntries.js) — `List<EntryView> getEntries(String bookId, @Nullable String categoryId)`
- [`ModonomiconBooks/getEntry.js`](../examples/kubejs/by_method/ModonomiconBooks/getEntry.js) — `EntryView getEntry(String bookId, String entryId)`
- [`ModonomiconBooks/modifyBook.js`](../examples/kubejs/by_method/ModonomiconBooks/modifyBook.js) — `void modifyBook(String bookIdRaw, Consumer<BookEditor> editor)`
- [`ModonomiconBooks/modifyCategory.js`](../examples/kubejs/by_method/ModonomiconBooks/modifyCategory.js) — `void modifyCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)`
- [`ModonomiconBooks/modifyEntry.js`](../examples/kubejs/by_method/ModonomiconBooks/modifyEntry.js) — `void modifyEntry(String bookIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)`
- [`ModonomiconBooks/removeBook.js`](../examples/kubejs/by_method/ModonomiconBooks/removeBook.js) — `void removeBook(String bookIdRaw)`
- [`ModonomiconBooks/removeCategory.js`](../examples/kubejs/by_method/ModonomiconBooks/removeCategory.js) — `void removeCategory(String bookIdRaw, String categoryIdRaw)`
- [`ModonomiconBooks/removeEntry.js`](../examples/kubejs/by_method/ModonomiconBooks/removeEntry.js) — `void removeEntry(String bookIdRaw, String entryIdRaw)`

## BookEditor（27 个方法）

- [`BookEditor/getId.js`](../examples/kubejs/by_method/BookEditor/getId.js) — `String getId()`
- [`BookEditor/setAllowOpenBooksWithInvalidLinks.js`](../examples/kubejs/by_method/BookEditor/setAllowOpenBooksWithInvalidLinks.js) — `BookEditor setAllowOpenBooksWithInvalidLinks(boolean value)`
- [`BookEditor/setAutoAddReadConditions.js`](../examples/kubejs/by_method/BookEditor/setAutoAddReadConditions.js) — `BookEditor setAutoAddReadConditions(boolean value)`
- [`BookEditor/setBookContentTexture.js`](../examples/kubejs/by_method/BookEditor/setBookContentTexture.js) — `BookEditor setBookContentTexture(String texture)`
- [`BookEditor/setBookOverviewTexture.js`](../examples/kubejs/by_method/BookEditor/setBookOverviewTexture.js) — `BookEditor setBookOverviewTexture(String texture)`
- [`BookEditor/setCategoryButtonIconScale.js`](../examples/kubejs/by_method/BookEditor/setCategoryButtonIconScale.js) — `BookEditor setCategoryButtonIconScale(float scale)`
- [`BookEditor/setCraftingTexture.js`](../examples/kubejs/by_method/BookEditor/setCraftingTexture.js) — `BookEditor setCraftingTexture(String texture)`
- [`BookEditor/setCreativeTab.js`](../examples/kubejs/by_method/BookEditor/setCreativeTab.js) — `BookEditor setCreativeTab(String creativeTab)`
- [`BookEditor/setCustomBookItem.js`](../examples/kubejs/by_method/BookEditor/setCustomBookItem.js) — `BookEditor setCustomBookItem(String itemId)`
- [`BookEditor/setDefaultTextColor.js`](../examples/kubejs/by_method/BookEditor/setDefaultTextColor.js) — `BookEditor setDefaultTextColor(int argb)`
- [`BookEditor/setDefaultTitleColor.js`](../examples/kubejs/by_method/BookEditor/setDefaultTitleColor.js) — `BookEditor setDefaultTitleColor(int argb)`
- [`BookEditor/setDescription.js`](../examples/kubejs/by_method/BookEditor/setDescription.js) — `BookEditor setDescription(String description)`
- [`BookEditor/setDisplayMode.js`](../examples/kubejs/by_method/BookEditor/setDisplayMode.js) — `BookEditor setDisplayMode(String mode)`
- [`BookEditor/setFont.js`](../examples/kubejs/by_method/BookEditor/setFont.js) — `BookEditor setFont(String fontId)`
- [`BookEditor/setFrameTexture.js`](../examples/kubejs/by_method/BookEditor/setFrameTexture.js) — `BookEditor setFrameTexture(String texture)`
- [`BookEditor/setGenerateBookItem.js`](../examples/kubejs/by_method/BookEditor/setGenerateBookItem.js) — `BookEditor setGenerateBookItem(boolean generate)`
- [`BookEditor/setModel.js`](../examples/kubejs/by_method/BookEditor/setModel.js) — `BookEditor setModel(String model)`
- [`BookEditor/setName.js`](../examples/kubejs/by_method/BookEditor/setName.js) — `BookEditor setName(String name)`
- [`BookEditor/setPageDisplayMode.js`](../examples/kubejs/by_method/BookEditor/setPageDisplayMode.js) — `BookEditor setPageDisplayMode(String mode)`
- [`BookEditor/setSinglePageTexture.js`](../examples/kubejs/by_method/BookEditor/setSinglePageTexture.js) — `BookEditor setSinglePageTexture(String texture)`
- [`BookEditor/setTextOffsetHeight.js`](../examples/kubejs/by_method/BookEditor/setTextOffsetHeight.js) — `BookEditor setTextOffsetHeight(int height)`
- [`BookEditor/setTextOffsetWidth.js`](../examples/kubejs/by_method/BookEditor/setTextOffsetWidth.js) — `BookEditor setTextOffsetWidth(int width)`
- [`BookEditor/setTextOffsetX.js`](../examples/kubejs/by_method/BookEditor/setTextOffsetX.js) — `BookEditor setTextOffsetX(int x)`
- [`BookEditor/setTextOffsetY.js`](../examples/kubejs/by_method/BookEditor/setTextOffsetY.js) — `BookEditor setTextOffsetY(int y)`
- [`BookEditor/setTextOffsets.js`](../examples/kubejs/by_method/BookEditor/setTextOffsets.js) — `BookEditor setTextOffsets(int x, int y, int width, int height)`
- [`BookEditor/setTooltip.js`](../examples/kubejs/by_method/BookEditor/setTooltip.js) — `BookEditor setTooltip(String tooltip)`
- [`BookEditor/setTurnPageSound.js`](../examples/kubejs/by_method/BookEditor/setTurnPageSound.js) — `BookEditor setTurnPageSound(String soundId)`

## CategoryEditor（18 个方法）

- [`CategoryEditor/clearEntryToOpen.js`](../examples/kubejs/by_method/CategoryEditor/clearEntryToOpen.js) — `CategoryEditor clearEntryToOpen()`
- [`CategoryEditor/getCondition.js`](../examples/kubejs/by_method/CategoryEditor/getCondition.js) — `BookCondition getCondition()`
- [`CategoryEditor/getId.js`](../examples/kubejs/by_method/CategoryEditor/getId.js) — `String getId()`
- [`CategoryEditor/getName.js`](../examples/kubejs/by_method/CategoryEditor/getName.js) — `String getName()`
- [`CategoryEditor/setBackground.js`](../examples/kubejs/by_method/CategoryEditor/setBackground.js) — `CategoryEditor setBackground(String texture)`
- [`CategoryEditor/setBackgroundSize.js`](../examples/kubejs/by_method/CategoryEditor/setBackgroundSize.js) — `CategoryEditor setBackgroundSize(int width, int height)`
- [`CategoryEditor/setBackgroundTextureZoomMultiplier.js`](../examples/kubejs/by_method/CategoryEditor/setBackgroundTextureZoomMultiplier.js) — `CategoryEditor setBackgroundTextureZoomMultiplier(float multiplier)`
- [`CategoryEditor/setDescription.js`](../examples/kubejs/by_method/CategoryEditor/setDescription.js) — `CategoryEditor setDescription(String description)`
- [`CategoryEditor/setDisplayMode.js`](../examples/kubejs/by_method/CategoryEditor/setDisplayMode.js) — `CategoryEditor setDisplayMode(String mode)`
- [`CategoryEditor/setEntryTextures.js`](../examples/kubejs/by_method/CategoryEditor/setEntryTextures.js) — `CategoryEditor setEntryTextures(String texture)`
- [`CategoryEditor/setEntryToOpen.js`](../examples/kubejs/by_method/CategoryEditor/setEntryToOpen.js) — `CategoryEditor setEntryToOpen(String entryId)`
- [`CategoryEditor/setIconItem.js`](../examples/kubejs/by_method/CategoryEditor/setIconItem.js) — `CategoryEditor setIconItem(String itemId)`
- [`CategoryEditor/setIconTexture.js`](../examples/kubejs/by_method/CategoryEditor/setIconTexture.js) — `CategoryEditor setIconTexture(String texture, int width, int height)`
- [`CategoryEditor/setMaxScroll.js`](../examples/kubejs/by_method/CategoryEditor/setMaxScroll.js) — `CategoryEditor setMaxScroll(int x, int y)`
- [`CategoryEditor/setName.js`](../examples/kubejs/by_method/CategoryEditor/setName.js) — `CategoryEditor setName(String name)`
- [`CategoryEditor/setOpenEntryToOpenOnlyOnce.js`](../examples/kubejs/by_method/CategoryEditor/setOpenEntryToOpenOnlyOnce.js) — `CategoryEditor setOpenEntryToOpenOnlyOnce(boolean value)`
- [`CategoryEditor/setShowCategoryButton.js`](../examples/kubejs/by_method/CategoryEditor/setShowCategoryButton.js) — `CategoryEditor setShowCategoryButton(boolean show)`
- [`CategoryEditor/setSortNumber.js`](../examples/kubejs/by_method/CategoryEditor/setSortNumber.js) — `CategoryEditor setSortNumber(int sortNumber)`

## EntryEditor（29 个方法）

- [`EntryEditor/addEmptyPage.js`](../examples/kubejs/by_method/EntryEditor/addEmptyPage.js) — `EntryEditor addEmptyPage(Consumer<PageEditor> config)`
- [`EntryEditor/addImagePage.js`](../examples/kubejs/by_method/EntryEditor/addImagePage.js) — `EntryEditor addImagePage(Consumer<PageEditor> config)`
- [`EntryEditor/addPageJson.js`](../examples/kubejs/by_method/EntryEditor/addPageJson.js) — `EntryEditor addPageJson(String pageJson)`
- [`EntryEditor/addSpotlightPage.js`](../examples/kubejs/by_method/EntryEditor/addSpotlightPage.js) — `EntryEditor addSpotlightPage(Consumer<PageEditor> config)`
- [`EntryEditor/addTaskPage.js`](../examples/kubejs/by_method/EntryEditor/addTaskPage.js) — `EntryEditor addTaskPage(Consumer<PageEditor> config)`
- [`EntryEditor/addTextPage.js`](../examples/kubejs/by_method/EntryEditor/addTextPage.js) — `EntryEditor addTextPage(Consumer<PageEditor> config)`
- [`EntryEditor/clearPages.js`](../examples/kubejs/by_method/EntryEditor/clearPages.js) — `EntryEditor clearPages()`
- [`EntryEditor/clearParents.js`](../examples/kubejs/by_method/EntryEditor/clearParents.js) — `EntryEditor clearParents()`
- [`EntryEditor/editPage.js`](../examples/kubejs/by_method/EntryEditor/editPage.js) — `EntryEditor editPage(int index, Consumer<PageEditor> config)`
- [`EntryEditor/getCondition.js`](../examples/kubejs/by_method/EntryEditor/getCondition.js) — `BookCondition getCondition()`
- [`EntryEditor/getId.js`](../examples/kubejs/by_method/EntryEditor/getId.js) — `String getId()`
- [`EntryEditor/getName.js`](../examples/kubejs/by_method/EntryEditor/getName.js) — `String getName()`
- [`EntryEditor/getPageCount.js`](../examples/kubejs/by_method/EntryEditor/getPageCount.js) — `int getPageCount()`
- [`EntryEditor/getPageTypes.js`](../examples/kubejs/by_method/EntryEditor/getPageTypes.js) — `List<String> getPageTypes()`
- [`EntryEditor/insertPage.js`](../examples/kubejs/by_method/EntryEditor/insertPage.js) — `EntryEditor insertPage(int index, String pageJson)`
- [`EntryEditor/removePage.js`](../examples/kubejs/by_method/EntryEditor/removePage.js) — `EntryEditor removePage(int index)`
- [`EntryEditor/setBackgroundIndices.js`](../examples/kubejs/by_method/EntryEditor/setBackgroundIndices.js) — `EntryEditor setBackgroundIndices(int u, int v)`
- [`EntryEditor/setDescription.js`](../examples/kubejs/by_method/EntryEditor/setDescription.js) — `EntryEditor setDescription(String description)`
- [`EntryEditor/setHideWhileLocked.js`](../examples/kubejs/by_method/EntryEditor/setHideWhileLocked.js) — `EntryEditor setHideWhileLocked(boolean value)`
- [`EntryEditor/setIconItem.js`](../examples/kubejs/by_method/EntryEditor/setIconItem.js) — `EntryEditor setIconItem(String itemId)`
- [`EntryEditor/setIconTexture.js`](../examples/kubejs/by_method/EntryEditor/setIconTexture.js) — `EntryEditor setIconTexture(String texture, int width, int height)`
- [`EntryEditor/setName.js`](../examples/kubejs/by_method/EntryEditor/setName.js) — `EntryEditor setName(String name)`
- [`EntryEditor/setParent.js`](../examples/kubejs/by_method/EntryEditor/setParent.js) — `EntryEditor setParent(String parentEntryId)`
- [`EntryEditor/setParents.js`](../examples/kubejs/by_method/EntryEditor/setParents.js) — `EntryEditor setParents(List<String> parentEntryIds)`
- [`EntryEditor/setPosition.js`](../examples/kubejs/by_method/EntryEditor/setPosition.js) — `EntryEditor setPosition(int x, int y)`
- [`EntryEditor/setShowWhenAnyParentUnlocked.js`](../examples/kubejs/by_method/EntryEditor/setShowWhenAnyParentUnlocked.js) — `EntryEditor setShowWhenAnyParentUnlocked(boolean value)`
- [`EntryEditor/setSortNumber.js`](../examples/kubejs/by_method/EntryEditor/setSortNumber.js) — `EntryEditor setSortNumber(int sortNumber)`
- [`EntryEditor/setX.js`](../examples/kubejs/by_method/EntryEditor/setX.js) — `EntryEditor setX(int x)`
- [`EntryEditor/setY.js`](../examples/kubejs/by_method/EntryEditor/setY.js) — `EntryEditor setY(int y)`

## PageEditor（18 个方法）

- [`PageEditor/addTask.js`](../examples/kubejs/by_method/PageEditor/addTask.js) — `PageEditor addTask(String taskId, Consumer<TaskEditor> config)`
- [`PageEditor/clearTasks.js`](../examples/kubejs/by_method/PageEditor/clearTasks.js) — `PageEditor clearTasks()`
- [`PageEditor/editTask.js`](../examples/kubejs/by_method/PageEditor/editTask.js) — `PageEditor editTask(int index, Consumer<TaskEditor> config)`
- [`PageEditor/getAnchor.js`](../examples/kubejs/by_method/PageEditor/getAnchor.js) — `String getAnchor()`
- [`PageEditor/getCondition.js`](../examples/kubejs/by_method/PageEditor/getCondition.js) — `BookCondition getCondition()`
- [`PageEditor/getTaskCount.js`](../examples/kubejs/by_method/PageEditor/getTaskCount.js) — `int getTaskCount()`
- [`PageEditor/getType.js`](../examples/kubejs/by_method/PageEditor/getType.js) — `String getType()`
- [`PageEditor/removeTask.js`](../examples/kubejs/by_method/PageEditor/removeTask.js) — `PageEditor removeTask(int index)`
- [`PageEditor/setAnchor.js`](../examples/kubejs/by_method/PageEditor/setAnchor.js) — `PageEditor setAnchor(String anchor)`
- [`PageEditor/setBorder.js`](../examples/kubejs/by_method/PageEditor/setBorder.js) — `PageEditor setBorder(boolean border)`
- [`PageEditor/setEditorId.js`](../examples/kubejs/by_method/PageEditor/setEditorId.js) — `PageEditor setEditorId(String editorId)`
- [`PageEditor/setImages.js`](../examples/kubejs/by_method/PageEditor/setImages.js) — `PageEditor setImages(List<String> imageIds)`
- [`PageEditor/setShowTitleSeparator.js`](../examples/kubejs/by_method/PageEditor/setShowTitleSeparator.js) — `PageEditor setShowTitleSeparator(boolean value)`
- [`PageEditor/setSpotlightItem.js`](../examples/kubejs/by_method/PageEditor/setSpotlightItem.js) — `PageEditor setSpotlightItem(String itemId)`
- [`PageEditor/setText.js`](../examples/kubejs/by_method/PageEditor/setText.js) — `PageEditor setText(String text)`
- [`PageEditor/setTitle.js`](../examples/kubejs/by_method/PageEditor/setTitle.js) — `PageEditor setTitle(String title)`
- [`PageEditor/setUseLegacyRendering.js`](../examples/kubejs/by_method/PageEditor/setUseLegacyRendering.js) — `PageEditor setUseLegacyRendering(boolean value)`
- [`PageEditor/setUseMarkdownTitle.js`](../examples/kubejs/by_method/PageEditor/setUseMarkdownTitle.js) — `PageEditor setUseMarkdownTitle(boolean value)`

## BaseEditor（13 个方法）

- [`BaseEditor/clearCondition.js`](../examples/kubejs/by_method/BaseEditor/clearCondition.js) — `BaseEditor clearCondition()`
- [`BaseEditor/getCondition.js`](../examples/kubejs/by_method/BaseEditor/getCondition.js) — `abstract BookCondition getCondition()`
- [`BaseEditor/getContextId.js`](../examples/kubejs/by_method/BaseEditor/getContextId.js) — `String getContextId()`
- [`BaseEditor/setConditionAdvancement.js`](../examples/kubejs/by_method/BaseEditor/setConditionAdvancement.js) — `BaseEditor setConditionAdvancement(String advancementId)`
- [`BaseEditor/setConditionAllTasksCompleted.js`](../examples/kubejs/by_method/BaseEditor/setConditionAllTasksCompleted.js) — `BaseEditor setConditionAllTasksCompleted(List<String> taskIds)`
- [`BaseEditor/setConditionAnyTasksCompleted.js`](../examples/kubejs/by_method/BaseEditor/setConditionAnyTasksCompleted.js) — `BaseEditor setConditionAnyTasksCompleted(List<String> taskIds)`
- [`BaseEditor/setConditionEntryRead.js`](../examples/kubejs/by_method/BaseEditor/setConditionEntryRead.js) — `BaseEditor setConditionEntryRead(String entryId)`
- [`BaseEditor/setConditionEntryUnlocked.js`](../examples/kubejs/by_method/BaseEditor/setConditionEntryUnlocked.js) — `BaseEditor setConditionEntryUnlocked(String entryId)`
- [`BaseEditor/setConditionJson.js`](../examples/kubejs/by_method/BaseEditor/setConditionJson.js) — `BaseEditor setConditionJson(String conditionJson)`
- [`BaseEditor/setConditionKjs.js`](../examples/kubejs/by_method/BaseEditor/setConditionKjs.js) — `BaseEditor setConditionKjs(String conditionId)`
- [`BaseEditor/setConditionModLoaded.js`](../examples/kubejs/by_method/BaseEditor/setConditionModLoaded.js) — `BaseEditor setConditionModLoaded(String modId)`
- [`BaseEditor/setConditionTaskCompleted.js`](../examples/kubejs/by_method/BaseEditor/setConditionTaskCompleted.js) — `BaseEditor setConditionTaskCompleted(String taskId)`
- [`BaseEditor/setConditionTrue.js`](../examples/kubejs/by_method/BaseEditor/setConditionTrue.js) — `BaseEditor setConditionTrue()`

## BookView（4 个方法）

- [`BookView/getCategoryIds.js`](../examples/kubejs/by_method/BookView/getCategoryIds.js) — `List<String> getCategoryIds()`
- [`BookView/getId.js`](../examples/kubejs/by_method/BookView/getId.js) — `String getId()`
- [`BookView/getName.js`](../examples/kubejs/by_method/BookView/getName.js) — `String getName()`
- [`BookView/getTooltip.js`](../examples/kubejs/by_method/BookView/getTooltip.js) — `String getTooltip()`

## CategoryView（4 个方法）

- [`CategoryView/getEntryIds.js`](../examples/kubejs/by_method/CategoryView/getEntryIds.js) — `List<String> getEntryIds()`
- [`CategoryView/getId.js`](../examples/kubejs/by_method/CategoryView/getId.js) — `String getId()`
- [`CategoryView/getName.js`](../examples/kubejs/by_method/CategoryView/getName.js) — `String getName()`
- [`CategoryView/getSortNumber.js`](../examples/kubejs/by_method/CategoryView/getSortNumber.js) — `int getSortNumber()`

## EntryView（8 个方法）

- [`EntryView/getCategoryId.js`](../examples/kubejs/by_method/EntryView/getCategoryId.js) — `String getCategoryId()`
- [`EntryView/getDescription.js`](../examples/kubejs/by_method/EntryView/getDescription.js) — `String getDescription()`
- [`EntryView/getId.js`](../examples/kubejs/by_method/EntryView/getId.js) — `String getId()`
- [`EntryView/getName.js`](../examples/kubejs/by_method/EntryView/getName.js) — `String getName()`
- [`EntryView/getPageTypes.js`](../examples/kubejs/by_method/EntryView/getPageTypes.js) — `List<String> getPageTypes()`
- [`EntryView/getSortNumber.js`](../examples/kubejs/by_method/EntryView/getSortNumber.js) — `int getSortNumber()`
- [`EntryView/getX.js`](../examples/kubejs/by_method/EntryView/getX.js) — `int getX()`
- [`EntryView/getY.js`](../examples/kubejs/by_method/EntryView/getY.js) — `int getY()`

