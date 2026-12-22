// ============================================================================
// 示例方法：EntryEditor.setHideWhileLocked
// 方法签名：
//   EntryEditor setHideWhileLocked(boolean value)
// 作用：设置条目未解锁时是否在地图上隐藏。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_sethidewhilelocked', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_sethidewhilelocked', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_sethidewhilelocked', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.setHideWhileLocked
    entry.setHideWhileLocked(true);
});
