// ============================================================================
// 示例方法：TaskEditor.addUnlockCondition
// 方法签名：
//   TaskEditor addUnlockCondition(String conditionId)
// 作用：追加一个已注册的 KJS 条件作为解锁条件。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.addUnlockCondition
ModonomiconTasks.registerCondition('kjsdemo:te_cond_addunlockcondition', '示例条件', (player, ctx) => true);


// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_addunlockcondition', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_addunlockcondition', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_addunlockcondition', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.addUnlockCondition('kjsdemo:te_cond_addunlockcondition');
        });
    });
});
