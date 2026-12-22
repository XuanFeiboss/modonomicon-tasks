// ============================================================================
// 示例方法：PageEditor.setEditorId
// 方法签名：
//   PageEditor setEditorId(String editorId)
// 作用：设置任务页在游戏内编辑器使用的稳定页面 ID。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_seteditorid', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_seteditorid', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_seteditorid', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.setEditorId
        page.setEditorId('demo_task_page');
    });
});
