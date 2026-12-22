// ============================================================================
// 示例方法：EntryEditor.editPage
// 方法签名：
//   EntryEditor editPage(int index, Consumer<PageEditor> config)
// 作用：编辑指定索引的已有页面。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_editpage', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_editpage', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_editpage', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => { page.setTitle('初始页面'); page.setText('待修改'); });
    // ★ 本文件演示的方法：EntryEditor.editPage
    entry.editPage(0, page => {
        page.setTitle('editPage 修改后的页面');
        page.setText('页面内容已通过 editPage 修改。');
    });
});
