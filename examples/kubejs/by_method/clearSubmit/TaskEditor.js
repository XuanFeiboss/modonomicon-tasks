// ============================================================================
// 示例方法：TaskEditor.clearSubmit
// 方法签名：
//   TaskEditor clearSubmit()
// 作用：移除当前任务的提交要求。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.clearSubmit
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_clearsubmit', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_clearsubmit', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_clearsubmit', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // 前置数据：先设置一个提交要求
            task.setSubmitItem('minecraft:oak_log', 4, true);
            // ★ 本文件演示的方法
            task.clearSubmit();
        });
    });
});
