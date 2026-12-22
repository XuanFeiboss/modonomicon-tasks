// ============================================================================
// 示例方法：TaskEditor.clearCompleteWhen
// 方法签名：
//   TaskEditor clearCompleteWhen()
// 作用：清除完成条件（包括自动完成与点击完成条件）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.clearCompleteWhen
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_clearcompletewhen', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_clearcompletewhen', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_clearcompletewhen', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // 前置数据
            task.setCompleteWhenAdvancement('minecraft:story/root');
            // ★ 本文件演示的方法
            task.clearCompleteWhen();
        });
    });
});
