// ============================================================================
// 示例方法：ModonomiconTasks.complete
// 方法签名：
//   boolean complete(ServerPlayer player, String taskId)
//   boolean complete(ServerPlayer player, String taskId, boolean grantRewards)
// 作用：直接完成指定任务并发放奖励（两种重载）。
// 说明：玩家登录时会实际完成任务并发放奖励；如只想看代码，可在测试存档使用。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.complete
PlayerEvents.loggedIn(event => {
    const player = event.player;

    // 重载 1：默认 grantRewards = true
    const r1 = ModonomiconTasks.complete(player, 'modonomicon_tasks:gather_logs');

    // 重载 2：显式传入 grantRewards
    const r2 = ModonomiconTasks.complete(player, 'modonomicon_tasks:gather_logs', true);

    console.info('[示例 complete] 重载1=' + r1 + ', 重载2=' + r2 + '（已完成的任务再次调用返回 false）');
});
