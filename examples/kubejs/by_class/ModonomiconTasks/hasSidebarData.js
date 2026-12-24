// ============================================================================
// 示例方法：ModonomiconTasks.hasSidebarData
// 方法签名：
//   boolean hasSidebarData(String providerId)
// 作用：判断指定 ID 的侧栏实时数据 provider 是否已注册；不带命名空间时按 modonomicon_tasks: 解析。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// 前置：注册一个临时 provider 供查询
ModonomiconTasks.registerSidebarData('kjsdemo:example_temp_sidebar_data', player => player.experienceLevel);

// ★ 本文件演示的方法：ModonomiconTasks.hasSidebarData
const exists = ModonomiconTasks.hasSidebarData('kjsdemo:example_temp_sidebar_data');
const missing = ModonomiconTasks.hasSidebarData('kjsdemo:not_registered');
console.info('[示例 hasSidebarData] 已注册=' + exists + '，不存在的 ID=' + missing);

// 清理前置上下文
ModonomiconTasks.unregisterSidebarData('kjsdemo:example_temp_sidebar_data');
