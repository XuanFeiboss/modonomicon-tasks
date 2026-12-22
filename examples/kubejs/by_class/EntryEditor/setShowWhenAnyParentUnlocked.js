// ============================================================================
// 示例方法：EntryEditor.setShowWhenAnyParentUnlocked
// 方法签名：
//   EntryEditor setShowWhenAnyParentUnlocked(boolean value)
// 作用：设置是否在任意父条目解锁后就显示该条目。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/setshowwhenanyparentunlocked', entry => {
    entry.setName('EntryEditor.setShowWhenAnyParentUnlocked');
    entry.setDescription('演示 EntryEditor.setShowWhenAnyParentUnlocked 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 16);
    entry.setSortNumber(25);
    // ★ 本文件演示的方法：EntryEditor.setShowWhenAnyParentUnlocked
    entry.setShowWhenAnyParentUnlocked(true);
});
