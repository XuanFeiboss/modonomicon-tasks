// ============================================================================
// 示例方法：EntryEditor.setY
// 方法签名：
//   EntryEditor setY(int y)
// 作用：单独设置条目 Y 坐标。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_sety', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_sety', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_sety', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.setY
    entry.setY(0);
});
