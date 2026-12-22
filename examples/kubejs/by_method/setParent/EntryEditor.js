// ============================================================================
// 示例方法：EntryEditor.setParent
// 方法签名：
//   EntryEditor setParent(String parentEntryId)
// 作用：设置单个前置父条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_setparent', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_setparent', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_setparent', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.setParent
    entry.setParent('kjsdemo:parent_entry');
});
