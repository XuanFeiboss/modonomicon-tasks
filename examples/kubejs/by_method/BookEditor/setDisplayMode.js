// ============================================================================
// 示例方法：BookEditor.setDisplayMode
// 方法签名：
//   BookEditor setDisplayMode(String mode)
// 作用：设置书籍/章节总览显示模式，只接受 node 或 index。
// 说明：另一个合法值：'index'。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：定义一本书，进入 BookEditor 回调
ModonomiconBooks.defineBook('kjsdemo:bookeditor_setdisplaymode', book => {
    // ★ 本文件演示的方法：BookEditor.setDisplayMode
    book.setDisplayMode('node');
});
