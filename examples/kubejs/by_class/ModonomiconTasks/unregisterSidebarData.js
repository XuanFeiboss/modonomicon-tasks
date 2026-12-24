// ============================================================================
// 示例方法：ModonomiconTasks.unregisterSidebarData
// 方法签名：
//   boolean unregisterSidebarData(String providerId)
// 作用：注销已注册的侧栏实时数据 provider；成功移除返回 true，并触发一次重新同步
//       （引用它的侧栏条目会立即回退到静态值）。不存在时返回 false。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// 前置：先注册一个临时 provider
ModonomiconTasks.registerSidebarData('kjsdemo:example_temp_sidebar_data', player => player.getName().getString());

// ★ 本文件演示的方法：ModonomiconTasks.unregisterSidebarData
const removed = ModonomiconTasks.unregisterSidebarData('kjsdemo:example_temp_sidebar_data');
console.info('[示例 unregisterSidebarData] 已移除=' + removed);
