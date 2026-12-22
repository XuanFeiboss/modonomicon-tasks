// ============================================================================
// 示例方法：ModonomiconBooks.getCategory
// 方法签名：
//   CategoryView getCategory(String bookId, String categoryId)
// 作用：查询指定章节，返回 CategoryView 或 null。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例查询内置示例书 modonomicon_tasks:guide。
//       带「前置上下文」的调用用于在玩家登录事件中查询内置示例书。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getCategory
    const player = event.player;

    const category = ModonomiconBooks.getCategory('modonomicon_tasks:guide', 'modonomicon_tasks:basics');
    if (category) {
        console.info('[示例 ModonomiconBooks.getCategory] ' + category.getId() + ' -> ' + category.getName());
    }
});
