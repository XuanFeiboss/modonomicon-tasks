// ============================================================================
// 示例方法：ConditionContext.getPageNumber
// 方法签名：
//   int getPageNumber()
// 作用：在条件回调中读取 ConditionContext.getPageNumber()。
// 说明：ConditionContext 只能在注册条件回调的第二个参数中获取。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ConditionContext.getPageNumber
// 注册条件：在回调里使用 ConditionContext.getPageNumber()
ModonomiconTasks.registerCondition('kjsdemo:ctx_getpagenumber', 'ConditionContext.getPageNumber 示例', (player, ctx) => {
    // ★ 本文件演示的方法
    console.info('[示例 ConditionContext.getPageNumber] ' + ctx.getPageNumber());
    return true;
});

// 前置上下文：创建最小示例书，把条件挂到页面，打开页面/条件评估时触发回调
ModonomiconBooks.defineBook('kjsdemo:ctx_getpagenumber', book => {
    book.setName('ConditionContext.getPageNumber 示例');
});
ModonomiconBooks.addCategory('kjsdemo:ctx_getpagenumber', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:ctx_getpagenumber', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => {
        page.setTitle('ConditionContext.getPageNumber');
        page.setText('打开本页后会评估条件并触发回调，可在日志查看输出。');
        page.setConditionKjs('kjsdemo:ctx_getpagenumber');
    });
});
