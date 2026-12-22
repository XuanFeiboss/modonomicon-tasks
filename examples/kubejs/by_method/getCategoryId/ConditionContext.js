// ============================================================================
// 示例方法：ConditionContext.getCategoryId
// 方法签名：
//   String getCategoryId()
// 作用：在条件回调中读取 ConditionContext.getCategoryId()。
// 说明：ConditionContext 只能在注册条件回调的第二个参数中获取。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ConditionContext.getCategoryId
// 注册条件：在回调里使用 ConditionContext.getCategoryId()
ModonomiconTasks.registerCondition('kjsdemo:ctx_getcategoryid', 'ConditionContext.getCategoryId 示例', (player, ctx) => {
    // ★ 本文件演示的方法
    console.info('[示例 ConditionContext.getCategoryId] ' + ctx.getCategoryId());
    return true;
});

// 前置上下文：创建最小示例书，把条件挂到页面，打开页面/条件评估时触发回调
ModonomiconBooks.defineBook('kjsdemo:ctx_getcategoryid', book => {
    book.setName('ConditionContext.getCategoryId 示例');
});
ModonomiconBooks.addCategory('kjsdemo:ctx_getcategoryid', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:ctx_getcategoryid', 'demo', 'demo/entry', entry => {
    entry.addTextPage(page => {
        page.setTitle('ConditionContext.getCategoryId');
        page.setText('打开本页后会评估条件并触发回调，可在日志查看输出。');
        page.setConditionKjs('kjsdemo:ctx_getcategoryid');
    });
});
