// ============================================================================
// 示例方法：EntryEditor.setName
// 方法签名：
//   EntryEditor setName(String name)
// 作用：设置条目名称。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_setname', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_setname', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_setname', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.setName
    entry.setName('示例条目');
});
