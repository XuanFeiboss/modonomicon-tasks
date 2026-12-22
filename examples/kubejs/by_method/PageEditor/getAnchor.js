// ============================================================================
// 示例方法：PageEditor.getAnchor
// 方法签名：
//   String getAnchor()
// 作用：返回当前页面锚点。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_getanchor', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_getanchor', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_getanchor', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => {
        page.setAnchor('demo_anchor');
        // ★ 本文件演示的方法：PageEditor.getAnchor
        console.info('[示例 PageEditor.getAnchor] ' + page.getAnchor());
    });
});
