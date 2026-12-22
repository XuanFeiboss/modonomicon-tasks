// ============================================================================
// 示例方法：ModonomiconTasks.getTaskCount
// 方法签名：
//   int getTaskCount()
// 作用：返回当前已加载任务总数。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.getTaskCount
PlayerEvents.loggedIn(event => {
    const player = event.player;

    console.info('[示例 getTaskCount] ' + ModonomiconTasks.getTaskCount());
});
