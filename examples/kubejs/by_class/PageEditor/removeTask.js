// ============================================================================
// 示例方法：PageEditor.removeTask
// 方法签名：
//   PageEditor removeTask(int index)
// 作用：删除指定索引的任务。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/removetask', entry => {
    entry.setName('PageEditor.removeTask');
    entry.setDescription('演示 PageEditor.removeTask 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 4);
    entry.setSortNumber(7);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => { task.setTitle('待删除任务'); task.setCompleteWhenClick(); });
        // ★ 本文件演示的方法：PageEditor.removeTask
        page.removeTask(0);
    });
});
