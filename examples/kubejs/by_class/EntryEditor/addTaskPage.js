// ============================================================================
// 示例方法：EntryEditor.addTaskPage
// 方法签名：
//   EntryEditor addTaskPage(Consumer<PageEditor> config)
// 作用：在条目末尾添加任务页。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/addtaskpage', entry => {
    entry.setName('EntryEditor.addTaskPage');
    entry.setDescription('演示 EntryEditor.addTaskPage 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 2);
    entry.setSortNumber(4);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：EntryEditor.addTaskPage
        page.setTitle('新增任务页');
        page.setText('任务页正文。');
        page.addTask('example_task', task => {
            task.setTitle('示例任务');
            task.setCompleteWhenClick();
        });
    });
});
