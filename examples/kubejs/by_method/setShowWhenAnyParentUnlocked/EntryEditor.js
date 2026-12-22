// ============================================================================
// 示例方法：EntryEditor.setShowWhenAnyParentUnlocked
// 方法签名：
//   EntryEditor setShowWhenAnyParentUnlocked(boolean value)
// 作用：设置是否在任意父条目解锁后就显示该条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_setshowwhenanyparentunlocked', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_setshowwhenanyparentunlocked', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_setshowwhenanyparentunlocked', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.setShowWhenAnyParentUnlocked
    entry.setShowWhenAnyParentUnlocked(true);
});
