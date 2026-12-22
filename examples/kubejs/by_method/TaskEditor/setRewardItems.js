// ============================================================================
// 示例方法：TaskEditor.setRewardItems
// 方法签名：
//   TaskEditor setRewardItems(List<String> itemIds)
// 作用：设置完成奖励物品 ID 列表（每个生成 1 个）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setRewardItems
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setrewarditems', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setrewarditems', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setrewarditems', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setRewardItems(['minecraft:apple', 'minecraft:emerald']);
        });
    });
});
