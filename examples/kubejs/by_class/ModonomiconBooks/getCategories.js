// ============================================================================
// 示例方法：ModonomiconBooks.getCategories
// 方法签名：
//   List<CategoryView> getCategories(String bookId)
// 作用：返回指定书籍的全部章节（CategoryView 列表）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例查询内置示例书 modonomicon_tasks:guide。
//       带「前置上下文」的调用用于在玩家登录事件中查询内置示例书。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getCategories
    const player = event.player;

    const categories = ModonomiconBooks.getCategories('modonomicon_tasks:guide');
    console.info('[示例 ModonomiconBooks.getCategories] 章节数量=' + categories.size());
});
