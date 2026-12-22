// ============================================================================
// 示例方法：BookEditor.setTextOffsets
// 方法签名：
//   BookEditor setTextOffsets(int x, int y, int width, int height)
// 作用：一次性设置书页文字区域的 X/Y 偏移与宽高偏移。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：定义一本书，进入 BookEditor 回调
ModonomiconBooks.defineBook('kjsdemo:bookeditor_settextoffsets', book => {
    // ★ 本文件演示的方法：BookEditor.setTextOffsets
    book.setTextOffsets(5, 0, -5, 0);
});
