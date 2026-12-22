// ============================================================================
// 示例方法：ModonomiconBooks.getEntries
// 方法签名：
//   List<EntryView> getEntries(String bookId, @Nullable String categoryId)
// 作用：返回条目列表；categoryId 为 null 时返回全书条目。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例查询内置示例书 modonomicon_tasks:guide。
//       带「前置上下文」的调用用于在玩家登录事件中查询内置示例书。
// ============================================================================

PlayerEvents.loggedIn(event => {
    // ★ 本文件演示的方法：ModonomiconBooks.getEntries
    const player = event.player;

    const allEntries = ModonomiconBooks.getEntries('modonomicon_tasks:guide', null);
    console.info('[示例 ModonomiconBooks.getEntries] 全书条目数量=' + allEntries.size());
});
