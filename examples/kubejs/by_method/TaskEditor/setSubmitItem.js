// ============================================================================
// 示例方法：TaskEditor.setSubmitItem
// 方法签名：
//   TaskEditor setSubmitItem(String itemId, int count)
//   TaskEditor setSubmitItem(String itemId, int count, boolean consume)
// 作用：要求提交指定物品（两种重载）。
// 说明：文件内同时演示了该方法的两个重载。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setSubmitItem
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setsubmititem', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setsubmititem', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setsubmititem', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // 重载 1：默认完成时消耗物品
            task.setSubmitItem('minecraft:oak_log', 4);
            // 重载 2：第三个参数指定是否消耗
            task.setSubmitItem('minecraft:oak_log', 4, true);
        });
    });
});
