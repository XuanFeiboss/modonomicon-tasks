// ============================================================================
// 示例方法：PageEditor.addSidebarDynamicText
// 方法签名：
//   PageEditor addSidebarDynamicText(String title, String providerId)
//   PageEditor addSidebarDynamicText(String title, String providerId, String fallback)
//   PageEditor addSidebarDynamicText(String title, String providerId, String fallback, String icon)
// 作用：向任务页右侧栏添加一段实时更新的文本块。正文由服务端 KJS provider 计算并同步；
//       未注册 provider、provider 返回 null 或抛错时显示 fallback；图标为可选 16×16 物品 ID。
// 说明：provider 需用 ModonomiconTasks.registerSidebarData('kjsdemo:example_sidebar_status', player => ...) 注册；
//       注册后正文每 0.5 秒检查一次变化并自动刷新。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/addsidebardynamictext', entry => {
    entry.setName('PageEditor.addSidebarDynamicText');
    entry.setDescription('演示 PageEditor.addSidebarDynamicText 的三个重载。');
    entry.setIconItem('minecraft:writable_book');
    entry.setPosition(8, 4);
    entry.setSortNumber(26);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addSidebarDynamicText
        // 重载 1：只有标题与 provider，无回退正文
        page.addSidebarDynamicText('实时状态', 'kjsdemo:example_sidebar_status');
        // 重载 2：带静态回退正文
        page.addSidebarDynamicText('当前模式（回退）', 'kjsdemo:example_sidebar_status', '等待服务端数据…');
        // 重载 3：带回退正文与物品图标
        page.addSidebarDynamicText('玩家状态', 'kjsdemo:example_sidebar_status', '未知模式', 'minecraft:compass');
        page.setSidebarTitle('实时文本');
        page.setSidebarOpenByDefault(true);
        page.setTitle('实时文本示例');
        page.setText('右侧栏文本块的正文由 KJS provider 实时提供；未注册 provider 时显示回退正文。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('查看实时文本');
            task.setCompleteWhenClick();
        });
    });
});
