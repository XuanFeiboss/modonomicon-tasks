// ============================================================================
// 示例方法：TaskEditor.build
// 方法签名：
//   TaskDefinition build()
// 作用：将当前编辑结果构造为 TaskDefinition；正常由 API 自动调用。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.build
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_build', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_build', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_build', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            const definition = task.build();
            console.info('[示例 TaskEditor.build] 返回定义是否存在=' + (definition != null));
        });
    });
});
