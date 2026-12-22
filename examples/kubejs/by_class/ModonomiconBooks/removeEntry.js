// ============================================================================
// 示例方法：ModonomiconBooks.removeEntry
// 方法签名：
//   void removeEntry(String bookIdRaw, String entryIdRaw)
// 作用：从章节和书籍索引中移除条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       本方法会创建/删除自己的示例书 kjsdemo:books_removeentry。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.removeEntry
ModonomiconBooks.defineBook('kjsdemo:books_removeentry', book => {});
ModonomiconBooks.addCategory('kjsdemo:books_removeentry', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:books_removeentry', 'demo', 'demo/entry', entry => {});
// ★ 本文件演示的方法
ModonomiconBooks.removeEntry('kjsdemo:books_removeentry', 'demo/entry');
