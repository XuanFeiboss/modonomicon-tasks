// ============================================================================
// 示例方法：ModonomiconTasks.removeProgress
// 方法签名：
//   boolean removeProgress(ServerPlayer player, String taskId, int delta)
//   boolean removeProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards)
// 作用：减少任务提交进度（两种重载）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.removeProgress
PlayerEvents.loggedIn(event => {
    const player = event.player;

    // 重载 1：默认 grantRewards = true
    ModonomiconTasks.removeProgress(player, 'modonomicon_tasks:gather_logs', 1);

    // 重载 2：显式传入 grantRewards
    ModonomiconTasks.removeProgress(player, 'modonomicon_tasks:gather_logs', 1, false);
});
