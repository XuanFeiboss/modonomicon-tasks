// ============================================================================
// 示例方法：BookEditor.getId
// 方法签名：
//   String getId()
// 作用：读取当前编辑书籍的完整 ID。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：定义一本书，进入 BookEditor 回调
ModonomiconBooks.defineBook('kjsdemo:bookeditor_getid', book => {
    // ★ 本文件演示的方法：BookEditor.getId
    console.info('[示例 BookEditor.getId] ' + book.getId());
});
