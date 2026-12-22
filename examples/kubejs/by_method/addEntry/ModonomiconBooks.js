// ============================================================================
// 示例方法：ModonomiconBooks.addEntry
// 方法签名：
//   void addEntry(String bookIdRaw, String categoryIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)
// 作用：在指定章节下创建条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.addEntry
ModonomiconBooks.defineBook('kjsdemo:books_addentry', book => {});
ModonomiconBooks.addCategory('kjsdemo:books_addentry', 'demo', category => {});
// ★ 本文件演示的方法
ModonomiconBooks.addEntry('kjsdemo:books_addentry', 'demo', 'demo/entry', entry => {
    entry.setName('addEntry 示例条目');
});
