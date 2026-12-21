// ============================================================================
// Modonomicon Tasks — KubeJS 全 API 示例（任务 / 条件 / 玩家操作）
//
// 适用环境：Minecraft 1.21.1 / NeoForge / KubeJS 2101 / Modonomicon Tasks 1.1.4+
// 放置位置：kubejs/server_scripts/01_modonomicon_tasks_full_api.js
//
// 覆盖内容：
//   - ModonomiconTasks 全部公开方法（含重载）
//   - TaskEditor 全部 getter + modifyTask 常用 setter
//   - TaskView 全部只读 getter
//   - ConditionContext 全部只读 getter
//   - TaskEditor 的全部 setter 重载（提交 / 解锁 / 完成 / 奖励等）在配套的
//     02_modonomicon_books_full_api.js 自定义任务页 addTask/editTask 中演示
//
// 说明：
//   - 玩家写操作集中在 ENABLE_PLAYER_OPERATION_EXAMPLES 开关内，默认 false，
//     避免玩家登录时自动改动任务进度；需要观察效果时改成 true。
//   - 书页/条目的条件方法在配套的 02 号书籍示例中演示。
// ============================================================================

const ENABLE_PLAYER_OPERATION_EXAMPLES = false;

// ----------------------------------------------------------------------------
// 1. 注册 KubeJS 条件（两种重载 + 注册表查询 + 注销）
// ----------------------------------------------------------------------------

// 1.1 带 tooltip 和 ConditionContext 的重载
ModonomiconTasks.registerCondition('kjsdemo:task_level_ten', '需要 10 级经验（KJS 条件示例）', (player, ctx) => {
    // ConditionContext 全部 getter
    const ctxType = ctx.getType();
    const ctxBookId = ctx.getBookId();
    const ctxCategoryId = ctx.getCategoryId();
    const ctxEntryId = ctx.getEntryId();
    const ctxPageNumber = ctx.getPageNumber();
    const ctxHasPage = ctx.hasPage();

    console.info('[KJS-Tasks-AllAPI] ConditionContext: type=' + ctxType
        + ', bookId=' + ctxBookId
        + ', categoryId=' + ctxCategoryId
        + ', entryId=' + ctxEntryId
        + ', pageNumber=' + ctxPageNumber
        + ', hasPage=' + ctxHasPage);

    return player.experienceLevel >= 10;
});

// 1.2 只接收玩家的简写重载
ModonomiconTasks.registerCondition('kjsdemo:task_creative_only', player => player.isCreative());

// 1.3 临时条件：演示 hasCondition / getConditions / unregisterCondition
ModonomiconTasks.registerCondition('kjsdemo:task_temp_condition', '临时条件（会被注销）', (player, ctx) => true);
console.info('[KJS-Tasks-AllAPI] hasCondition(kjsdemo:task_temp_condition)='
    + ModonomiconTasks.hasCondition('kjsdemo:task_temp_condition'));
console.info('[KJS-Tasks-AllAPI] getConditions()=' + ModonomiconTasks.getConditions());
console.info('[KJS-Tasks-AllAPI] unregisterCondition(kjsdemo:task_temp_condition)='
    + ModonomiconTasks.unregisterCondition('kjsdemo:task_temp_condition'));
console.info('[KJS-Tasks-AllAPI] hasCondition after unregister='
    + ModonomiconTasks.hasCondition('kjsdemo:task_temp_condition'));

// ----------------------------------------------------------------------------
// 2. 日志辅助函数：一次性调用 TaskEditor / TaskView 的全部 getter
// ----------------------------------------------------------------------------

function logTaskEditorSnapshot(tag, task) {
    // TaskEditor 全部 getter（会在修改前、修改后分别调用）
    console.info('[' + tag + '] id=' + task.getId()
        + ', title=' + task.getTitle()
        + ', description=' + task.getDescription()
        + ', hasSubmit=' + task.hasSubmit()
        + ', submitCount=' + task.getSubmitCount()
        + ', submitConsume=' + task.isSubmitConsume()
        + ', requires=' + task.getRequires()
        + ', unlockConditions=' + task.getUnlockConditions()
        + ', rewardXp=' + task.getRewardXp()
        + ', rewardCommand=' + task.getRewardCommand()
        + ', hideWhenLocked=' + task.isHideWhenLocked()
        + ', dirty=' + task.isDirty());
}

function logTaskViewSnapshot(tag, task) {
    // TaskView 全部只读 getter
    console.info('[' + tag + '] id=' + task.getId()
        + ', title=' + task.getTitle()
        + ', description=' + task.getDescription()
        + ', iconItem=' + task.getIconItem()
        + ', hasSubmit=' + task.hasSubmit()
        + ', submitMode=' + task.getSubmitMode()
        + ', submitValue=' + task.getSubmitValue()
        + ', submitCount=' + task.getSubmitCount()
        + ', submitConsume=' + task.isSubmitConsume()
        + ', requires=' + task.getRequires()
        + ', unlockConditions=' + task.getUnlockConditions()
        + ', completionType=' + task.getCompletionType()
        + ', completionValue=' + task.getCompletionValue()
        + ', manualCompletion=' + task.isManualCompletion()
        + ', hideWhenLocked=' + task.isHideWhenLocked()
        + ', rewardItems=' + task.getRewardItems()
        + ', rewardXp=' + task.getRewardXp()
        + ', rewardCommand=' + task.getRewardCommand());
}

// ----------------------------------------------------------------------------
// 3. 修改已有任务：modifyTask + TaskEditor getter / 常用 setter
//    （TaskEditor 全部 setter 重载见 02_modonomicon_books_full_api.js）
// ----------------------------------------------------------------------------

ModonomiconTasks.modifyTask('modonomicon_tasks:gather_logs', task => {
    logTaskEditorSnapshot('modifyTask gather_logs before', task);

    task.setTitle('采集原木（KJS 全 API 示例）');
    task.setDescription('收集 **8 个橡木原木**。该任务由 KubeJS 的 modifyTask 回调修改。');
    task.setSubmitItem('minecraft:oak_log', 8, true);
    task.setRewardXp(5);

    logTaskEditorSnapshot('modifyTask gather_logs after', task);
});

// 回调传 null 时不登记修改，返回 false
console.info('[KJS-Tasks-AllAPI] modifyTask with null callback='
    + ModonomiconTasks.modifyTask('modonomicon_tasks:planks', null));

// ----------------------------------------------------------------------------
// 4. 玩家登录后演示查询方法、TaskView 全部 getter，以及可选的玩家操作
//    注意：ModonomiconBooks 的书籍操作是排队到书数据构建后执行的，
//    因此新书/新任务的查询放在登录事件里做，而不是脚本顶层立即查询。
// ----------------------------------------------------------------------------

PlayerEvents.loggedIn(event => {
    const player = event.player;

    // 4.1 ModonomiconTasks 查询方法
    const taskList = ModonomiconTasks.getTasks();
    console.info('[KJS-Tasks-AllAPI] getTasks().size()=' + taskList.size()
        + ', getTaskCount()=' + ModonomiconTasks.getTaskCount()
        + ', hasTask(gather_logs)=' + ModonomiconTasks.hasTask('modonomicon_tasks:gather_logs'));

    const gatherLogs = ModonomiconTasks.getTask('modonomicon_tasks:gather_logs');
    if (gatherLogs) {
        logTaskViewSnapshot('TaskView gather_logs', gatherLogs);
    }

    // 4.2 条件注册表查询
    console.info('[KJS-Tasks-AllAPI] hasCondition(kjsdemo:task_level_ten)='
        + ModonomiconTasks.hasCondition('kjsdemo:task_level_ten')
        + ', all conditions=' + ModonomiconTasks.getConditions());

    // 4.3 玩家任务操作（默认关闭，避免登录即改动存档；需要时把开关改为 true）
    if (ENABLE_PLAYER_OPERATION_EXAMPLES) {
        const taskId = 'modonomicon_tasks:gather_logs';

        // 只读查询
        console.info('[KJS-Tasks-AllAPI] isCompleted=' + ModonomiconTasks.isCompleted(player, taskId));
        console.info('[KJS-Tasks-AllAPI] getProgress=' + ModonomiconTasks.getProgress(player, taskId));
        console.info('[KJS-Tasks-AllAPI] isAvailable=' + ModonomiconTasks.isAvailable(player, taskId));

        // complete 的两个重载
        ModonomiconTasks.complete(player, taskId);
        ModonomiconTasks.complete(player, taskId, true);

        // reset
        ModonomiconTasks.reset(player, taskId);

        // setProgress 的两个重载
        ModonomiconTasks.setProgress(player, taskId, 1);
        ModonomiconTasks.setProgress(player, taskId, 2, true);

        // addProgress 的两个重载
        ModonomiconTasks.addProgress(player, taskId, 1);
        ModonomiconTasks.addProgress(player, taskId, 1, false);

        // removeProgress 的两个重载
        ModonomiconTasks.removeProgress(player, taskId, 1);
        ModonomiconTasks.removeProgress(player, taskId, 1, false);

        // 重新评估与同步
        ModonomiconTasks.evaluate(player);
        ModonomiconTasks.refresh(player);
        ModonomiconTasks.refreshAll();

        console.info('[KJS-Tasks-AllAPI] 玩家任务操作示例已全部执行');
    }
});