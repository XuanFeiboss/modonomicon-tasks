// ============================================================================
// 示例方法：ModonomiconBooks.modifyBook
// 方法签名：
//   void modifyBook(String bookIdRaw, Consumer<BookEditor> editor)
// 作用：修改已存在书籍的字段。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.modifyBook
ModonomiconBooks.defineBook('kjsdemo:books_modifybook', book => {});
// ★ 本文件演示的方法
ModonomiconBooks.modifyBook('kjsdemo:books_modifybook', book => {
    book.setTooltip('modifyBook 修改后的提示');
});
