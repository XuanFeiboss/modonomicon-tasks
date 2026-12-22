// ============================================================================
// 示例方法：TaskEditor.setCompleteWhenTasks
// 方法签名：
//   TaskEditor setCompleteWhenTasks(List<String> taskIds, boolean requireAll)
// 作用：设置多任务联动自动完成；第二个参数为是否要求全部完成。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_taskeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:taskeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setCompleteWhenTasks
// 前置上下文：向共享示例书添加本方法条目，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.addEntry('kjsdemo:taskeditor_demo', 'demo', 'demo/setcompletewhentasks', entry => {
    entry.setName('TaskEditor.setCompleteWhenTasks');
    entry.setDescription('演示 TaskEditor.setCompleteWhenTasks 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 16);
    entry.setSortNumber(24);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // requireAll = true：全部任务完成后自动完成
            task.setCompleteWhenTasks(['kjsdemo:task_a', 'kjsdemo:task_b'], true);
            // requireAll = false：任意一个任务完成后自动完成
            task.setCompleteWhenTasks(['kjsdemo:task_a', 'kjsdemo:task_b'], false);
        });
    });
});
