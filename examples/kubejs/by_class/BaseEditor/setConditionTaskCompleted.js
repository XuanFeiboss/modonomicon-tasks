// ============================================================================
// 示例方法：BaseEditor.setConditionTaskCompleted
// 方法签名：
//   BaseEditor setConditionTaskCompleted(String taskId)
// 作用：要求指定任务已完成。
// 说明：BaseEditor 是 CategoryEditor / EntryEditor / PageEditor 的公共父类，同样的调用也可写在 entry / page 回调中。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_baseeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:baseeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，在条目上调用 BaseEditor 条件方法
ModonomiconBooks.addEntry('kjsdemo:baseeditor_demo', 'demo', 'demo/setconditiontaskcompleted', entry => {
    entry.setName('BaseEditor.setConditionTaskCompleted');
    entry.setDescription('演示 BaseEditor.setConditionTaskCompleted 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 6);
    entry.setSortNumber(11);
    entry.addTextPage(page => {
        page.setTitle('BaseEditor.setConditionTaskCompleted');
        page.setText('演示 BaseEditor.setConditionTaskCompleted 的条件设置。');
    });
    // ★ 本文件演示的方法：BaseEditor.setConditionTaskCompleted
    entry.setConditionTaskCompleted('modonomicon_tasks:gather_logs');
});
