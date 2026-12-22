// ============================================================================
// 示例方法：EntryEditor.insertPage
// 方法签名：
//   EntryEditor insertPage(int index, String pageJson)
// 作用：用页面 JSON 在指定索引处插入页面。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/insertpage', entry => {
    entry.setName('EntryEditor.insertPage');
    entry.setDescription('演示 EntryEditor.insertPage 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 8);
    entry.setSortNumber(14);
    // ★ 本文件演示的方法：EntryEditor.insertPage
    entry.insertPage(0, JSON.stringify({ type: 'modonomicon:text', anchor: 'json_page', condition: { type: 'modonomicon:none' }, title: 'JSON 页面', use_markdown_in_title: false, show_title_separator: true, text: '通过 JSON 创建的文本页。' }));
});
