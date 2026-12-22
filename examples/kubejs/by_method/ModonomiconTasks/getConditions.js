// ============================================================================
// 示例方法：ModonomiconTasks.getConditions
// 方法签名：
//   List<String> getConditions()
// 作用：返回当前所有已注册 KubeJS 条件的 ID 列表。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.getConditions
// 前置：注册一个示例条件，便于在列表里看到它
ModonomiconTasks.registerCondition('kjsdemo:example_get_conditions', player => true);

console.info('[示例 getConditions] ' + ModonomiconTasks.getConditions());
