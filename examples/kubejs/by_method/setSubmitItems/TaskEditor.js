// ============================================================================
// 示例方法：TaskEditor.setSubmitItems
// 方法签名：
//   TaskEditor setSubmitItems(List<String> itemIds, int count, boolean consume)
// 作用：要求提交物品列表中任意一种物品。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setSubmitItems
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setsubmititems', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setsubmititems', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setsubmititems', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setSubmitItems(['minecraft:oak_planks', 'minecraft:spruce_planks'], 4, false);
        });
    });
});
