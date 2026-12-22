// ============================================================================
// 示例方法：BaseEditor.setConditionAdvancement
// 方法签名：
//   BaseEditor setConditionAdvancement(String advancementId)
// 作用：要求玩家已获得指定进度。
// 说明：BaseEditor 是 CategoryEditor / EntryEditor / PageEditor 的公共父类，同样的调用也可写在 entry / page 回调中。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_baseeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:baseeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，在条目上调用 BaseEditor 条件方法
ModonomiconBooks.addEntry('kjsdemo:baseeditor_demo', 'demo', 'demo/setconditionadvancement', entry => {
    entry.setName('BaseEditor.setConditionAdvancement');
    entry.setDescription('演示 BaseEditor.setConditionAdvancement 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 2);
    entry.setSortNumber(3);
    entry.addTextPage(page => {
        page.setTitle('BaseEditor.setConditionAdvancement');
        page.setText('演示 BaseEditor.setConditionAdvancement 的条件设置。');
    });
    // ★ 本文件演示的方法：BaseEditor.setConditionAdvancement
    entry.setConditionAdvancement('minecraft:story/root');
});
