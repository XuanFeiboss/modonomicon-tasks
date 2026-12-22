// ============================================================================
// 示例方法：ModonomiconBooks.addCategory
// 方法签名：
//   void addCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)
// 作用：在指定书籍下创建章节。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_modonomiconbooks.js）后执行 /reload；
//       本示例指向共享示例书 kjsdemo:books_demo。
//       带「前置上下文」的调用由同目录 00_shared_modonomiconbooks.js 创建共享示例书。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.addCategory
ModonomiconBooks.addCategory('kjsdemo:books_demo', 'demo_addcategory', category => {
    category.setName('addCategory 示例章节');
});
