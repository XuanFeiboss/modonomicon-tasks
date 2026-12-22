// ============================================================================
// 示例方法：EntryEditor.removePage
// 方法签名：
//   EntryEditor removePage(int index)
// 作用：删除指定索引的页面。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/removepage', entry => {
    entry.setName('EntryEditor.removePage');
    entry.setDescription('演示 EntryEditor.removePage 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 10);
    entry.setSortNumber(15);
    entry.addTextPage(page => { page.setTitle('待删除页面'); });
    // ★ 本文件演示的方法：EntryEditor.removePage
    entry.removePage(0);
});
