// ============================================================================
// 示例方法：TaskEditor.isDirty
// 方法签名：
//   boolean isDirty()
// 作用：判断当前编辑器是否发生过修改。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.isDirty
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_isdirty', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_isdirty', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_isdirty', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            console.info('[示例 TaskEditor.isDirty] ' + task.isDirty());
        });
    });
});
