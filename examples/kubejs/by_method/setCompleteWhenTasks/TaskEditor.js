// ============================================================================
// 示例方法：TaskEditor.setCompleteWhenTasks
// 方法签名：
//   TaskEditor setCompleteWhenTasks(List<String> taskIds, boolean requireAll)
// 作用：设置多任务联动自动完成；第二个参数为是否要求全部完成。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setCompleteWhenTasks
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setcompletewhentasks', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setcompletewhentasks', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setcompletewhentasks', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // requireAll = true：全部任务完成后自动完成
            task.setCompleteWhenTasks(['kjsdemo:task_a', 'kjsdemo:task_b'], true);
            // requireAll = false：任意一个任务完成后自动完成
            task.setCompleteWhenTasks(['kjsdemo:task_a', 'kjsdemo:task_b'], false);
        });
    });
});
