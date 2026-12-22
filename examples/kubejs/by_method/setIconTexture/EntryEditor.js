// ============================================================================
// 示例方法：EntryEditor.setIconTexture
// 方法签名：
//   EntryEditor setIconTexture(String texture, int width, int height)
// 作用：用纹理资源位置与宽高设置条目节点图标。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_seticontexture', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_seticontexture', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_seticontexture', 'demo', 'demo/entry', entry => {
    // ★ 本文件演示的方法：EntryEditor.setIconTexture
    entry.setIconTexture('modonomicon:textures/gui/book_overview.png', 16, 16);
});
