// ============================================================================
// 示例方法：PageEditor.addSidebarText
// 方法签名：
//   PageEditor addSidebarText(String title, String text)
//   PageEditor addSidebarText(String title, String text, String icon)
// 作用：向任务页右侧栏添加一段带标题的正文（支持换行，文字会自动换行并可滚动查看）。
//       三参重载会在文本左侧绘制一个 16×16 物品图标，例如 "minecraft:paper"。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/addsidebartext', entry => {
    entry.setName('PageEditor.addSidebarText');
    entry.setDescription('演示 PageEditor.addSidebarText 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(6, 4);
    entry.setSortNumber(20);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addSidebarText
        page.addSidebarText('任务背景', '旅者受村长委托，需要准备一些基础物资。\n\n收集完成后向村长交付即可。');
        page.addSidebarText('奖励提示', '完成任务会获得少量经验与食物。', 'minecraft:paper');
        page.setSidebarTitle('文本资料');
        page.setTitle('文本侧栏示例');
        page.setText('右侧栏展示两段文本，可在侧栏内滚动查看。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('查看任务背景');
            task.setCompleteWhenClick();
        });
    });
});
