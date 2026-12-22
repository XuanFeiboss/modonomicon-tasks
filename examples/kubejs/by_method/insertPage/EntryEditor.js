// ============================================================================
// 示例方法：EntryEditor.insertPage
// 方法签名：
//   EntryEditor insertPage(int index, String pageJson)
// 作用：用页面 JSON 在指定索引处插入页面。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_insertpage', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_insertpage', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_insertpage', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.insertPage
    entry.insertPage(0, JSON.stringify({ type: 'modonomicon:text', anchor: 'json_page', condition: { type: 'modonomicon:none' }, title: 'JSON 页面', use_markdown_in_title: false, show_title_separator: true, text: '通过 JSON 创建的文本页。' }));
});
