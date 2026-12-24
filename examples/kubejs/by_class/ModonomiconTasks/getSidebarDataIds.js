// ============================================================================
// 示例方法：ModonomiconTasks.getSidebarDataIds
// 方法签名：
//   List<String> getSidebarDataIds()
// 作用：返回当前所有已注册侧栏实时数据 provider 的完整 ID 列表（按字母序，已带命名空间）。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload。
//       带「前置上下文」的调用仅用于让本方法示例独立可运行。
// ============================================================================

// 前置：注册一个临时 provider 供列举
ModonomiconTasks.registerSidebarData('kjsdemo:example_temp_sidebar_data', player => player.isCreative());

// ★ 本文件演示的方法：ModonomiconTasks.getSidebarDataIds
const ids = ModonomiconTasks.getSidebarDataIds();
console.info('[示例 getSidebarDataIds] 共 ' + ids.size() + ' 个 provider：' + ids);

// 清理前置上下文
ModonomiconTasks.unregisterSidebarData('kjsdemo:example_temp_sidebar_data');
