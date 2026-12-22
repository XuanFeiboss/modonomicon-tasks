// ============================================================================
// 示例方法：ModonomiconTasks.setProgress
// 方法签名：
//   boolean setProgress(ServerPlayer player, String taskId, int value)
//   boolean setProgress(ServerPlayer player, String taskId, int value, boolean grantRewards)
// 作用：设置任务提交进度（两种重载）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.setProgress
PlayerEvents.loggedIn(event => {
    const player = event.player;

    // 重载 1：默认 grantRewards = true
    ModonomiconTasks.setProgress(player, 'modonomicon_tasks:gather_logs', 2);

    // 重载 2：显式传入 grantRewards
    ModonomiconTasks.setProgress(player, 'modonomicon_tasks:gather_logs', 4, true);
});
