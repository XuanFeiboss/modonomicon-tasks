// ============================================================================
// 示例方法：TaskEditor.addRequires
// 方法签名：
//   TaskEditor addRequires(List<String> taskIds)
// 作用：追加前置任务并自动去重。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.addRequires
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_addrequires', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_addrequires', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_addrequires', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.addRequires(['kjsdemo:prerequisite_task']);
        });
    });
});
