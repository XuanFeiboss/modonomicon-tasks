// ============================================================================
// 示例方法：TaskEditor.setCompleteWhenAdvancement
// 方法签名：
//   TaskEditor setCompleteWhenAdvancement(String advancementId)
// 作用：设置获得指定进度后自动完成。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setCompleteWhenAdvancement
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setcompletewhenadvancement', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setcompletewhenadvancement', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setcompletewhenadvancement', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setCompleteWhenAdvancement('minecraft:story/root');
        });
    });
});
