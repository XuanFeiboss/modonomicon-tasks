// ============================================================================
// 示例方法：ModonomiconTasks.reset
// 方法签名：
//   boolean reset(ServerPlayer player, String taskId)
// 作用：重置玩家指定任务的完成状态与提交进度。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.reset
PlayerEvents.loggedIn(event => {
    const player = event.player;

    const ok = ModonomiconTasks.reset(player, 'modonomicon_tasks:gather_logs');
    console.info('[示例 reset] ' + ok);
});
