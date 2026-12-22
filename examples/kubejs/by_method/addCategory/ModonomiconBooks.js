// ============================================================================
// 示例方法：ModonomiconBooks.addCategory
// 方法签名：
//   void addCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)
// 作用：在指定书籍下创建章节。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.addCategory
ModonomiconBooks.defineBook('kjsdemo:books_addcategory', book => {});
// ★ 本文件演示的方法
ModonomiconBooks.addCategory('kjsdemo:books_addcategory', 'demo', category => {
    category.setName('addCategory 示例章节');
});
