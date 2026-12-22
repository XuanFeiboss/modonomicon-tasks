// ============================================================================
// 示例方法：PageEditor.editTask
// 方法签名：
//   PageEditor editTask(int index, Consumer<TaskEditor> config)
// 作用：编辑指定索引的任务。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_edittask', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_edittask', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_edittask', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => { task.setTitle('初始任务'); task.setCompleteWhenClick(); });
        // ★ 本文件演示的方法：PageEditor.editTask
        page.editTask(0, task => {
            task.setTitle('editTask 修改后的任务');
            task.setDescription('说明已修改。');
        });
    });
});
