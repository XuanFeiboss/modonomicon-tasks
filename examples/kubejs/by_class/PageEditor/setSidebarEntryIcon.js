// ============================================================================
// 示例方法：PageEditor.setSidebarEntryIcon
// 方法签名：
//   PageEditor setSidebarEntryIcon(int index, String icon)
// 作用：为已添加的侧栏条目设置 16×16 物品图标（index 从 0 开始，文本/数据/链接条目全部计数）；
//       传入空字符串 "" 可清除该条目的图标。非空但非法的物品 ID 会抛出异常。
// 说明：链接条目没有带 icon 参数的 addSidebarLink 重载，可用本方法补上图标。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/setsidebarentryicon', entry => {
    entry.setName('PageEditor.setSidebarEntryIcon');
    entry.setDescription('演示 PageEditor.setSidebarEntryIcon 的调用。');
    entry.setIconItem('minecraft:item_frame');
    entry.setPosition(8, 6);
    entry.setSortNumber(27);
    entry.addTaskPage(page => {
        // 前置：先添加三个条目，索引依次为 0、1、2
        page.addSidebarText('提示', '旅者请先收集原木，再制作工作台。');
        page.addSidebarData('目标数量', '8 个橡木原木');
        page.addSidebarLink('相关页面：后续任务', 'modonomicon_tasks:basics/crafting_goal', -1);

        // ★ 本文件演示的方法：PageEditor.setSidebarEntryIcon
        page.setSidebarEntryIcon(0, 'minecraft:paper');          // 文本条目图标
        page.setSidebarEntryIcon(1, 'minecraft:oak_log');        // 数据条目图标
        page.setSidebarEntryIcon(2, 'minecraft:crafting_table'); // 链接条目图标
        page.setSidebarTitle('带图标的侧栏');
        page.setTitle('条目图标示例');
        page.setText('侧栏三个条目分别用 setSidebarEntryIcon 设置物品图标。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('查看图标侧栏');
            task.setCompleteWhenClick();
        });
    });
});
