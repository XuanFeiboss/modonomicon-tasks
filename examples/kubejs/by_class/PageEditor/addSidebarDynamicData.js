// ============================================================================
// 示例方法：PageEditor.addSidebarDynamicData
// 方法签名：
//   PageEditor addSidebarDynamicData(String key, String providerId)
//   PageEditor addSidebarDynamicData(String key, String providerId, String fallback)
//   PageEditor addSidebarDynamicData(String key, String providerId, String fallback, String icon)
// 作用：向任务页右侧栏添加一行实时更新的数据行。值由服务端 KJS provider 每 0.5 秒计算并同步；
//       未注册 provider、provider 返回 null 或抛错时显示 fallback；图标为可选 16×16 物品 ID。
// 说明：provider 需用 ModonomiconTasks.registerSidebarData('kjsdemo:example_sidebar_level', player => ...) 注册；
//       未注册时本页仍可打开并显示回退值，注册后数值会自动刷新（示例见 ModonomiconTasks/registerSidebarData.js）。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_pageeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:pageeditor_demo。
// ============================================================================

// 前置上下文：向共享示例书添加本方法条目，进入 PageEditor（任务页）回调
ModonomiconBooks.addEntry('kjsdemo:pageeditor_demo', 'demo', 'demo/addsidebardynamicdata', entry => {
    entry.setName('PageEditor.addSidebarDynamicData');
    entry.setDescription('演示 PageEditor.addSidebarDynamicData 的三个重载。');
    entry.setIconItem('minecraft:clock');
    entry.setPosition(8, 2);
    entry.setSortNumber(25);
    entry.addTaskPage(page => {
        // ★ 本文件演示的方法：PageEditor.addSidebarDynamicData
        // 重载 1：只有键与 provider，无回退值
        page.addSidebarDynamicData('冒险者等级', 'kjsdemo:example_sidebar_level');
        // 重载 2：带静态回退值
        page.addSidebarDynamicData('当前等级（回退）', 'kjsdemo:example_sidebar_level', '等待服务端数据…');
        // 重载 3：带回退值与物品图标
        page.addSidebarDynamicData('实时等级', 'kjsdemo:example_sidebar_level', '0 级', 'minecraft:experience_bottle');
        page.setSidebarTitle('实时数据');
        page.setSidebarOpenByDefault(true);
        page.setTitle('实时数据示例');
        page.setText('右侧栏三行数据由 KJS provider 实时提供；未注册 provider 时显示各自的回退值。');
        page.addTask('sidebar_demo', task => {
            task.setTitle('查看实时数据');
            task.setCompleteWhenClick();
        });
    });
});
