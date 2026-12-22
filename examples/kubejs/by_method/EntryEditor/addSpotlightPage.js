// ============================================================================
// 示例方法：EntryEditor.addSpotlightPage
// 方法签名：
//   EntryEditor addSpotlightPage(Consumer<PageEditor> config)
// 作用：在条目末尾添加聚焦物品页。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节，进入 addEntry 回调拿到 EntryEditor
ModonomiconBooks.defineBook('kjsdemo:entryeditor_addspotlightpage', book => {});
ModonomiconBooks.addCategory('kjsdemo:entryeditor_addspotlightpage', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:entryeditor_addspotlightpage', 'demo', 'demo/entry', entry => {
    entry.addSpotlightPage(page => {
        // ★ 本文件演示的方法：EntryEditor.addSpotlightPage
        page.setTitle('聚焦页');
        page.setSpotlightItem('minecraft:crafting_table');
    });
});
