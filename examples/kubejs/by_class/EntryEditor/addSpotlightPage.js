// ============================================================================
// 示例方法：EntryEditor.addSpotlightPage
// 方法签名：
//   EntryEditor addSpotlightPage(Consumer<PageEditor> config)
// 作用：在条目末尾添加聚焦物品页。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/addspotlightpage', entry => {
    entry.setName('EntryEditor.addSpotlightPage');
    entry.setDescription('演示 EntryEditor.addSpotlightPage 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 2);
    entry.setSortNumber(3);
    entry.addSpotlightPage(page => {
        // ★ 本文件演示的方法：EntryEditor.addSpotlightPage
        page.setTitle('聚焦页');
        page.setSpotlightItem('minecraft:crafting_table');
    });
});
