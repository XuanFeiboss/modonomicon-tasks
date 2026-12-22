// ============================================================================
// 示例方法：ModonomiconBooks.addEntry
// 方法签名：
//   void addEntry(String bookIdRaw, String categoryIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)
// 作用：在指定章节下创建条目。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_modonomiconbooks.js）后执行 /reload；
//       本示例指向共享示例书 kjsdemo:books_demo。
//       带「前置上下文」的调用由同目录 00_shared_modonomiconbooks.js 创建共享示例书。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.addEntry
ModonomiconBooks.addEntry('kjsdemo:books_demo', 'demo', 'demo/addentry', entry => {
    entry.setName('addEntry 示例条目');
});
