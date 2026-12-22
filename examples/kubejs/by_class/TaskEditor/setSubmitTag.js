// ============================================================================
// 示例方法：TaskEditor.setSubmitTag
// 方法签名：
//   TaskEditor setSubmitTag(String tagId, int count)
//   TaskEditor setSubmitTag(String tagId, int count, boolean consume)
// 作用：要求提交属于指定标签的物品（两种重载）。
// 说明：文件内同时演示了该方法的两个重载。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_taskeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:taskeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setSubmitTag
// 前置上下文：向共享示例书添加本方法条目，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.addEntry('kjsdemo:taskeditor_demo', 'demo', 'demo/setsubmittag', entry => {
    entry.setName('TaskEditor.setSubmitTag');
    entry.setDescription('演示 TaskEditor.setSubmitTag 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 24);
    entry.setSortNumber(37);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            // 重载 1：默认完成时消耗物品
            task.setSubmitTag('minecraft:planks', 4);
            // 重载 2：第三个参数指定是否消耗
            task.setSubmitTag('minecraft:planks', 4, false);
        });
    });
});
