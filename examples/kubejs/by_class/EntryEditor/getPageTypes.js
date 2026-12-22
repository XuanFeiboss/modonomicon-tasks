// ============================================================================
// 示例方法：EntryEditor.getPageTypes
// 方法签名：
//   List<String> getPageTypes()
// 作用：返回当前条目每页的类型 ID 列表。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/getpagetypes', entry => {
    entry.setName('EntryEditor.getPageTypes');
    entry.setDescription('演示 EntryEditor.getPageTypes 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 8);
    entry.setSortNumber(13);
    entry.addTextPage(page => {});
    // ★ 本文件演示的方法：EntryEditor.getPageTypes
    console.info('[示例 EntryEditor.getPageTypes] ' + entry.getPageTypes());
});
