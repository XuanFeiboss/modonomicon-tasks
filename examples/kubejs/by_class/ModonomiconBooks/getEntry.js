// ============================================================================
// 示例方法：ModonomiconBooks.getEntry
// 方法签名：
//   EntryView getEntry(String bookId, String entryId)
// 作用：按条目 ID 查询条目，返回 EntryView 或 null。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例查询内置示例书 modonomicon_tasks:guide。
//       带「前置上下文」的调用用于在玩家登录事件中查询内置示例书。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getEntry
    const player = event.player;

    const entry = ModonomiconBooks.getEntry('modonomicon_tasks:guide', 'modonomicon_tasks:basics/first_steps');
    if (entry) {
        console.info('[示例 ModonomiconBooks.getEntry] ' + entry.getId() + ' -> ' + entry.getName());
    }
});
