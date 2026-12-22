// ============================================================================
// 示例方法：TaskEditor.setTitleComponent
// 方法签名：
//   TaskEditor setTitleComponent(Component text)
// 作用：使用 Minecraft Component 设置任务标题。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setTitleComponent
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_settitlecomponent', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_settitlecomponent', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_settitlecomponent', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setTitleComponent(Text.of('示例组件标题'));
        });
    });
});
