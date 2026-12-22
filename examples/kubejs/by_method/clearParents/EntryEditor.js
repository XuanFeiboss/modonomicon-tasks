// ============================================================================
// 示例方法：EntryEditor.clearParents
// 方法签名：
//   EntryEditor clearParents()
// 作用：清空所有前置父条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_clearparents', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_clearparents', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_clearparents', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.clearParents
    // 前置数据
    entry.setParent('kjsdemo:parent_entry');
    // ★ 本文件演示的方法
    entry.clearParents();
});
