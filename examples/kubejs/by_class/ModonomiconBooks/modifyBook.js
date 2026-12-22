// ============================================================================
// 示例方法：ModonomiconBooks.modifyBook
// 方法签名：
//   void modifyBook(String bookIdRaw, Consumer<BookEditor> editor)
// 作用：修改已存在书籍的字段。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_modonomiconbooks.js）后执行 /reload；
//       本示例指向共享示例书 kjsdemo:books_demo。
//       带「前置上下文」的调用由同目录 00_shared_modonomiconbooks.js 创建共享示例书。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.modifyBook
ModonomiconBooks.modifyBook('kjsdemo:books_demo', book => {
    book.setTooltip('modifyBook 修改后的提示');
});
