// ============================================================================
// 示例方法：EntryEditor.setHideWhileLocked
// 方法签名：
//   EntryEditor setHideWhileLocked(boolean value)
// 作用：设置条目未解锁时是否在地图上隐藏。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/sethidewhilelocked', entry => {
    entry.setName('EntryEditor.setHideWhileLocked');
    entry.setDescription('演示 EntryEditor.setHideWhileLocked 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 12);
    entry.setSortNumber(18);
    // ★ 本文件演示的方法：EntryEditor.setHideWhileLocked
    entry.setHideWhileLocked(true);
});
