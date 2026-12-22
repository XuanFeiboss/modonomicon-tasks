// ============================================================================
// 示例方法：EntryEditor.setBackgroundIndices
// 方法签名：
//   EntryEditor setBackgroundIndices(int u, int v)
// 作用：设置条目节点在节点纹理中的背景图块索引（u, v）。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/setbackgroundindices', entry => {
    entry.setName('EntryEditor.setBackgroundIndices');
    entry.setDescription('演示 EntryEditor.setBackgroundIndices 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 10);
    entry.setSortNumber(16);
    // ★ 本文件演示的方法：EntryEditor.setBackgroundIndices
    entry.setBackgroundIndices(0, 0);
});
