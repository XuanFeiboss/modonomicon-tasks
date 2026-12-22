// ============================================================================
// 示例方法：ModonomiconBooks.modifyEntry
// 方法签名：
//   void modifyEntry(String bookIdRaw, String entryIdRaw, Consumer<EntryEditor> editor)
// 作用：修改已有条目及其页面。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconBooks.modifyEntry
ModonomiconBooks.defineBook('kjsdemo:books_modifyentry', book => {});
ModonomiconBooks.addCategory('kjsdemo:books_modifyentry', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:books_modifyentry', 'demo', 'demo/entry', entry => {});
// ★ 本文件演示的方法
ModonomiconBooks.modifyEntry('kjsdemo:books_modifyentry', 'demo/entry', entry => {
    entry.setDescription('modifyEntry 修改后的条目说明');
});
