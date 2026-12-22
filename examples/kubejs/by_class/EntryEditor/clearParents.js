// ============================================================================
// 示例方法：EntryEditor.clearParents
// 方法签名：
//   EntryEditor clearParents()
// 作用：清空所有前置父条目。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/clearparents', entry => {
    entry.setName('EntryEditor.clearParents');
    entry.setDescription('演示 EntryEditor.clearParents 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 4);
    entry.setSortNumber(7);
    // ★ 本文件演示的方法：EntryEditor.clearParents
    // 前置数据
    entry.setParent('kjsdemo:parent_entry');
    // ★ 本文件演示的方法
    entry.clearParents();
});
