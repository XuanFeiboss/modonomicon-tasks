// ============================================================================
// 示例方法：EntryEditor.addTaskPage
// 方法签名：
//   EntryEditor addTaskPage(Consumer<PageEditor> config)
// 作用：在条目末尾添加任务页。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_addtaskpage', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_addtaskpage', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_addtaskpage', 'demo', 'demo/entry', entry => {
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
