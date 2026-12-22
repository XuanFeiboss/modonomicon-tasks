// ============================================================================
// 示例方法：PageEditor.setEditorId
// 方法签名：
//   PageEditor setEditorId(String editorId)
// 作用：设置任务页在游戏内编辑器使用的稳定页面 ID。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入对应页面类型的回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/seteditorid', entry => {
    entry.setName('PageEditor.setEditorId');
    entry.setDescription('演示 PageEditor.setEditorId 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 6);
    entry.setSortNumber(10);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.setEditorId
        page.setEditorId('demo_task_page');
    });
});
