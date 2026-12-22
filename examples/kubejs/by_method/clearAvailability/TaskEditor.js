// ============================================================================
// 示例方法：TaskEditor.clearAvailability
// 方法签名：
//   TaskEditor clearAvailability()
// 作用：清空全部解锁条件（前置任务 + KJS 条件）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.clearAvailability
ModonomiconTasks.registerCondition('kjsdemo:te_cond_clearavailability', '示例条件', (player, ctx) => true);


// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_clearavailability', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_clearavailability', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_clearavailability', 'demo', 'demo/entry', entry => {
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
