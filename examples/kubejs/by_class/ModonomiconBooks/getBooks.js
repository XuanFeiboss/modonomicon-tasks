// ============================================================================
// 示例方法：ModonomiconBooks.getBooks
// 方法签名：
//   List<BookView> getBooks()
// 作用：查询当前已加载的全部书籍，返回 BookView 列表。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例查询内置示例书 modonomicon_tasks:guide。
//       带「前置上下文」的调用用于在玩家登录事件中查询内置示例书。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getBooks
    const player = event.player;

    const books = ModonomiconBooks.getBooks();
    console.info('[示例 ModonomiconBooks.getBooks] 书籍数量=' + books.size());
});
