// ============================================================================
// 示例方法：BookEditor.setGenerateBookItem
// 方法签名：
//   BookEditor setGenerateBookItem(boolean generate)
// 作用：设置是否自动生成对应的书籍物品。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：定义一本书，进入 BookEditor 回调
ModonomiconBooks.defineBook('kjsdemo:bookeditor_setgeneratebookitem', book => {
    // ★ 本文件演示的方法：BookEditor.setGenerateBookItem
    book.setGenerateBookItem(true);
});
