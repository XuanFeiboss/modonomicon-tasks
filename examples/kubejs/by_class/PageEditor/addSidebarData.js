// ============================================================================
// 示例方法：PageEditor.addSidebarData
// 方法签名：
//   PageEditor addSidebarData(String key, String value)
//   PageEditor addSidebarData(String key, String value, String icon)
// 作用：向任务页右侧栏添加一行键值对数据（上方为键，下方为值）。
//       三参重载会在键左侧绘制一个 16×16 物品图标，例如 "minecraft:gold_ingot"。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/addsidebardata', entry => {
    entry.setName('PageEditor.addSidebarData');
    entry.setDescription('演示 PageEditor.addSidebarData 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(6, 6);
    entry.setSortNumber(21);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addSidebarData
        page.addSidebarData('任务类型', '物品提交', 'minecraft:book');
        page.addSidebarData('目标数量', '8 个橡木原木');
        page.addSidebarData('难度', '★☆☆☆☆');
        page.addSidebarData('所在地点', '橡木林营地');
        page.setSidebarTitle('任务数据');
        page.setTitle('数据侧栏示例');
        page.setText('右侧栏以键值对形式展示任务数据。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('查看任务数据');
            task.setCompleteWhenClick();
        });
    });
});
