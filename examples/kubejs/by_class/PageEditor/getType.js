// ============================================================================
// 示例方法：PageEditor.getType
// 方法签名：
//   String getType()
// 作用：返回当前页面类型 ID。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/gettype', entry => {
    entry.setName('PageEditor.getType');
    entry.setDescription('演示 PageEditor.getType 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 4);
    entry.setSortNumber(6);
    entry.addTextPage(page => {
        // ★ 本文件演示的方法：PageEditor.getType
        console.info('[示例 PageEditor.getType] ' + page.getType());
    });
});
