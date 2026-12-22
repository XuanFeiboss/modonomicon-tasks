// ============================================================================
// 示例方法：BookEditor.setTextOffsets
// 方法签名：
//   BookEditor setTextOffsets(int x, int y, int width, int height)
// 作用：一次性设置书页文字区域的 X/Y 偏移与宽高偏移。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_bookeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:bookeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：修改共享示例书，进入 BookEditor 回调
ModonomiconBooks.modifyBook('kjsdemo:bookeditor_demo', book => {
    // ★ 本文件演示的方法：BookEditor.setTextOffsets
    book.setTextOffsets(5, 0, -5, 0);
});
