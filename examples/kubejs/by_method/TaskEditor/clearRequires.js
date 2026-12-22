// ============================================================================
// 示例方法：TaskEditor.clearRequires
// 方法签名：
//   TaskEditor clearRequires()
// 作用：移除全部前置任务，保留 KJS 解锁条件。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.clearRequires
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_clearrequires', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_clearrequires', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_clearrequires', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // 前置数据
            task.setRequires(['kjsdemo:prerequisite_task']);
            // ★ 本文件演示的方法
            task.clearRequires();
        });
    });
});
