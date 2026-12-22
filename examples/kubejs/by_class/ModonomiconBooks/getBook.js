// ============================================================================
// 示例方法：ModonomiconBooks.getBook
// 方法签名：
//   BookView getBook(String bookId)
// 作用：按 ID 查询单本书，返回 BookView 或 null。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例查询内置示例书 modonomicon_tasks:guide。
//       带「前置上下文」的调用用于在玩家登录事件中查询内置示例书。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getBook
    const player = event.player;

    const book = ModonomiconBooks.getBook('modonomicon_tasks:guide');
    if (book) {
        console.info('[示例 ModonomiconBooks.getBook] ' + book.getId() + ' -> ' + book.getName());
    }
});
