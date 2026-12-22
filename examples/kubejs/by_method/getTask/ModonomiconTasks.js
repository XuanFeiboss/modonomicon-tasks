// ============================================================================
// 示例方法：ModonomiconTasks.getTask
// 方法签名：
//   TaskView getTask(String taskId)
// 作用：按 ID 查询单个任务，返回 TaskView 或 null。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.getTask
PlayerEvents.loggedIn(event => {
    const player = event.player;

    const task = ModonomiconTasks.getTask('modonomicon_tasks:gather_logs');
    if (task) {
        console.info('[示例 getTask] ' + task.getId() + ' -> ' + task.getTitle());
    }
});
