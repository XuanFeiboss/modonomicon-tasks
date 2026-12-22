// ============================================================================
// 示例方法：EntryEditor.setParents
// 方法签名：
//   EntryEditor setParents(List<String> parentEntryIds)
// 作用：替换全部前置父条目（默认开启箭头与连接线）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_setparents', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_setparents', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_setparents', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.setParents
    entry.setParents(['kjsdemo:parent_entry']);
});
