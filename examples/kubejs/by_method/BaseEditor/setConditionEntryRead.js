// ============================================================================
// 示例方法：BaseEditor.setConditionEntryRead
// 方法签名：
//   BaseEditor setConditionEntryRead(String entryId)
// 作用：要求指定条目已阅读。
// 说明：BaseEditor 是 CategoryEditor / EntryEditor / PageEditor 的公共父类，同样的调用也可写在 entry / page 回调中。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书与章节，进入 addCategory 回调拿到 CategoryEditor
ModonomiconBooks.defineBook('kjsdemo:baseeditor_setconditionentryread', book => {});
ModonomiconBooks.addCategory('kjsdemo:baseeditor_setconditionentryread', 'demo', category => {
    // ★ 本文件演示的方法：BaseEditor.setConditionEntryRead
    category.setConditionEntryRead('modonomicon_tasks:basics/first_steps');
});
