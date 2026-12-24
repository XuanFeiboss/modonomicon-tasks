// ============================================================================
// 示例方法：ModonomiconTasks.registerSidebarData
// 方法签名：
//   boolean registerSidebarData(String providerId, Function<ServerPlayer, Object> provider)
// 作用：注册任务页右侧栏的实时数据 provider。服务端每 10 tick（0.5 秒）为每个在线玩家调用一次回调，
//       仅在值变化时把 providerId -> 文本 同步给该玩家客户端。
// 回调返回值：String、Number（整数会去掉 .0）、Boolean、Component 或任意对象（转字符串）；
//       返回 null 或抛出异常时，侧栏显示条目的静态回退值；值过长会截断到 512 字符。
// 说明：providerId 不带命名空间时默认加到 modonomicon_tasks: 下；脚本重载时自动清空重新注册。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       配合 PageEditor.addSidebarDynamicData / addSidebarDynamicText 在任务页引用这些 ID。
// ============================================================================

// ★ 本文件演示的方法：ModonomiconTasks.registerSidebarData
// 返回数字：侧栏数据行中整数 10 会显示为 "10" 而不是 "10.0"
const registeredLevel = ModonomiconTasks.registerSidebarData('kjsdemo:example_sidebar_level', player => {
    return player.experienceLevel;
});
console.info('[示例 registerSidebarData] 等级 provider 已注册=' + registeredLevel);

// 返回字符串：用于实时文本块
const registeredStatus = ModonomiconTasks.registerSidebarData('kjsdemo:example_sidebar_status', player => {
    return player.isCreative() ? '当前：创造模式' : '当前：生存模式';
});
console.info('[示例 registerSidebarData] 状态 provider 已注册=' + registeredStatus);
