// Example KubeJS server script for Modonomicon Tasks 1.0.3+
// Place under kubejs/server_scripts/ and run /reload after editing.

// 1) Register a custom unlock condition.
//    It becomes available as "mypack:level_ten" and can be attached to tasks below,
//    or used in book JSON as {"type":"modonomicon_tasks:kjs","id":"mypack:level_ten"}.
ModonomiconTasks.registerCondition('mypack:level_ten', 'Requires 10 experience levels', (player, context) => {
    return player.experienceLevel >= 10;
});

// Simple one-argument condition (without tooltip/context)
ModonomiconTasks.registerCondition('mypack:creative_only', player => player.isCreative());

// 2) Modify an existing task. Fields you do not touch keep their original values.
ModonomiconTasks.modifyTask('modonomicon_tasks:gather_logs', task => {
    task.setTitle('砍伐橡木');
    task.setDescription('收集 4 个橡木原木。');
    task.setSubmitItem('minecraft:oak_log', 4, false); // count=4, do not consume items
    task.setRewardXp(50);
});

// 3) Change unlock/auto-complete conditions of a task.
ModonomiconTasks.modifyTask('modonomicon_tasks:planks', task => {
    task.setRequires(['modonomicon_tasks:gather_logs']); // task prerequisites
    task.addUnlockCondition('mypack:level_ten');          // extra KJS unlock condition
});
ModonomiconTasks.modifyTask('modonomicon_tasks:craft_table', task => {
    task.setCompleteWhenCondition('mypack:level_ten');    // auto-complete via KJS condition
    // Other auto-complete setters:
    // task.setCompleteWhenAdvancement('minecraft:story/root');
    // task.setCompleteWhenTask('modonomicon_tasks:planks');
    // task.setCompleteWhenTasks(['modonomicon_tasks:gather_logs', 'modonomicon_tasks:planks'], true);
    // task.clearCompleteWhen();
});

// 4) Query tasks (TaskView getters).
const tasks = ModonomiconTasks.getTasks();
console.info('Total tasks: ' + ModonomiconTasks.getTaskCount());
console.info('First task: ' + tasks[0].getId() + ' -> ' + tasks[0].getTitle());

// 5) Operate tasks for a player (use inside events where a ServerPlayer is available).
// PlayerEvents.loggedIn(event => {
//     const player = event.player;
//     ModonomiconTasks.complete(player, 'modonomicon_tasks:gather_logs');
//     ModonomiconTasks.setProgress(player, 'modonomicon_tasks:planks', 2);
//     ModonomiconTasks.addProgress(player, 'modonomicon_tasks:planks', 1, false);
//     ModonomiconTasks.reset(player, 'modonomicon_tasks:planks');
//     console.info('Completed? ' + ModonomiconTasks.isCompleted(player, 'modonomicon_tasks:gather_logs'));
//     console.info('Progress: ' + ModonomiconTasks.getProgress(player, 'modonomicon_tasks:planks'));
//     ModonomiconTasks.evaluate(player);
//     ModonomiconTasks.refresh(player);
// });
