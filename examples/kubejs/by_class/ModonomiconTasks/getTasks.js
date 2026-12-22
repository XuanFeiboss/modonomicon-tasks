// ============================================================================
// 示例方法：ModonomiconTasks.getTasks
// 方法签名：
//   List<TaskView> getTasks()
// 作用：查询当前已加载的全部任务，返回 TaskView 列表。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.getTasks
PlayerEvents.loggedIn(event => {
    const player = event.player;

    const tasks = ModonomiconTasks.getTasks();
    console.info('[示例 getTasks] 任务数量=' + tasks.size());
});
