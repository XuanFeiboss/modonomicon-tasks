// ============================================================================
// 示例方法：ModonomiconBooks.modifyEntry
// 方法签名：
//   void modifyEntry(String bookIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)
// 作用：修改已有条目及其页面。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_modonomiconbooks.js）后执行 /reload；
//       本示例指向共享示例书 kjsdemo:books_demo。
//       带「前置上下文」的调用由同目录 00_shared_modonomiconbooks.js 创建共享示例书。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.modifyEntry
ModonomiconBooks.modifyEntry('kjsdemo:books_demo', 'demo/overview', entry => {
    entry.setDescription('modifyEntry 修改后的条目说明');
});
