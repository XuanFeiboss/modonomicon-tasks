// ============================================================================
// 示例方法：BookEditor.setCustomBookItem
// 方法签名：
//   BookEditor setCustomBookItem(String itemId)
// 作用：设置自定义书籍物品 ID；传 null 或空字符串可清除。
// 说明：清除自定义物品：book.setCustomBookItem(null);
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：定义一本书，进入 BookEditor 回调
ModonomiconBooks.defineBook('kjsdemo:bookeditor_setcustombookitem', book => {
    // ★ 本文件演示的方法：BookEditor.setCustomBookItem
    book.setCustomBookItem('modonomicon_tasks:guide_book');
});
