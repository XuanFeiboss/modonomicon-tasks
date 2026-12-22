// ============================================================================
// 示例方法：ModonomiconTasks.hasCondition
// 方法签名：
//   boolean hasCondition(String conditionId)
// 作用：判断指定 KubeJS 条件是否已注册。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.hasCondition
// 前置：先注册一个示例条件
ModonomiconTasks.registerCondition('kjsdemo:example_has_condition', player => true);

const exists = ModonomiconTasks.hasCondition('kjsdemo:example_has_condition');
console.info('[示例 hasCondition] ' + exists);
