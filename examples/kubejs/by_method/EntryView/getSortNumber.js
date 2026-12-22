// ============================================================================
// 示例方法：EntryView.getSortNumber
// 方法签名：
//   int getSortNumber()
// 作用：读取 EntryView 的条目排序号。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：EntryView.getSortNumber
PlayerEvents.loggedIn(event => {
    // 前置上下文：查询内置示例书取得 EntryView
    const entry = ModonomiconBooks.getEntry('modonomicon_tasks:guide', 'modonomicon_tasks:basics/first_steps');
    if (!entry) {
        console.info('[示例 EntryView.getSortNumber] 未找到目标对象');
        return;
    }

    // ★ 本文件演示的方法
    console.info('[示例 EntryView.getSortNumber] ' + entry.getSortNumber());
});
