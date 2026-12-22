// ============================================================================
// 示例方法：TaskView.getUnlockConditions
// 方法签名：
//   List<String> getUnlockConditions()
// 作用：读取 TaskView 的附加 KJS 解锁条件 ID 列表。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskView.getUnlockConditions
PlayerEvents.loggedIn(event => {
    // 前置上下文：取一个内置任务作为 TaskView 对象
    const task = ModonomiconTasks.getTask('modonomicon_tasks:gather_logs');
    if (!task) {
        console.info('[示例 TaskView.getUnlockConditions] 未找到 modonomicon_tasks:gather_logs');
        return;
    }

    // ★ 本文件演示的方法
    console.info('[示例 TaskView.getUnlockConditions] ' + task.getUnlockConditions());
});
