// ============================================================================
// 示例方法：TaskEditor.setCompleteWhenCondition
// 方法签名：
//   TaskEditor setCompleteWhenCondition(String conditionId)
// 作用：设置满足指定 KJS 条件时自动完成。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setCompleteWhenCondition
ModonomiconTasks.registerCondition('kjsdemo:te_cond_setcompletewhencondition', '示例条件', (player, ctx) => true);


// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setcompletewhencondition', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setcompletewhencondition', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setcompletewhencondition', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setCompleteWhenCondition('kjsdemo:te_cond_setcompletewhencondition');
        });
    });
});
