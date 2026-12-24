// ============================================================================
// 示例方法：PageEditor.addSidebarLink
// 方法签名：
//   PageEditor addSidebarLink(String label, String entryId)                               // 同书，默认页
//   PageEditor addSidebarLink(String label, String entryId, int page)                    // 同书，指定页（从 0 开始）
//   PageEditor addSidebarLink(String label, String bookId, String entryId, int page)     // 任意书，page 传 -1 表示默认页
// 作用：向任务页右侧栏添加可点击的页面链接，点击后通过 Modonomicon 打开对应条目页面。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/addsidebarlink', entry => {
    entry.setName('PageEditor.addSidebarLink');
    entry.setDescription('演示 PageEditor.addSidebarLink 的各个重载。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(6, 8);
    entry.setSortNumber(22);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addSidebarLink（同书，默认页）
        page.addSidebarLink('同书示例：addSidebarText', 'kjsdemo:demo/addsidebartext');
        // ★ 重载：同书，指定 0-based 页码
        page.addSidebarLink('同书示例：addSidebarData（第 1 页）', 'kjsdemo:demo/addsidebardata', 0);
        // ★ 重载：跨书链接，bookId + entryId + page（-1 使用条目默认/记住的页面）
        page.addSidebarLink('内置指南：后续任务', 'modonomicon_tasks', 'modonomicon_tasks:basics/crafting_goal', -1);
        page.setSidebarTitle('关联页面');
        page.setTitle('页面链接侧栏示例');
        page.setText('右侧栏中的蓝色链接可以直接打开其他书页。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('打开一个关联页面');
            task.setCompleteWhenClick();
        });
    });
});
