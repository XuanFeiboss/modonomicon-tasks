// ============================================================================
// 示例方法：TaskEditor.setIconStack
// 方法签名：
//   TaskEditor setIconStack(ItemStack stack)
// 作用：用 ItemStack 设置任务提示图标（会复制为数量 1）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setIconStack
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_seticonstack', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_seticonstack', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_seticonstack', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setIconStack(Item.of('minecraft:oak_log'));
        });
    });
});
