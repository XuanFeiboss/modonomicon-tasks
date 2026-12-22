// ============================================================================
// 示例方法：ModonomiconBooks.defineBook
// 方法签名：
//   void defineBook(String bookIdRaw, Consumer<BookEditor> editor)
// 作用：用默认模板新建或整本替换一本书。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       本方法会创建/删除自己的示例书 kjsdemo:books_definebook。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.defineBook
// ★ 本文件演示的方法
ModonomiconBooks.defineBook('kjsdemo:books_definebook', book => {
    book.setName('defineBook 示例书');
});
