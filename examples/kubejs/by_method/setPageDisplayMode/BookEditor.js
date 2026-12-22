// ============================================================================
// 示例方法：BookEditor.setPageDisplayMode
// 方法签名：
//   BookEditor setPageDisplayMode(String mode)
// 作用：设置书页显示模式，只接受 double_page 或 single_page。
// 说明：另一个合法值：'single_page'。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：定义一本书，进入 BookEditor 回调
ModonomiconBooks.defineBook('kjsdemo:bookeditor_setpagedisplaymode', book => {
    // ★ 本文件演示的方法：BookEditor.setPageDisplayMode
    book.setPageDisplayMode('double_page');
});
