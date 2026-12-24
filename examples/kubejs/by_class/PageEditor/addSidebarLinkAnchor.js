// ============================================================================
// 示例方法：PageEditor.addSidebarLinkAnchor
// 方法签名：
//   PageEditor addSidebarLinkAnchor(String label, String entryId, String anchor)                    // 同书
//   PageEditor addSidebarLinkAnchor(String label, String bookId, String entryId, String anchor)    // 任意书
// 作用：向任务页右侧栏添加一个按页面锚点（anchor）定位的可点击链接，点击后直接打开目标条目的锚点页。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/addsidebarlinkanchor', entry => {
    entry.setName('PageEditor.addSidebarLinkAnchor');
    entry.setDescription('演示 PageEditor.addSidebarLinkAnchor 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(6, 10);
    entry.setSortNumber(23);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addSidebarLinkAnchor（同书，按锚点）
        page.addSidebarLinkAnchor('本条目锚点页', 'kjsdemo:demo/addsidebarlinkanchor', 'sidebar_anchor_target');
        // ★ 重载：跨书，按锚点
        page.addSidebarLinkAnchor('内置指南：最终任务锚点', 'modonomicon_tasks', 'modonomicon_tasks:basics/crafting_goal', 'final_tasks');
        page.setSidebarTitle('锚点链接');
        page.setTitle('锚点链接侧栏示例');
        page.setText('点击侧栏链接会直接跳到目标条目的指定锚点页。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('打开锚点页面');
            task.setCompleteWhenClick();
        });
    });

    // 同条目追加一个带 anchor 的页面，作为上面 3 参数重载的目标页
    entry.addTextPage(page => {
        page.setAnchor('sidebar_anchor_target');
        page.setTitle('锚点目标页');
        page.setText('这是任务页侧栏锚点链接指向的页面。');
    });
});
