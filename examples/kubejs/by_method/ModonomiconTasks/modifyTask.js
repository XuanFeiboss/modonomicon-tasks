// ============================================================================
// 示例方法：ModonomiconTasks.modifyTask
// 方法签名：
//   boolean modifyTask(String taskId, Consumer<TaskEditor> modifier)
// 作用：为已有任务登记修改器，回调收到 TaskEditor。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.modifyTask
ModonomiconTasks.modifyTask('modonomicon_tasks:gather_logs', task => {
    // 回调内使用 TaskEditor 设置字段（示例负载）
    task.setTitle('采集原木（KJS modifyTask 示例）');
    task.setDescription('由 modifyTask 修改的示例任务说明。');
});
