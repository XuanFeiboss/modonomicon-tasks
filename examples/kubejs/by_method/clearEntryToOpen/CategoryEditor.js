// ============================================================================
// 示例方法：CategoryEditor.clearEntryToOpen
// 方法签名：
//   CategoryEditor clearEntryToOpen()
// 作用：取消章节自动打开的条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书与章节，进入 addCategory 回调拿到 CategoryEditor
ModonomiconBooks.defineBook('kjsdemo:cateditor_clearentrytoopen', book => {});
ModonomiconBooks.addCategory('kjsdemo:cateditor_clearentrytoopen', 'demo', category => {
    // ★ 本文件演示的方法：CategoryEditor.clearEntryToOpen
    // 前置数据
    category.setEntryToOpen('demo/entry');
    // ★ 本文件演示的方法
    category.clearEntryToOpen();
});
