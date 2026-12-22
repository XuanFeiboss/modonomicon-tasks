// ============================================================================
// 示例方法：ModonomiconTasks.registerCondition
// 方法签名：
//   boolean registerCondition(String conditionId, Predicate<ServerPlayer> predicate)
//   boolean registerCondition(String conditionId, String tooltip, BiPredicate<ServerPlayer, ConditionContext> predicate)
// 作用：注册 KubeJS 自定义解锁条件（两种重载）。
// 说明：两个重载都调用一次；条件 ID 建议带命名空间。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.registerCondition
// 重载 1：只有 player 参数
ModonomiconTasks.registerCondition('kjsdemo:example_simple_condition', player => {
    return player.experienceLevel >= 10;
});

// 重载 2：带 tooltip 与 ConditionContext
ModonomiconTasks.registerCondition('kjsdemo:example_context_condition', '需要 10 级经验', (player, ctx) => {
    return player.experienceLevel >= 10;
});
