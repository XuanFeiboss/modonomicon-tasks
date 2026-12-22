// ============================================================================
// 示例方法：EntryEditor.getCondition
// 方法签名：
//   BookCondition getCondition()
// 作用：读取当前条目的解锁条件对象。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_entryeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:entryeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 EntryEditor 回调
ModonomiconBooks.addEntry('kjsdemo:entryeditor_demo', 'demo', 'demo/getcondition', entry => {
    entry.setName('EntryEditor.getCondition');
    entry.setDescription('演示 EntryEditor.getCondition 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 6);
    entry.setSortNumber(9);
    // ★ 本文件演示的方法：EntryEditor.getCondition
    console.info('[示例 EntryEditor.getCondition] ' + String(entry.getCondition()));
});
