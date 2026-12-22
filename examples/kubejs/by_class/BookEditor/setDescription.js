// ============================================================================
// 示例方法：BookEditor.setDescription
// 方法签名：
//   BookEditor setDescription(String description)
// 作用：设置书籍描述文本。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_bookeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:bookeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：修改共享示例书，进入 BookEditor 回调
ModonomiconBooks.modifyBook('kjsdemo:bookeditor_demo', book => {
    // ★ 本文件演示的方法：BookEditor.setDescription
    book.setDescription('一本演示 BookEditor.setDescription 的示例书。');
});
