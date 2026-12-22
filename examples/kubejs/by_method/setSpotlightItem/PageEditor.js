// ============================================================================
// 示例方法：PageEditor.setSpotlightItem
// 方法签名：
//   PageEditor setSpotlightItem(String itemId)
// 作用：设置聚焦页展示的物品。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：创建最小示例书、章节和条目，进入对应页面类型的回调
ModonomiconBooks.defineBook('kjsdemo:pageeditor_setspotlightitem', book => {});
ModonomiconBooks.addCategory('kjsdemo:pageeditor_setspotlightitem', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:pageeditor_setspotlightitem', 'demo', 'demo/entry', entry => {
    entry.addSpotlightPage(page => {
        // ★ 本文件演示的方法：PageEditor.setSpotlightItem
        page.setSpotlightItem('minecraft:crafting_table');
    });
});
