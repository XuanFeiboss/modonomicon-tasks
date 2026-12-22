// ============================================================================
// 示例方法：ModonomiconTasks.refreshAll
// 方法签名：
//   void refreshAll()
// 作用：对所有在线玩家执行一遍 refresh。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.refreshAll
PlayerEvents.loggedIn(event => {
    const player = event.player;

    ModonomiconTasks.refreshAll();
});
