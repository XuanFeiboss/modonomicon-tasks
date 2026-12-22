// ============================================================================
// 示例方法：PageEditor.setTitle
// 方法签名：
//   PageEditor setTitle(String title)
// 作用：设置页面标题（需页面支持标题字段）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_settitle', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_settitle', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_settitle', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => {
        // ★ 本文件演示的方法：PageEditor.setTitle
        page.setTitle('示例页面标题');
    });
});
