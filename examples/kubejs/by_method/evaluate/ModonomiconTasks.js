// ============================================================================
// 示例方法：ModonomiconTasks.evaluate
// 方法签名：
//   void evaluate(ServerPlayer player)
// 作用：重新评估玩家的自动完成任务条件。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.evaluate
PlayerEvents.loggedIn(event => {
    const player = event.player;

    ModonomiconTasks.evaluate(player);
});
