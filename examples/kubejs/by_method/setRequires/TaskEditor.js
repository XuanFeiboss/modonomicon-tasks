// ============================================================================
// 示例方法：TaskEditor.setRequires
// 方法签名：
//   TaskEditor setRequires(List<String> taskIds)
// 作用：替换全部前置任务，保留已添加的 KJS 解锁条件。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setRequires
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setrequires', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setrequires', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setrequires', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setRequires(['kjsdemo:prerequisite_task']);
        });
    });
});
