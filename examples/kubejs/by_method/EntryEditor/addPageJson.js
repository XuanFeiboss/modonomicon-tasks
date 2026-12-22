// ============================================================================
// 示例方法：EntryEditor.addPageJson
// 方法签名：
//   EntryEditor addPageJson(String pageJson)
// 作用：从 JSON 字符串创建任意已注册页面类型。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_addpagejson', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_addpagejson', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_addpagejson', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.addPageJson
    entry.addPageJson(JSON.stringify({ type: 'modonomicon:text', anchor: 'json_page', condition: { type: 'modonomicon:none' }, title: 'JSON 页面', use_markdown_in_title: false, show_title_separator: true, text: '通过 JSON 创建的文本页。' }));
});
