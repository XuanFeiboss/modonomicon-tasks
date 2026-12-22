// ============================================================================
// 示例方法：CategoryEditor.setBackground
// 方法签名：
//   CategoryEditor setBackground(String texture)
// 作用：设置章节地图背景纹理资源位置。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书与章节，进入 addCategory 回调拿到 CategoryEditor
ModonomiconBooks.defineBook('kjsdemo:cateditor_setbackground', book => {});
ModonomiconBooks.addCategory('kjsdemo:cateditor_setbackground', 'demo', category => {
    // ★ 本文件演示的方法：CategoryEditor.setBackground
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
});
