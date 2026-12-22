// ============================================================================
// 示例方法：TaskEditor.setRewardCommand
// 方法签名：
//   TaskEditor setRewardCommand(String command)
// 作用：设置首次完成时执行的服务器命令，支持 {player} 占位符。
// 用法：将本类目录整体复制到 kubejs/server_scripts/（保留 00_shared_taskeditor.js）后执行 /reload；
//       同目录所有方法统一指向共享示例书 kjsdemo:taskeditor_demo。
//       带「前置上下文」的调用用于把本示例接入共享示例书，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setRewardCommand
// 前置上下文：向共享示例书添加本方法条目，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.addEntry('kjsdemo:taskeditor_demo', 'demo', 'demo/setrewardcommand', entry => {
    entry.setName('TaskEditor.setRewardCommand');
    entry.setDescription('演示 TaskEditor.setRewardCommand 的调用。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(2, 20);
    entry.setSortNumber(31);
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setRewardCommand('say {player} 完成了示例任务');
        });
    });
});
