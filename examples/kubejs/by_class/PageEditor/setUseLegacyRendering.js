// ============================================================================
// 示例方法：PageEditor.setUseLegacyRendering
// 方法签名：
//   PageEditor setUseLegacyRendering(boolean value)
// 作用：设置图片页是否使用旧版渲染方式。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/setuselegacyrendering', entry => {
    entry.setName('PageEditor.setUseLegacyRendering');
    entry.setDescription('演示 PageEditor.setUseLegacyRendering 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 10);
    entry.setSortNumber(16);
    entry.addImagePage(page => {
        // ★ 本文件演示的方法：PageEditor.setUseLegacyRendering
        page.setUseLegacyRendering(false);
    });
});
