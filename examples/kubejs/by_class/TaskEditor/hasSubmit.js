// ============================================================================
// 示例方法：TaskEditor.hasSubmit
// 方法签名：
//   boolean hasSubmit()
// 作用：判断当前任务是否有物品提交要求。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_taskeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:taskeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.hasSubmit
// 前置上下文：向共享示例书添加本方法条目，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.addEntry('kjsdemo:taskeditor_demo', 'demo', 'demo/hassubmit', entry => {
    entry.setName('TaskEditor.hasSubmit');
    entry.setDescription('演示 TaskEditor.hasSubmit 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 10);
    entry.setSortNumber(16);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            console.info('[示例 TaskEditor.hasSubmit] ' + task.hasSubmit());
        });
    });
});
