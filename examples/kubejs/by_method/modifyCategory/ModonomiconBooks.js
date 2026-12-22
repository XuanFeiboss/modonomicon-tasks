// ============================================================================
// 示例方法：ModonomiconBooks.modifyCategory
// 方法签名：
//   void modifyCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)
// 作用：修改已有章节。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.modifyCategory
ModonomiconBooks.defineBook('kjsdemo:books_modifycategory', book => {});
ModonomiconBooks.addCategory('kjsdemo:books_modifycategory', 'demo', category => {});
// ★ 本文件演示的方法
ModonomiconBooks.modifyCategory('kjsdemo:books_modifycategory', 'demo', category => {
    category.setDescription('modifyCategory 修改后的章节说明');
});
