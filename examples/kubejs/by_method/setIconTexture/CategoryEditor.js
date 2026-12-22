// ============================================================================
// 示例方法：CategoryEditor.setIconTexture
// 方法签名：
//   CategoryEditor setIconTexture(String texture, int width, int height)
// 作用：用纹理资源位置与宽高设置章节按钮图标。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书与章节，进入 addCategory 回调拿到 CategoryEditor
ModonomiconBooks.defineBook('kjsdemo:cateditor_seticontexture', book => {});
ModonomiconBooks.addCategory('kjsdemo:cateditor_seticontexture', 'demo', category => {
    // ★ 本文件演示的方法：CategoryEditor.setIconTexture
    category.setIconTexture('modonomicon:textures/gui/book_overview.png', 16, 16);
});
