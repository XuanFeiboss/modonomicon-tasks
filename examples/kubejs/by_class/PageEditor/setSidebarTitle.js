// ============================================================================
// 示例方法：PageEditor.setSidebarTitle
// 方法签名：
//   PageEditor setSidebarTitle(String title)
// 作用：设置任务页右侧栏标题；标题为空时显示默认的“任务资料”。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/setsidebartitle', entry => {
    entry.setName('PageEditor.setSidebarTitle');
    entry.setDescription('演示 PageEditor.setSidebarTitle 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(6, 0);
    entry.setSortNumber(18);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.setSidebarTitle
        page.setSidebarTitle('冒险者手册');
        page.addSidebarData('适用任务', '任务页右侧栏示例');
        page.setTitle('右侧栏标题示例');
        page.setText('右上角的侧栏标签可以打开右侧栏。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('查看右侧栏');
            task.setCompleteWhenClick();
        });
    });
});
