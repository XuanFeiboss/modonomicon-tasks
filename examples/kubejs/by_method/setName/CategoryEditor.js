// ============================================================================
// 示例方法：CategoryEditor.setName
// 方法签名：
//   CategoryEditor setName(String name)
// 作用：设置章节名称。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书与章节，进入 addCategory 回调拿到 CategoryEditor
ModonomiconBooks.defineBook('kjsdemo:cateditor_setname', book => {});
ModonomiconBooks.addCategory('kjsdemo:cateditor_setname', 'demo', category => {
    // ★ 本文件演示的方法：CategoryEditor.setName
    category.setName('示例章节');
});
