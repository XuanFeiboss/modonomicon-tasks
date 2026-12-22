// ============================================================================
// 示例方法：ModonomiconTasks.isAvailable
// 方法签名：
//   boolean isAvailable(ServerPlayer player, String taskId)
// 作用：判断任务对玩家是否已解锁。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.isAvailable
PlayerEvents.loggedIn(event => {
    const player = event.player;

    const available = ModonomiconTasks.isAvailable(player, 'modonomicon_tasks:gather_logs');
    console.info('[示例 isAvailable] ' + available);
});
