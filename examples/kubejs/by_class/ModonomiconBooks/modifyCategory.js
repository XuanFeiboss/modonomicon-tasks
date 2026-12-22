// ============================================================================
// 示例方法：ModonomiconBooks.modifyCategory
// 方法签名：
//   void modifyCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor)
// 作用：修改已有章节。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_modonomiconbooks.js）后执行 /reload；
//       本示例指向共享示例书 kjsdemo:books_demo。
//       带「前置上下文」的调用由同目录 00_shared_modonomiconbooks.js 创建共享示例书。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.modifyCategory
ModonomiconBooks.modifyCategory('kjsdemo:books_demo', 'demo', category => {
    category.setDescription('modifyCategory 修改后的章节说明');
});
