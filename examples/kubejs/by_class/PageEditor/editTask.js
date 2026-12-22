// ============================================================================
// 示例方法：PageEditor.editTask
// 方法签名：
//   PageEditor editTask(int index, Consumer<TaskEditor> config)
// 作用：编辑指定索引的任务。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/edittask', entry => {
    entry.setName('PageEditor.editTask');
    entry.setDescription('演示 PageEditor.editTask 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 0);
    entry.setSortNumber(2);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => { task.setTitle('初始任务'); task.setCompleteWhenClick(); });
        // ★ 本文件演示的方法：PageEditor.editTask
        page.editTask(0, task => {
            task.setTitle('editTask 修改后的任务');
            task.setDescription('说明已修改。');
        });
    });
});
