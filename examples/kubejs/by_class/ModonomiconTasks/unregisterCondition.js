// ============================================================================
// 示例方法：ModonomiconTasks.unregisterCondition
// 方法签名：
//   boolean unregisterCondition(String conditionId)
// 作用：注销已注册的 KubeJS 条件。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       示例操作内置示例书 modonomicon_tasks:guide 的任务/条件。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.unregisterCondition
// 前置：先注册一个临时条件
ModonomiconTasks.registerCondition('kjsdemo:example_temp_condition', player => true);

const removed = ModonomiconTasks.unregisterCondition('kjsdemo:example_temp_condition');
console.info('[示例 unregisterCondition] 已移除=' + removed);
