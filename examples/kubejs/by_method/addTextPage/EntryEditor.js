// ============================================================================
// 示例方法：EntryEditor.addTextPage
// 方法签名：
//   EntryEditor addTextPage(Consumer<PageEditor> config)
// 作用：在条目末尾添加文本页并用 PageEditor 配置。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_addtextpage', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_addtextpage', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_addtextpage', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => {
        // ★ 本文件演示的方法：EntryEditor.addTextPage
        page.setTitle('新增文本页');
        page.setText('这是通过 addTextPage 添加的页面。');
    });
});
