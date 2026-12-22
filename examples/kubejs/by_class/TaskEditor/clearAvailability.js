// ============================================================================
// 示例方法：TaskEditor.clearAvailability
// 方法签名：
//   TaskEditor clearAvailability()
// 作用：清空全部解锁条件（前置任务 + KJS 条件）。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_taskeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:taskeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.clearAvailability
ModonomiconTasks.registerCondition('kjsdemo:te_cond_clearavailability', '示例条件', (player, ctx) => true);


// 前置上下文：向共享示例书添加本方法条目，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.addEntry('kjsdemo:taskeditor_demo', 'demo', 'demo/clearavailability', entry => {
    entry.setName('TaskEditor.clearAvailability');
    entry.setDescription('演示 TaskEditor.clearAvailability 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 2);
    entry.setSortNumber(3);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // 前置数据
            task.setRequires(['kjsdemo:prerequisite_task']);
            task.addUnlockCondition('kjsdemo:te_cond_clearavailability');
            // ★ 本文件演示的方法
            task.clearAvailability();
        });
    });
});
