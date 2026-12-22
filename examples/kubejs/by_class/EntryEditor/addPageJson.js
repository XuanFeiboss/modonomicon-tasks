// ============================================================================
// 示例方法：EntryEditor.addPageJson
// 方法签名：
//   EntryEditor addPageJson(String pageJson)
// 作用：从 JSON 字符串创建任意已注册页面类型。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/addpagejson', entry => {
    entry.setName('EntryEditor.addPageJson');
    entry.setDescription('演示 EntryEditor.addPageJson 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 0);
    entry.setSortNumber(2);
    // ★ 本文件演示的方法：EntryEditor.addPageJson
    entry.addPageJson(JSON.stringify({ type: 'modonomicon:text', anchor: 'json_page', condition: { type: 'modonomicon:none' }, title: 'JSON 页面', use_markdown_in_title: false, show_title_separator: true, text: '通过 JSON 创建的文本页。' }));
});
