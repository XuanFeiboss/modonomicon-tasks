// ============================================================================
// 示例方法：BookView.getName
// 方法签名：
//   String getName()
// 作用：读取 BookView 的书籍名称。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：BookView.getName
PlayerEvents.loggedIn(event => {
    // 前置上下文：查询内置示例书取得 BookView
    const book = ModonomiconBooks.getBook('modonomicon_tasks:guide');
    if (!book) {
        console.info('[示例 BookView.getName] 未找到目标对象');
        return;
    }

    // ★ 本文件演示的方法
    console.info('[示例 BookView.getName] ' + book.getName());
});
