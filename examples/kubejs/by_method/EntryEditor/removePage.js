// ============================================================================
// 示例方法：EntryEditor.removePage
// 方法签名：
//   EntryEditor removePage(int index)
// 作用：删除指定索引的页面。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_removepage', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_removepage', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_removepage', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => { page.setTitle('待删除页面'); });
    // ★ 本文件演示的方法：EntryEditor.removePage
    entry.removePage(0);
});
