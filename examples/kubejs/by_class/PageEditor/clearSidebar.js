// ============================================================================
// 示例方法：PageEditor.clearSidebar
// 方法签名：
//   PageEditor clearSidebar()
// 作用：清空任务页右侧栏的全部条目、标题和默认展开设置；清空后任务页不再显示侧栏标签。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/clearsidebar', entry => {
    entry.setName('PageEditor.clearSidebar');
    entry.setDescription('演示 PageEditor.clearSidebar 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(8, 0);
    entry.setSortNumber(24);
    entry.addTaskPage(page => {
        page.setSidebarTitle('这段标题和下面的数据稍后会被清空');
        page.addSidebarData('临时数据', '稍后调用 clearSidebar() 移除');
        // ★ 本文件演示的方法：PageEditor.clearSidebar
        page.clearSidebar();
        page.setTitle('清空右侧栏示例');
        page.setText('clearSidebar() 已执行，因此这个任务页不会出现右侧栏标签。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('已清空右侧栏');
            task.setCompleteWhenClick();
        });
    });
});
