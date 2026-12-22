// ============================================================================
// 示例方法：ModonomiconBooks.removeCategory
// 方法签名：
//   void removeCategory(String bookIdRaw, String categoryIdRaw)
// 作用：删除章节及其下全部条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       本方法会创建/删除自己的示例书 kjsdemo:books_removecategory。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.removeCategory
ModonomiconBooks.defineBook('kjsdemo:books_removecategory', book => {});
ModonomiconBooks.addCategory('kjsdemo:books_removecategory', 'demo', category => {});
// ★ 本文件演示的方法
ModonomiconBooks.removeCategory('kjsdemo:books_removecategory', 'demo');
