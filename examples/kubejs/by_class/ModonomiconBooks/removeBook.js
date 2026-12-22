// ============================================================================
// 示例方法：ModonomiconBooks.removeBook
// 方法签名：
//   void removeBook(String bookIdRaw)
// 作用：移除整本书。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       本方法会创建/删除自己的示例书 kjsdemo:books_removebook。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.removeBook
ModonomiconBooks.defineBook('kjsdemo:books_removebook', book => {});
// ★ 本文件演示的方法
ModonomiconBooks.removeBook('kjsdemo:books_removebook');
