// ============================================================================
// 示例方法：ModonomiconBooks.addBook
// 方法签名：
//   void addBook(String bookIdRaw, Consumer<BookEditor> editor)
// 作用：用默认模板创建一本新书（同 ID 已存在会抛异常）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       本方法会创建/删除自己的示例书 kjsdemo:books_addbook。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.addBook
// ★ 本文件演示的方法
ModonomiconBooks.addBook('kjsdemo:books_addbook', book => {
    book.setName('addBook 示例书');
});
