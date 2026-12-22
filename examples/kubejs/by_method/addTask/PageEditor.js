// ============================================================================
// 示例方法：PageEditor.addTask
// 方法签名：
//   PageEditor addTask(String taskId, Consumer<TaskEditor> config)
// 作用：在任务页末尾添加新任务。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_addtask', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_addtask', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_addtask', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addTask
        page.addTask('example_task', task => {
            task.setTitle('新增任务');
            task.setCompleteWhenClick();
        });
    });
});
