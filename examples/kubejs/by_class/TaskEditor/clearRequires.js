// ============================================================================
// 示例方法：TaskEditor.clearRequires
// 方法签名：
//   TaskEditor clearRequires()
// 作用：移除全部前置任务，保留 KJS 解锁条件。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_taskeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:taskeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.clearRequires
// 前置上下文：向共享示例书添加本方法条目，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.addEntry('kjsdemo:taskeditor_demo', 'demo', 'demo/clearrequires', entry => {
    entry.setName('TaskEditor.clearRequires');
    entry.setDescription('演示 TaskEditor.clearRequires 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 2);
    entry.setSortNumber(5);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // 前置数据
            task.setRequires(['kjsdemo:prerequisite_task']);
            // ★ 本文件演示的方法
            task.clearRequires();
        });
    });
});
