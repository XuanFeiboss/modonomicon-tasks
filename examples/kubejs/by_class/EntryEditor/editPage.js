// ============================================================================
// 示例方法：EntryEditor.editPage
// 方法签名：
//   EntryEditor editPage(int index, Consumer<PageEditor> config)
// 作用：编辑指定索引的已有页面。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/editpage', entry => {
    entry.setName('EntryEditor.editPage');
    entry.setDescription('演示 EntryEditor.editPage 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 4);
    entry.setSortNumber(8);
    entry.addTextPage(page => { page.setTitle('初始页面'); page.setText('待修改'); });
    // ★ 本文件演示的方法：EntryEditor.editPage
    entry.editPage(0, page => {
        page.setTitle('editPage 修改后的页面');
        page.setText('页面内容已通过 editPage 修改。');
    });
});
