// ============================================================================
// 示例方法：PageEditor.setImages
// 方法签名：
//   PageEditor setImages(List<String> imageIds)
// 作用：替换图片页显示的图片资源位置列表。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_setimages', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_setimages', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_setimages', 'demo', 'demo/entry', entry => {
    entry.addImagePage(page => {
        // ★ 本文件演示的方法：PageEditor.setImages
        page.setImages(['modonomicon:textures/gui/book_overview.png']);
    });
});
