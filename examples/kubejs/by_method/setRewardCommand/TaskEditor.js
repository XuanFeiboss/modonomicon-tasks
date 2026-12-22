// ============================================================================
// 示例方法：TaskEditor.setRewardCommand
// 方法签名：
//   TaskEditor setRewardCommand(String command)
// 作用：设置首次完成时执行的服务器命令，支持 {player} 占位符。
// 用法：本文件可单独复制到 kubejs/server_scripts/ 后执行 /reload；
//       带「前置上下文」的调用仅用于让本示例独立可运行，目标是下面标注的一个方法。
// ============================================================================

// ★ 本文件演示的方法：TaskEditor.setRewardCommand
// 前置上下文：创建最小示例书，进入 addTask 回调拿到 TaskEditor
ModonomiconBooks.defineBook('kjsdemo:taskeditor_setrewardcommand', book => {});
ModonomiconBooks.addCategory('kjsdemo:taskeditor_setrewardcommand', 'demo', category => {});
ModonomiconBooks.addEntry('kjsdemo:taskeditor_setrewardcommand', 'demo', 'demo/entry', entry => {
    entry.addTaskPage(page => {
        page.addTask('example_task', task => {
            task.setRewardCommand('say {player} 完成了示例任务');
        });
    });
});
