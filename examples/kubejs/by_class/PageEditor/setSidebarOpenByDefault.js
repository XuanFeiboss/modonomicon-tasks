// ============================================================================
// 示例方法：PageEditor.setSidebarOpenByDefault
// 方法签名：
//   PageEditor setSidebarOpenByDefault(boolean value)
// 作用：设置第一次打开此任务页时右侧栏是否默认展开，默认 false（收起，仅显示侧栏标签）。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/setsidebaropenbydefault', entry => {
    entry.setName('PageEditor.setSidebarOpenByDefault');
    entry.setDescription('演示 PageEditor.setSidebarOpenByDefault 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(6, 2);
    entry.setSortNumber(19);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.setSidebarOpenByDefault
        page.setSidebarOpenByDefault(true);
        page.setSidebarTitle('默认展开的右侧栏');
        page.addSidebarText('说明', '进入此任务页时右侧栏会直接展开，点击标签或右上角 X 可以收起。');
        page.setTitle('默认展开示例');
        page.setText('页面打开后右侧栏默认处于展开状态。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('查看默认展开的右侧栏');
            task.setCompleteWhenClick();
        });
    });
});
