// ============================================================================
// 示例方法：PageEditor.setAnchor
// 方法签名：
//   PageEditor setAnchor(String anchor)
// 作用：设置页面锚点。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/setanchor', entry => {
    entry.setName('PageEditor.setAnchor');
    entry.setDescription('演示 PageEditor.setAnchor 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 4);
    entry.setSortNumber(8);
    entry.addTextPage(page => {
        // ★ 本文件演示的方法：PageEditor.setAnchor
        page.setAnchor('demo_anchor');
    });
});
