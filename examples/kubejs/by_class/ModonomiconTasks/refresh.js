// ============================================================================
// 示例方法：ModonomiconTasks.refresh
// 方法签名：
//   void refresh(ServerPlayer player)
// 作用：重新评估自动完成条件并强制同步任务/解锁状态。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.refresh
PlayerEvents.loggedIn(event => {
    const player = event.player;

    ModonomiconTasks.refresh(player);
});
