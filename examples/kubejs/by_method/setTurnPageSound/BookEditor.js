// ============================================================================
// 示例方法：BookEditor.setTurnPageSound
// 方法签名：
//   BookEditor setTurnPageSound(String soundId)
// 作用：设置翻页音效资源位置。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：定义一本书，进入 BookEditor 回调
ModonomiconBooks.defineBook('kjsdemo:bookeditor_setturnpagesound', book => {
    // ★ 本文件演示的方法：BookEditor.setTurnPageSound
    book.setTurnPageSound('modonomicon:turn_page');
});
