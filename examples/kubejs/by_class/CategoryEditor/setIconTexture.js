// ============================================================================
// 示例方法：CategoryEditor.setIconTexture
// 方法签名：
//   CategoryEditor setIconTexture(String texture, int width, int height)
// 作用：用纹理资源位置与宽高设置章节按钮图标。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_categoryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:cateditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：修改共享示例章节，进入 CategoryEditor 回调
ModonomiconBooks.modifyCategory('kjsdemo:cateditor_demo', 'demo', category => {
    // ★ 本文件演示的方法：CategoryEditor.setIconTexture
    category.setIconTexture('modonomicon:textures/gui/book_overview.png', 16, 16);
});
