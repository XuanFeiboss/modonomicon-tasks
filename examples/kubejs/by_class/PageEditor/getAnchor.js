// ============================================================================
// 示例方法：PageEditor.getAnchor
// 方法签名：
//   String getAnchor()
// 作用：返回当前页面锚点。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/getanchor', entry => {
    entry.setName('PageEditor.getAnchor');
    entry.setDescription('演示 PageEditor.getAnchor 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 2);
    entry.setSortNumber(3);
    entry.addTextPage(page => {
        page.setAnchor('demo_anchor');
        // ★ 本文件演示的方法：PageEditor.getAnchor
        console.info('[示例 PageEditor.getAnchor] ' + page.getAnchor());
    });
});
