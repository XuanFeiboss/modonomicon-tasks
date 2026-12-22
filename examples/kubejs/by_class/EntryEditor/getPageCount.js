// ============================================================================
// 示例方法：EntryEditor.getPageCount
// 方法签名：
//   int getPageCount()
// 作用：返回当前条目页面数量。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/getpagecount', entry => {
    entry.setName('EntryEditor.getPageCount');
    entry.setDescription('演示 EntryEditor.getPageCount 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 8);
    entry.setSortNumber(12);
    entry.addTextPage(page => {});
    // ★ 本文件演示的方法：EntryEditor.getPageCount
    console.info('[示例 EntryEditor.getPageCount] ' + entry.getPageCount());
});
