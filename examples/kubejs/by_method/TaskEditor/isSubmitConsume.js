// ============================================================================
// 示例方法：TaskEditor.isSubmitConsume
// 方法签名：
//   boolean isSubmitConsume()
// 作用：读取当前提交完成时是否消耗物品。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.isSubmitConsume
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_issubmitconsume', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_issubmitconsume', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_issubmitconsume', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            console.info('[示例 TaskEditor.isSubmitConsume] ' + task.isSubmitConsume());
        });
    });
});
