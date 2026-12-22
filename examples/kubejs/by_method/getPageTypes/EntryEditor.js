// ============================================================================
// 示例方法：EntryEditor.getPageTypes
// 方法签名：
//   List<String> getPageTypes()
// 作用：返回当前条目每页的类型 ID 列表。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_getpagetypes', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_getpagetypes', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_getpagetypes', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => {});
    // ★ 本文件演示的方法：EntryEditor.getPageTypes
    console.info('[示例 EntryEditor.getPageTypes] ' + entry.getPageTypes());
});
