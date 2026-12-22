// ============================================================================
// 示例方法：PageEditor.getTaskCount
// 方法签名：
//   int getTaskCount()
// 作用：返回当前任务页的任务数量（非任务页返回 0）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_gettaskcount', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_gettaskcount', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_gettaskcount', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => { task.setTitle('示例任务'); task.setCompleteWhenClick(); });
        // ★ 本文件演示的方法：PageEditor.getTaskCount
        console.info('[示例 PageEditor.getTaskCount] ' + page.getTaskCount());
    });
});
