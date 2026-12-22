// ============================================================================
// 示例方法：ModonomiconTasks.hasTask
// 方法签名：
//   boolean hasTask(String taskId)
// 作用：判断指定任务 ID 是否已加载。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.hasTask
PlayerEvents.loggedIn(event => {
    const player = event.player;

    const exists = ModonomiconTasks.hasTask('modonomicon_tasks:gather_logs');
    console.info('[示例 hasTask] ' + exists);
});
