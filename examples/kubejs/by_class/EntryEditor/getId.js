// ============================================================================
// 示例方法：EntryEditor.getId
// 方法签名：
//   String getId()
// 作用：读取当前条目完整 ID。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/getid', entry => {
    entry.setName('EntryEditor.getId');
    entry.setDescription('演示 EntryEditor.getId 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 6);
    entry.setSortNumber(10);
    // ★ 本文件演示的方法：EntryEditor.getId
    console.info('[示例 EntryEditor.getId] ' + entry.getId());
});
