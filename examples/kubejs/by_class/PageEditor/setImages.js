// ============================================================================
// 示例方法：PageEditor.setImages
// 方法签名：
//   PageEditor setImages(List<String> imageIds)
// 作用：替换图片页显示的图片资源位置列表。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/setimages', entry => {
    entry.setName('PageEditor.setImages');
    entry.setDescription('演示 PageEditor.setImages 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(4, 6);
    entry.setSortNumber(11);
    entry.addImagePage(page => {
        // ★ 本文件演示的方法：PageEditor.setImages
        page.setImages(['modonomicon:textures/gui/book_overview.png']);
    });
});
