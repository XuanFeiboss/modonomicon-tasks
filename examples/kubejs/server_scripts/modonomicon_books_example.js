// Modonomicon Tasks 1.1.0+ 书籍与任务脚本示例
// 放到 kubejs/server_scripts/ 中，在游戏内执行 /reload 后生效。
// 全局对象：ModonomiconBooks（别名 Modonomicon）用于书籍结构，ModonomiconTasks 用于任务进度与条件。

// 0) 注册一个 KubeJS 条件，可供书页/条目/任务条件引用
ModonomiconTasks.registerCondition('mypack:level_ten', '需要 10 级经验', (player, context) => {
    return player.experienceLevel >= 10;
});

// 1) 修改模组内置示例书：改书名字与章节排序、条目位置，并向已有条目追加一页
ModonomiconBooks.modifyBook('modonomicon_tasks:guide', book => {
    book.setName('模组秘典：任务（脚本版）');
    book.setDescription('由 KubeJS 在运行时修改的示例书。');
    book.setDefaultTitleColor(0x6B4A1E);
});

ModonomiconBooks.modifyCategory('modonomicon_tasks:guide', 'modonomicon_tasks:basics', category => {
    category.setName('任务入门（已由脚本调整）');
    category.setSortNumber(0);
});

ModonomiconBooks.modifyEntry('modonomicon_tasks:guide', 'modonomicon_tasks:basics/first_steps', entry => {
    entry.setIconItem('minecraft:oak_log');
    entry.addTextPage(page => {
        page.setAnchor('kjs_note');
        page.setTitle('来自 KubeJS 的附页');
        page.setUseMarkdownTitle(false);
        page.setShowTitleSeparator(true);
        page.setText('这一页由 **KubeJS** 在运行时追加，不会修改磁盘上的原始 JSON。\n\n- `/reload` 后自动恢复并重新应用\n- 删除脚本后自动恢复原样 ');
    });
});

// 2) 用 defineBook 定义一整本新书（同 ID 已存在时会替换为脚本生成的版本）
ModonomiconBooks.defineBook('mypack:studio_example', book => {
    book.setName('工作室示例书');
    book.setDescription('演示如何用 KubeJS 定义书籍、章节、条目、页面与任务。');
    book.setTooltip('KubeJS 书籍脚本示例');
    book.setCreativeTab('misc');
    book.setModel('modonomicon:modonomicon_green');
    book.setBookOverviewTexture('modonomicon:textures/gui/book_overview.png');
    book.setFrameTexture('modonomicon:textures/gui/book_frame.png');
    book.setBookContentTexture('modonomicon:textures/gui/book_content.png');
    book.setCraftingTexture('modonomicon:textures/gui/crafting_textures.png');
    book.setTurnPageSound('modonomicon:turn_page');
    book.setSinglePageTexture('modonomicon:textures/gui/single_page_entry.png');
    book.setFont('modonomicon:default');
    book.setDisplayMode('node');
    book.setPageDisplayMode('double_page');
    book.setGenerateBookItem(false);
    book.setCategoryButtonIconScale(1.0);
    book.setTextOffsets(5, 0, -5, 0);
});

ModonomiconBooks.addCategory('mypack:studio_example', 'mypack:getting_started', category => {
    category.setName('开始探索');
    category.setDescription('第一个章节示例。');
    category.setIconItem('minecraft:oak_log');
    category.setSortNumber(0);
    category.setDisplayMode('node');
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
    category.setBackgroundSize(512, 512);
    category.setMaxScroll(512, 256);
    category.setBackgroundTextureZoomMultiplier(1.0);
    category.setEntryTextures('modonomicon:textures/gui/entry_textures.png');
    category.setShowCategoryButton(true);
});

ModonomiconBooks.addEntry('mypack:studio_example', 'mypack:getting_started', 'mypack:getting_started/first_steps', entry => {
    entry.setName('第一步');
    entry.setDescription('阅读介绍页并完成任务。');
    entry.setIconItem('minecraft:oak_log');
    entry.setPosition(0, 0);
    entry.setSortNumber(0);
    entry.setBackgroundIndices(0, 0);
    entry.setHideWhileLocked(false);
    entry.setShowWhenAnyParentUnlocked(false);

    // 文本页
    entry.addTextPage(page => {
        page.setAnchor('welcome');
        page.setTitle('欢迎，旅者');
        page.setUseMarkdownTitle(false);
        page.setShowTitleSeparator(true);
        page.setText('欢迎来到 **工作室示例书**。\n\n- 下方任务页展示底部任务提示行\n- 悬停底部图标查看完整要求');
    });

    // 任务页：可定义多个任务
    entry.addTaskPage(page => {
        page.setAnchor('tasks');
        page.setTitle('最初的准备');
        page.setUseMarkdownTitle(false);
        page.setShowTitleSeparator(true);
        page.setText('收集原木并完成木板任务，后面的内容会通过任务完成条件自动解锁。');
        page.setEditorId('studio_tasks');

        page.addTask('gather_logs', task => {
            task.setTitle('收集橡木原木');
            task.setDescription('砍伐橡木并带回 8 个橡木原木。');
            task.setIcon('minecraft:oak_log');
            task.setSubmitItem('minecraft:oak_log', 8, true);
            task.setRewardXp(5);
            task.setRewardItems(['minecraft:apple']);
        });

        page.addTask('planks', task => {
            task.setTitle('制作木板');
            task.setDescription('提交任意 4 个木板。');
            task.setIcon('minecraft:oak_planks');
            task.setSubmitTag('minecraft:planks', 4, true);
            task.setRequires(['gather_logs']);
            task.setRewardXp(2);
        });

        page.addTask('craft_table', task => {
            task.setTitle('制作工作台');
            task.setDescription('获得进度「石器时代」后自动完成。');
            task.setIcon('minecraft:crafting_table');
            task.clearSubmit();
            task.setRequires(['planks']);
            task.setCompleteWhenAdvancement('minecraft:story/root');
            task.setRewardXp(10);
        });
    });

    // 聚焦页
    entry.addSpotlightPage(page => {
        page.setAnchor('spotlight');
        page.setTitle('工作台');
        page.setShowTitleSeparator(true);
        page.setText('工作台是绝大多数合成配方的起点。');
        page.setSpotlightItem('minecraft:crafting_table');
    });

    // 条件页面：满足“任务已完成”后可见
    entry.addTextPage(page => {
        page.setAnchor('unlocked');
        page.setTitle('新的发现');
        page.setText('你已经完成了「收集橡木原木」，这一页已解锁。');
        page.setConditionTaskCompleted('gather_logs');
    });
});

// 3) 查询示例（服务端脚本控制台可查看）
const books = ModonomiconBooks.getBooks();
console.info('[BookStudio] loaded books = ' + books.size());
const categories = ModonomiconBooks.getCategories('mypack:studio_example');
if (categories.length > 0) {
    console.info('[BookStudio] first category = ' + categories[0].getName());
}

// 4) 其他可用的修改入口（按需取消注释）：
// ModonomiconBooks.addCategory('mypack:studio_example', 'mypack:magic', category => {
//     category.setName('神秘学');
//     category.setIconItem('minecraft:amethyst_shard');
// });
// ModonomiconBooks.modifyBook('modonomicon_tasks:guide', book => book.setTooltip('新的提示'));
// ModonomiconBooks.removeEntry('mypack:studio_example', 'mypack:getting_started/first_steps');
// ModonomiconBooks.removeCategory('mypack:studio_example', 'mypack:getting_started');
// ModonomiconBooks.removeBook('mypack:studio_example');