// ============================================================================
// 示例方法：TaskEditor.setRewardItems
// 方法签名：
//   TaskEditor setRewardItems(List<String> itemIds)
// 作用：设置完成奖励物品 ID 列表（每个生成 1 个）。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_taskeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:taskeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setRewardItems
// 前置上下文：向共享示例书添加本方法条目，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.addEntry('kjsdemo:taskeditor_demo', 'demo', 'demo/setrewarditems', entry => {
    entry.setName('TaskEditor.setRewardItems');
    entry.setDescription('演示 TaskEditor.setRewardItems 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 20);
    entry.setSortNumber(32);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setRewardItems(['minecraft:apple', 'minecraft:emerald']);
        });
    });
});
