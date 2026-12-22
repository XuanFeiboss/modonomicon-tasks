// ============================================================================
// 示例方法：ModonomiconBooks.getCategories
// 方法签名：
//   List<CategoryView> getCategories(String bookId)
// 作用：返回指定书籍的全部章节（CategoryView 列表）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getCategories
    const player = event.player;

    const categories = ModonomiconBooks.getCategories('modonomicon_tasks:guide');
    console.info('[示例 ModonomiconBooks.getCategories] 章节数量=' + categories.size());
});
