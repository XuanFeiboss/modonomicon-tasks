// ============================================================================
// 示例方法：ModonomiconBooks.getEntry
// 方法签名：
//   EntryView getEntry(String bookId, String entryId)
// 作用：按条目 ID 查询条目，返回 EntryView 或 null。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getEntry
    const player = event.player;

    const entry = ModonomiconBooks.getEntry('modonomicon_tasks:guide', 'modonomicon_tasks:basics/first_steps');
    if (entry) {
        console.info('[示例 ModonomiconBooks.getEntry] ' + entry.getId() + ' -> ' + entry.getName());
    }
});
