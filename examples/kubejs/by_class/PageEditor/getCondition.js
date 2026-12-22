// ============================================================================
// 示例方法：PageEditor.getCondition
// 方法签名：
//   BookCondition getCondition()
// 作用：读取当前页面的解锁条件对象。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/getcondition', entry => {
    entry.setName('PageEditor.getCondition');
    entry.setDescription('演示 PageEditor.getCondition 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 2);
    entry.setSortNumber(4);
    entry.addTextPage(page => {
        // ★ 本文件演示的方法：PageEditor.getCondition
        console.info('[示例 PageEditor.getCondition] ' + String(page.getCondition()));
    });
});
