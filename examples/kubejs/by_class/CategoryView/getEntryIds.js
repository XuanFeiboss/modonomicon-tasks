// ============================================================================
// 示例方法：CategoryView.getEntryIds
// 方法签名：
//   List<String> getEntryIds()
// 作用：读取 CategoryView 的章节内全部条目 ID 列表。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例查询内置示例书 modonomicon_tasks:guide（同目录全部方法指向同一本书）。
//       带「前置上下文」的调用用于在玩家登录事件中查询内置示例书。
// ============================================================================

// ★ 本文件演示的方法：CategoryView.getEntryIds
PlayerEvents.loggedIn(event => {
    // 前置上下文：查询内置示例书取得 CategoryView
    const category = ModonomiconBooks.getCategory('modonomicon_tasks:guide', 'modonomicon_tasks:basics');
    if (!category) {
        console.info('[示例 CategoryView.getEntryIds] 未找到目标对象');
        return;
    }

    // ★ 本文件演示的方法
    console.info('[示例 CategoryView.getEntryIds] ' + category.getEntryIds());
});
