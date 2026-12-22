// ============================================================================
// 示例方法：ConditionContext.getPageNumber
// 方法签名：
//   int getPageNumber()
// 作用：在条件回调中读取 ConditionContext.getPageNumber()。
// 说明：ConditionContext 只能在注册条件回调的第二个参数中获取。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_conditioncontext.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:conditioncontext_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ConditionContext.getPageNumber
// 注册条件：在回调里使用 ConditionContext.getPageNumber()
ModonomiconTasks.registerCondition('kjsdemo:ctx_getpagenumber', 'ConditionContext.getPageNumber 示例', (player, ctx) => {
    // ★ 本文件演示的方法
    console.info('[示例 ConditionContext.getPageNumber] ' + ctx.getPageNumber());
    return true;
});

// 前置上下文：向共享示例书添加本方法条目，把条件挂到页面，打开页面/条件评估时触发回调
ModonomiconBooks.addEntry('kjsdemo:conditioncontext_demo', 'demo', 'demo/getpagenumber', entry => {
    entry.setName('ConditionContext.getPageNumber');
    entry.setDescription('演示 ConditionContext.getPageNumber 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 2);
    entry.setSortNumber(3);
    entry.addTextPage(page => {
        page.setTitle('ConditionContext.getPageNumber');
        page.setText('打开本页后会评估条件并触发回调，可在日志查看输出。');
        page.setConditionKjs('kjsdemo:ctx_getpagenumber');
    });
});
