// ============================================================================
// 示例方法：PageEditor.addTask
// 方法签名：
//   PageEditor addTask(String taskId, Consumer<TaskEditor> config)
// 作用：在任务页末尾添加新任务。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/addtask', entry => {
    entry.setName('PageEditor.addTask');
    entry.setDescription('演示 PageEditor.addTask 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 0);
    entry.setSortNumber(0);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addTask
        page.addTask('example_task', task => {
            task.setTitle('新增任务');
            task.setCompleteWhenClick();
        });
    });
});
