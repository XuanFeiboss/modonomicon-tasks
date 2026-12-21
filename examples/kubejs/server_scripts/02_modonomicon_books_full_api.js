// ============================================================================
// Modonomicon Tasks — KubeJS 全 API 示例（书籍 / 章节 / 条目 / 页面 / 任务编辑）
//
// 适用环境：Minecraft 1.21.1 / NeoForge / KubeJS 2101 / Modonomicon Tasks 1.1.4+
// 放置位置：kubejs/server_scripts/02_modonomicon_books_full_api.js
//
// 覆盖内容：
//   - ModonomiconBooks（别名 Modonomicon）全部公开方法
//   - BookView / CategoryView / EntryView 全部只读 getter
//   - BookEditor / CategoryEditor / EntryEditor / PageEditor 全部方法
//   - BaseEditor 全部条件方法（在 CategoryEditor、EntryEditor、PageEditor 三种编辑器上各调用一遍）
//   - TaskEditor 全部 getter / setter（含全部重载），在 addTask / editTask 中演示
//   - 全部页面类型：text、task、spotlight、image、empty、自定义 JSON 页面
//   - removeBook / removeCategory / removeEntry 在临时演示书 kjsdemo:crud_lab 上执行，
//     执行完自动清理，不会留下垃圾书
//
// 生成的书：kjsdemo:all_api
// 获取示例书：/give @s modonomicon:modonomicon[modonomicon:book_id="kjsdemo:all_api"]
// ============================================================================

// ----------------------------------------------------------------------------
// 0. 注册本示例书用到的 KubeJS 条件
// ----------------------------------------------------------------------------
ModonomiconTasks.registerCondition('kjsdemo:book_always_true', '总是为真（书籍 API 示例）', (player, ctx) => true);
ModonomiconTasks.registerCondition('kjsdemo:book_level_ten', '需要 10 级经验（书籍 API 示例）', (player, ctx) => {
    return player.experienceLevel >= 10;
});

// ----------------------------------------------------------------------------
// 辅助函数
// ----------------------------------------------------------------------------

// 生成一个标准 modonomicon:text 页面 JSON，供 addPageJson / insertPage 使用
function makeTextPageJson(anchor, title, text) {
    return JSON.stringify({
        type: 'modonomicon:text',
        anchor: anchor,
        condition: { type: 'modonomicon:none' },
        title: title,
        use_markdown_in_title: false,
        show_title_separator: true,
        text: text
    });
}

function logTaskEditorSnapshot(tag, task) {
    // TaskEditor 全部 getter
    console.info('[' + tag + '] id=' + task.getId()
        + ', title=' + task.getTitle()
        + ', description=' + task.getDescription()
        + ', hasSubmit=' + task.hasSubmit()
        + ', submitCount=' + task.getSubmitCount()
        + ', submitConsume=' + task.isSubmitConsume()
        + ', requires=' + task.getRequires()
        + ', unlockConditions=' + task.getUnlockConditions()
        + ', rewardXp=' + task.getRewardXp()
        + ', rewardCommand=' + task.getRewardCommand()
        + ', hideWhenLocked=' + task.isHideWhenLocked()
        + ', dirty=' + task.isDirty());
}

function logTaskViewSnapshot(tag, task) {
    // TaskView 全部 getter
    console.info('[' + tag + '] id=' + task.getId()
        + ', title=' + task.getTitle()
        + ', description=' + task.getDescription()
        + ', iconItem=' + task.getIconItem()
        + ', hasSubmit=' + task.hasSubmit()
        + ', submitMode=' + task.getSubmitMode()
        + ', submitValue=' + task.getSubmitValue()
        + ', submitCount=' + task.getSubmitCount()
        + ', submitConsume=' + task.isSubmitConsume()
        + ', requires=' + task.getRequires()
        + ', unlockConditions=' + task.getUnlockConditions()
        + ', completionType=' + task.getCompletionType()
        + ', completionValue=' + task.getCompletionValue()
        + ', manualCompletion=' + task.isManualCompletion()
        + ', hideWhenLocked=' + task.isHideWhenLocked()
        + ', rewardItems=' + task.getRewardItems()
        + ', rewardXp=' + task.getRewardXp()
        + ', rewardCommand=' + task.getRewardCommand());
}

// ----------------------------------------------------------------------------
// 1. defineBook：BookEditor 全部方法
// ----------------------------------------------------------------------------
ModonomiconBooks.defineBook('kjsdemo:all_api', book => {
    console.info('[KJS-Books-AllAPI] BookEditor.getId()=' + book.getId());

    book.setName('KJS 全 API 示例书');
    book.setDescription('演示 ModonomiconBooks 与四类 Editor 的全部公开方法。');
    book.setTooltip('KJS 全 API 示例书 · 用于查阅脚本写法');
    book.setCreativeTab('misc');
    book.setModel('modonomicon:modonomicon_green');
    book.setGenerateBookItem(true);

    // setCustomBookItem：先设为已有物品，再传 null 清除（最终使用自动生成的书籍物品）
    book.setCustomBookItem('modonomicon_tasks:guide_book');
    book.setCustomBookItem(null);

    book.setFont('modonomicon:default');
    book.setBookOverviewTexture('modonomicon:textures/gui/book_overview.png');
    book.setFrameTexture('modonomicon:textures/gui/book_frame.png');
    book.setBookContentTexture('modonomicon:textures/gui/book_content.png');
    book.setCraftingTexture('modonomicon:textures/gui/crafting_textures.png');
    book.setTurnPageSound('modonomicon:turn_page');
    // 书页颜色：羊皮纸背景上使用深色文字；传 0 可恢复 Modonomicon 默认颜色
    book.setDefaultTitleColor(0x6B4A1E);
    book.setDefaultTextColor(0x2B2118);
    book.setCategoryButtonIconScale(1.0);
    book.setAutoAddReadConditions(false);

    // 两种合法值都演示一次，最终使用 node / double_page
    book.setDisplayMode('index');
    book.setDisplayMode('node');
    book.setPageDisplayMode('single_page');
    book.setPageDisplayMode('double_page');

    book.setSinglePageTexture('modonomicon:textures/gui/single_page_entry.png');
    book.setAllowOpenBooksWithInvalidLinks(true);

    book.setTextOffsets(5, 0, -5, 0);
    book.setTextOffsetX(5);
    book.setTextOffsetY(0);
    book.setTextOffsetWidth(-5);
    book.setTextOffsetHeight(0);
});

// ----------------------------------------------------------------------------
// 2. addCategory：CategoryEditor 全部方法 + BaseEditor 全部条件方法
//    章节 ID 省略命名空间时使用书 ID 的命名空间（kjsdemo:basics）
// ----------------------------------------------------------------------------
ModonomiconBooks.addCategory('kjsdemo:all_api', 'basics', category => {
    console.info('[KJS-Books-AllAPI] CategoryEditor getId()=' + category.getId()
        + ', getName()=' + category.getName()
        + ', getContextId()=' + category.getContextId());

    category.setName('全书 API 示例');
    category.setDescription('这一章展示全部 API 写法的示例条目。');
    category.setIconItem('minecraft:knowledge_book');
    category.setIconTexture('modonomicon:textures/gui/book_overview.png', 16, 16);
    category.setIconItem('minecraft:knowledge_book'); // 最终使用物品图标
    category.setSortNumber(0);
    category.setDisplayMode('index');
    category.setDisplayMode('node');
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
    category.setBackgroundSize(512, 512);
    category.setMaxScroll(512, 256);
    category.setBackgroundTextureZoomMultiplier(1.0);
    category.setEntryTextures('modonomicon:textures/gui/entry_textures.png');
    category.setShowCategoryButton(true);
    category.setEntryToOpen('basics/overview');
    category.clearEntryToOpen();
    category.setOpenEntryToOpenOnlyOnce(true);
    category.setEntryToOpen('basics/overview');

    // ---- BaseEditor 条件方法：以下逐个调用演示，实际使用只保留需要的那一条 ----
    console.info('[KJS-Books-AllAPI] category initial condition=' + category.getCondition());
    category.clearCondition();
    category.setConditionTrue();
    category.setConditionKjs('kjsdemo:book_always_true');
    category.setConditionTaskCompleted('kjsdemo:main_task');
    category.setConditionAllTasksCompleted(['kjsdemo:main_task', 'kjsdemo:other_task']);
    category.setConditionAnyTasksCompleted(['kjsdemo:main_task', 'kjsdemo:other_task']);
    category.setConditionAdvancement('minecraft:story/root');
    category.setConditionEntryUnlocked('kjsdemo:basics/overview');
    category.setConditionEntryRead('kjsdemo:basics/overview');
    category.setConditionModLoaded('kubejs');
    category.setConditionJson(JSON.stringify({ type: 'modonomicon:true' }));
    console.info('[KJS-Books-AllAPI] category condition after setters=' + category.getCondition());
    category.clearCondition(); // 最终保持始终可见
});

// 第二个章节：让条件演示、页面操作、任务操作等条目与主章节分开
ModonomiconBooks.addCategory('kjsdemo:all_api', 'conditions', category => {
    category.setName('条件与操作实验室');
    category.setDescription('条件方法、页面增删改和任务增删改示例。');
    category.setIconItem('minecraft:repeater');
    category.setSortNumber(1);
    category.setDisplayMode('node');
    category.setConditionModLoaded('kubejs'); // KubeJS 脚本运行时该条件必定为真，章节可见
});

// ----------------------------------------------------------------------------
// 3. addEntry：EntryEditor + PageEditor + TaskEditor 全部方法
// ----------------------------------------------------------------------------

// 3.1 总览条目：文本页、任务页、聚焦页、图片页、空白页、JSON 页面
ModonomiconBooks.addEntry('kjsdemo:all_api', 'basics', 'basics/overview', entry => {
    console.info('[KJS-Books-AllAPI] EntryEditor getId()=' + entry.getId()
        + ', getName()=' + entry.getName()
        + ', getContextId()=' + entry.getContextId());

    entry.setName('API 全覆盖总览');
    entry.setDescription('依次展示文本页、任务页、聚焦页、图片页、空白页与 JSON 页面。');
    entry.setIconItem('minecraft:book');
    entry.setIconTexture('modonomicon:textures/gui/book_overview.png', 16, 16);
    entry.setIconItem('minecraft:book');
    entry.setPosition(0, 0);
    entry.setX(0);
    entry.setY(0);
    entry.setSortNumber(0);
    entry.setBackgroundIndices(0, 0);
    entry.setHideWhileLocked(false);
    entry.setShowWhenAnyParentUnlocked(false);
    // setParents / clearParents：首个节点保持无父条目；setParent 在条件条目中演示
    entry.setParents([]);
    entry.clearParents();
    // 条目条件：先设为 true 再清除，最终保持始终可见
    entry.setConditionTrue();
    console.info('[KJS-Books-AllAPI] overview entry condition=' + entry.getCondition());
    entry.clearCondition();

    // ---- 第 0 页：文本页，PageEditor 通用 getter / setter ----
    entry.addTextPage(page => {
        console.info('[KJS-Books-AllAPI] PageEditor(text) getType()=' + page.getType()
            + ', getAnchor()=' + page.getAnchor()
            + ', getContextId()=' + page.getContextId()
            + ', getTaskCount()=' + page.getTaskCount()); // 非任务页返回 0

        page.setAnchor('welcome');
        page.setTitle('KJS 全 API 示例书');
        page.setText('这是 **Modonomicon Tasks** 的 KJS 书籍 API 全覆盖示例。\n\n'
            + '- 页面正文保持原版 Modonomicon 书页排版\n'
            + '- 任务页只在页面底部保留一行任务提示\n'
            + '- 后面的页面演示聚焦页、图片页、空白页和 JSON 页面\n\n'
            + '具体方法名都写在脚本注释中，方便对照脚本和 docs/USAGE_zh-CN.md。');
        page.setUseMarkdownTitle(false);
        page.setShowTitleSeparator(true);
        console.info('[KJS-Books-AllAPI] text page condition=' + page.getCondition());
        page.setConditionTrue();
        page.clearCondition();
    });

    // ---- 第 1 页：任务页，TaskEditor 全方法 ----
    entry.addTaskPage(page => {
        console.info('[KJS-Books-AllAPI] PageEditor(task) getType()=' + page.getType()
            + ', getAnchor()=' + page.getAnchor());

        page.setAnchor('tasks');
        page.setTitle('任务 API 全覆盖');
        page.setText('这一页演示 TaskEditor 的全部 getter / setter：提交方式（物品 / 物品栈 / 标签 / 列表）、前置与解锁条件、自动完成与点击完成、奖励与隐藏。');
        page.setUseMarkdownTitle(false);
        page.setShowTitleSeparator(true);
        page.setEditorId('kjsdemo_overview_tasks');
        console.info('[KJS-Books-AllAPI] task page getTaskCount() before add=' + page.getTaskCount());

        // 任务 1：主任务。把 TaskEditor 的全部字段与重载都完整调用一遍
        page.addTask('main_task', task => {
            logTaskEditorSnapshot('TaskEditor main_task before', task);

            // 标题 / 说明 / 图标（普通文本与 Component 两种入口）
            task.setTitle('主任务：提交橡木原木');
            task.setTitleComponent(Text.of('主任务：组件标题（Component）'));
            task.setDescription('收集 4 个橡木原木并提交。');
            task.setDescriptionComponent(Text.of('主任务说明（Component；也可改用 Text.translate("你的语言键")）'));
            task.setIcon('minecraft:oak_log');
            task.setIconStack(Item.of('minecraft:oak_log'));

            // 提交要求：把全部重载依次调用，最终保留 setSubmitItem('minecraft:oak_log', 4, true)
            task.setSubmitItem('minecraft:oak_log', 1);
            task.setSubmitItem('minecraft:oak_log', 4, true);
            task.setSubmitStack(Item.of('minecraft:oak_log'), 1);
            task.setSubmitStack(Item.of('minecraft:oak_log'), 4, true);
            task.setSubmitTag('minecraft:planks', 2);
            task.setSubmitTag('minecraft:planks', 2, false);
            task.setSubmitItems(['minecraft:oak_planks', 'minecraft:spruce_planks'], 2, false);
            task.setSubmitItem('minecraft:oak_log', 4, true);

            // 解锁条件：全部调用后恢复为空，主任务作为第一环无额外解锁条件
            task.setRequires(['kjsdemo:other_task']);
            task.addRequires(['kjsdemo:other_task', 'kjsdemo:third_task']);
            task.addUnlockCondition('kjsdemo:book_always_true');
            logTaskEditorSnapshot('TaskEditor main_task availability after setters', task);
            task.clearUnlockConditions();
            task.clearRequires();
            task.clearAvailability();

            // 完成条件：全部调用后清空，主任务最终是纯物品提交任务
            task.setCompleteWhenAdvancement('minecraft:story/root');
            task.setCompleteWhenTask('kjsdemo:other_task');
            task.setCompleteWhenTasks(['kjsdemo:main_task', 'kjsdemo:other_task'], true);
            task.setCompleteWhenTasks(['kjsdemo:main_task', 'kjsdemo:other_task'], false);
            task.setCompleteWhenCondition('kjsdemo:book_level_ten');
            task.clearCompleteWhen();

            // 奖励与显示
            task.setRewardItems(['minecraft:apple', 'minecraft:stick']);
            task.setRewardXp(5);
            task.setRewardCommand('say {player} 完成了 KJS 全 API 主任务');
            task.setHideWhenLocked(false);

            // build()：正常由 addTask / editTask / modifyTask 自动调用；
            // 这里只演示可调用，不要手动用返回值覆盖任务定义。
            task.build();

            logTaskEditorSnapshot('TaskEditor main_task after', task);
        });

        // 任务 2：点击对勾直接完成（clearSubmit + setCompleteWhenClick）
        page.addTask('other_task', task => {
            task.setTitle('点击对勾直接完成');
            task.setDescription('无提交要求；解锁后页面底部直接显示对勾，点击即可完成并领取奖励。');
            task.setIcon('minecraft:bread');
            task.clearSubmit();
            task.setCompleteWhenClick();
            task.setRequires(['kjsdemo:main_task']);
            task.addUnlockCondition('kjsdemo:book_always_true');
            task.setRewardItems(['minecraft:emerald']);
            task.setRewardXp(2);
            task.setRewardCommand('say {player} 点击完成了 other_task');
            task.setHideWhenLocked(false);
        });

        // 任务 3：任务联动自动完成
        page.addTask('third_task', task => {
            task.setTitle('任务联动：完成 main_task 后自动完成');
            task.setDescription('无提交要求，前置主任务完成后自动完成。');
            task.setIcon('minecraft:crafting_table');
            task.clearSubmit();
            task.setRequires(['kjsdemo:main_task']);
            task.setCompleteWhenTask('kjsdemo:main_task');
            task.setRewardXp(1);
        });

        console.info('[KJS-Books-AllAPI] task page getTaskCount() after add=' + page.getTaskCount());
    });

    // ---- 第 2 页：聚焦页 ----
    entry.addSpotlightPage(page => {
        console.info('[KJS-Books-AllAPI] PageEditor(spotlight) getType()=' + page.getType());
        page.setAnchor('spotlight');
        page.setTitle('聚焦页示例');
        page.setText('聚焦页展示单个物品，使用 setSpotlightItem 修改。');
        page.setShowTitleSeparator(true);
        page.setSpotlightItem('minecraft:crafting_table');
        page.setConditionTrue();
    });

    // ---- 第 3 页：图片页 ----
    entry.addImagePage(page => {
        console.info('[KJS-Books-AllAPI] PageEditor(image) getType()=' + page.getType());
        page.setAnchor('image_page');
        page.setImages(['modonomicon:textures/gui/book_overview.png']);
        page.setBorder(true);
        page.setUseLegacyRendering(false);
        page.setConditionTrue();
    });

    // ---- 第 4 页：空白页 ----
    entry.addEmptyPage(page => {
        console.info('[KJS-Books-AllAPI] PageEditor(empty) getType()=' + page.getType());
        page.setAnchor('empty_page');
        page.setConditionTrue();
    });

    // ---- 第 5 页：任意 JSON 页面（addPageJson） ----
    entry.addPageJson(makeTextPageJson(
        'json_page',
        'JSON 页面',
        '这一页由 addPageJson(JSON.stringify({...})) 创建；稍后会用 editPage 再次修改。'
    ));

    console.info('[KJS-Books-AllAPI] overview getPageCount()=' + entry.getPageCount()
        + ', getPageTypes()=' + entry.getPageTypes());
});

// 3.2 条件与前置条目示例（EntryEditor 的 setParent / setParents / clearParents + 条件方法）
ModonomiconBooks.addEntry('kjsdemo:all_api', 'basics', 'basics/conditions', entry => {
    console.info('[KJS-Books-AllAPI] EntryEditor getId()=' + entry.getId()
        + ', getName()=' + entry.getName()
        + ', getContextId()=' + entry.getContextId()
        + ', initial condition=' + entry.getCondition());

    entry.setName('条件与前置条目示例');
    entry.setDescription('演示父条目设置以及继承自 BaseEditor 的全部条件方法。');
    entry.setIconItem('minecraft:repeater');
    entry.setPosition(1, 0);
    entry.setSortNumber(1);

    // 父条目：三种写法都调用，最终挂到总览条目上
    entry.setParent('kjsdemo:basics/overview');
    entry.setParents(['kjsdemo:basics/overview']);
    entry.clearParents();
    entry.setParent('kjsdemo:basics/overview');

    // ---- BaseEditor 条件方法（EntryEditor 版）：实际使用只保留需要的那一条 ----
    entry.clearCondition();
    entry.setConditionTrue();
    entry.setConditionKjs('kjsdemo:book_always_true');
    entry.setConditionTaskCompleted('kjsdemo:main_task');
    entry.setConditionAllTasksCompleted(['kjsdemo:main_task', 'kjsdemo:other_task']);
    entry.setConditionAnyTasksCompleted(['kjsdemo:main_task', 'kjsdemo:other_task']);
    entry.setConditionAdvancement('minecraft:story/root');
    entry.setConditionEntryUnlocked('kjsdemo:basics/overview');
    entry.setConditionEntryRead('kjsdemo:basics/overview');
    entry.setConditionModLoaded('kubejs');
    entry.setConditionJson(JSON.stringify({ type: 'modonomicon:true' }));
    console.info('[KJS-Books-AllAPI] conditions entry after setters=' + entry.getCondition());
    entry.clearCondition(); // 保持条目始终可见

    entry.addTextPage(page => {
        page.setAnchor('condition_intro');
        page.setTitle('条件方法总览');
        page.setText('下面逐个调用 BaseEditor 的条件方法；同一位置设置多次时后一次会覆盖前一次，实际使用时只保留需要的一条。');
        page.setShowTitleSeparator(true);

        // ---- BaseEditor 条件方法（PageEditor 版）：Category / Entry / Page 三种编辑器全部覆盖 ----
        console.info('[KJS-Books-AllAPI] condition page contextId=' + page.getContextId()
            + ', initial condition=' + page.getCondition());
        page.clearCondition();
        page.setConditionTrue();
        page.setConditionKjs('kjsdemo:book_always_true');
        page.setConditionTaskCompleted('kjsdemo:main_task');
        page.setConditionAllTasksCompleted(['kjsdemo:main_task', 'kjsdemo:other_task']);
        page.setConditionAnyTasksCompleted(['kjsdemo:main_task', 'kjsdemo:other_task']);
        page.setConditionAdvancement('minecraft:story/root');
        page.setConditionEntryUnlocked('kjsdemo:basics/overview');
        page.setConditionEntryRead('kjsdemo:basics/overview');
        page.setConditionModLoaded('kubejs');
        page.setConditionJson(JSON.stringify({ type: 'modonomicon:true' }));
        console.info('[KJS-Books-AllAPI] condition page after setters=' + page.getCondition());
        page.clearCondition(); // 本页始终可见
    });

    entry.addTextPage(page => {
        page.setAnchor('task_condition_demo');
        page.setTitle('解锁条件示例：完成任务后可见');
        page.setText('完成「主任务：提交橡木原木」后，这一页解锁。');
        page.setConditionTaskCompleted('kjsdemo:main_task');
    });
});

// 3.3 页面增删改实验室（addEntry 建初始页，modifyEntry 中演示 editPage / insertPage / removePage / clearPages）
ModonomiconBooks.addEntry('kjsdemo:all_api', 'conditions', 'basics/page_ops_lab', entry => {
    entry.setName('页面增删改实验室');
    entry.setDescription('演示 EntryEditor 的 editPage、insertPage、removePage、clearPages。');
    entry.setIconItem('minecraft:paper');
    entry.setPosition(0, 0);
    entry.setSortNumber(0);
    entry.setParent('kjsdemo:basics/overview');

    entry.addTextPage(page => {
        page.setAnchor('lab_initial');
        page.setTitle('初始页面');
        page.setText('这一页稍后会被 editPage 修改。');
    });
});

ModonomiconBooks.modifyEntry('kjsdemo:all_api', 'basics/page_ops_lab', entry => {
    console.info('[KJS-Books-AllAPI] page_ops_lab before: count=' + entry.getPageCount()
        + ', types=' + entry.getPageTypes());

    // editPage：修改第 0 页
    entry.editPage(0, page => {
        page.setAnchor('lab_edited');
        page.setTitle('editPage 修改后的页面');
        page.setText('锚点、标题和正文已通过 EntryEditor.editPage(0, ...) 修改。');
        page.setUseMarkdownTitle(false);
        page.setShowTitleSeparator(true);
    });

    // insertPage：在第 1 页位置插入 JSON 页面
    entry.insertPage(1, makeTextPageJson('lab_inserted', 'insertPage 插入页', '这一页由 insertPage(1, json) 插入。'));
    console.info('[KJS-Books-AllAPI] page_ops_lab after insertPage: count=' + entry.getPageCount()
        + ', types=' + entry.getPageTypes());

    // removePage：删除刚才插入的页面
    entry.removePage(1);
    console.info('[KJS-Books-AllAPI] page_ops_lab after removePage: count=' + entry.getPageCount());

    // clearPages：清空全部页面
    entry.clearPages();
    console.info('[KJS-Books-AllAPI] page_ops_lab after clearPages: count=' + entry.getPageCount());

    // clearPages 之后重新添加一个页面，避免条目空白
    entry.addTextPage(page => {
        page.setAnchor('lab_final');
        page.setTitle('clearPages 后重新添加');
        page.setText('clearPages() 清空了所有页面，这一页是在其后重新 addTextPage 添加的。');
    });
    console.info('[KJS-Books-AllAPI] page_ops_lab final: count=' + entry.getPageCount()
        + ', types=' + entry.getPageTypes());
});

// 3.4 任务增删改实验室（演示 PageEditor.editTask / removeTask / clearTasks，以及 clearTasks 后重新 addTask）
ModonomiconBooks.addEntry('kjsdemo:all_api', 'conditions', 'basics/task_lab', entry => {
    entry.setName('任务增删改实验室');
    entry.setDescription('演示 PageEditor 的 editTask、removeTask、clearTasks。');
    entry.setIconItem('minecraft:feather');
    entry.setPosition(2, 0);
    entry.setSortNumber(1);
    entry.setParent('kjsdemo:basics/overview');

    entry.addTaskPage(page => {
        page.setAnchor('task_lab_page');
        page.setTitle('任务编辑操作');
        page.setText('下方任务会依次被 editTask、removeTask、clearTasks 操作。');
        page.setEditorId('kjsdemo_task_lab');

        page.addTask('lab_a', task => {
            task.setTitle('lab_a');
            task.setDescription('将被 editTask(0, ...) 修改。');
            task.setCompleteWhenClick();
        });
        page.addTask('lab_b', task => {
            task.setTitle('lab_b');
            task.setDescription('保留但随后会被 clearTasks 清空。');
            task.setCompleteWhenClick();
        });
        page.addTask('lab_c', task => {
            task.setTitle('lab_c');
            task.setDescription('将被 removeTask(2) 删除。');
            task.setCompleteWhenClick();
        });

        console.info('[KJS-Books-AllAPI] task_lab initial taskCount=' + page.getTaskCount());
    });
});

ModonomiconBooks.modifyEntry('kjsdemo:all_api', 'basics/task_lab', entry => {
    entry.editPage(0, page => {
        console.info('[KJS-Books-AllAPI] task_lab before operations taskCount=' + page.getTaskCount());

        // editTask：修改索引 0 的任务
        page.editTask(0, task => {
            task.setTitle('lab_a（editTask 修改）');
            task.setDescription('标题和说明已通过 PageEditor.editTask(0, ...) 修改。');
        });

        // removeTask：删除索引 2 的任务
        page.removeTask(2);
        console.info('[KJS-Books-AllAPI] task_lab after removeTask taskCount=' + page.getTaskCount());

        // clearTasks：清空任务页上的全部任务
        page.clearTasks();
        console.info('[KJS-Books-AllAPI] task_lab after clearTasks taskCount=' + page.getTaskCount());

        // 清空后再添加一个任务，保证页面有内容
        page.addTask('lab_reborn', task => {
            task.setTitle('lab_reborn（clearTasks 后重新添加）');
            task.setDescription('演示在 clearTasks 之后继续 addTask。');
            task.setCompleteWhenClick();
            task.setRewardXp(1);
        });
        console.info('[KJS-Books-AllAPI] task_lab final taskCount=' + page.getTaskCount());
    });
});

// 3.5 对总览条目使用 EntryEditor.editPage 修改前面 addPageJson 添加的第 5 页
ModonomiconBooks.modifyEntry('kjsdemo:all_api', 'basics/overview', entry => {
    entry.editPage(5, page => {
        page.setAnchor('json_page_edited');
        page.setTitle('JSON 页面（editPage 修改）');
        page.setText('这一页先由 EntryEditor.addPageJson 创建，再由 EntryEditor.editPage(5, ...) 修改。');
    });
    console.info('[KJS-Books-AllAPI] overview after editPage: count=' + entry.getPageCount()
        + ', types=' + entry.getPageTypes());
});

// ----------------------------------------------------------------------------
// 4. addBook / modifyBook / modifyCategory / modifyEntry / removeXxx 的完整 CRUD 示例
//    在一本临时演示书 kjsdemo:crud_lab 上执行删除，脚本执行完不留残留
// ----------------------------------------------------------------------------
ModonomiconBooks.addBook('kjsdemo:crud_lab', book => {
    console.info('[KJS-Books-AllAPI] addBook BookEditor.getId()=' + book.getId());
    book.setName('CRUD 临时演示书');
    book.setDescription('用于演示 addBook / modifyBook / removeBook，执行完会被删除。');
});

ModonomiconBooks.modifyBook('kjsdemo:crud_lab', book => {
    book.setName('CRUD 临时演示书（modifyBook 修改）');
    book.setTooltip('修改后的提示文本');
});

ModonomiconBooks.addCategory('kjsdemo:crud_lab', 'lab_cat', category => {
    console.info('[KJS-Books-AllAPI] addCategory lab_cat id=' + category.getId() + ', name=' + category.getName());
    category.setName('临时章节');
    category.setIconItem('minecraft:barrier');
});

ModonomiconBooks.modifyCategory('kjsdemo:crud_lab', 'lab_cat', category => {
    category.setDescription('这一章节由 modifyCategory 修改，随后会被 removeCategory 删除。');
});

ModonomiconBooks.addEntry('kjsdemo:crud_lab', 'lab_cat', 'lab_cat/lab_entry', entry => {
    console.info('[KJS-Books-AllAPI] addEntry lab_entry id=' + entry.getId() + ', name=' + entry.getName());
    entry.setName('临时条目');
    entry.setDescription('等待 modifyEntry / removeEntry。');
    entry.addTextPage(page => {
        page.setAnchor('lab_temp');
        page.setTitle('临时页面');
        page.setText('这一页随临时条目一起移除。');
    });
});

ModonomiconBooks.modifyEntry('kjsdemo:crud_lab', 'lab_cat/lab_entry', entry => {
    entry.setDescription('已由 modifyEntry 修改。');
});

ModonomiconBooks.removeEntry('kjsdemo:crud_lab', 'lab_cat/lab_entry');
ModonomiconBooks.removeCategory('kjsdemo:crud_lab', 'lab_cat');
ModonomiconBooks.removeBook('kjsdemo:crud_lab');
console.info('[KJS-Books-AllAPI] CRUD 临时演示书已创建并清理完毕');

// ----------------------------------------------------------------------------
// 5. 查询示例（BookApi 查询 + BookView / CategoryView / EntryView 全部 getter）
//    书籍脚本动作在 Modonomicon 书籍构建后统一执行，所以查询放在登录事件里
// ----------------------------------------------------------------------------
PlayerEvents.loggedIn(event => {
    const books = ModonomiconBooks.getBooks();
    console.info('[KJS-Books-AllAPI] ModonomiconBooks.getBooks().size()=' + books.size());

    const book = ModonomiconBooks.getBook('kjsdemo:all_api');
    if (!book) {
        console.info('[KJS-Books-AllAPI] 尚未找到 kjsdemo:all_api，请确认脚本无错误并稍后再试');
        return;
    }

    // BookView 全部 getter
    console.info('[KJS-Books-AllAPI] BookView: id=' + book.getId()
        + ', name=' + book.getName()
        + ', tooltip=' + book.getTooltip()
        + ', categoryIds=' + book.getCategoryIds());

    // 查询章节（这里同时演示别名 Modonomicon，Modonomicon === ModonomiconBooks）
    const categories = Modonomicon.getCategories('kjsdemo:all_api');
    console.info('[KJS-Books-AllAPI] getCategories().size()=' + categories.size());

    const category = ModonomiconBooks.getCategory('kjsdemo:all_api', 'basics');
    if (category) {
        // CategoryView 全部 getter
        console.info('[KJS-Books-AllAPI] CategoryView: id=' + category.getId()
            + ', name=' + category.getName()
            + ', sortNumber=' + category.getSortNumber()
            + ', entryIds=' + category.getEntryIds());
    }

    // 查询条目：categoryId 传 null 返回全书条目，传章节 ID 返回该章节条目
    const allEntries = ModonomiconBooks.getEntries('kjsdemo:all_api', null);
    const categoryEntries = ModonomiconBooks.getEntries('kjsdemo:all_api', 'basics');
    console.info('[KJS-Books-AllAPI] getEntries(all).size()=' + allEntries.size()
        + ', getEntries(basics).size()=' + categoryEntries.size());

    const entry = ModonomiconBooks.getEntry('kjsdemo:all_api', 'basics/overview');
    if (entry) {
        // EntryView 全部 getter
        console.info('[KJS-Books-AllAPI] EntryView: id=' + entry.getId()
            + ', categoryId=' + entry.getCategoryId()
            + ', name=' + entry.getName()
            + ', description=' + entry.getDescription()
            + ', x=' + entry.getX()
            + ', y=' + entry.getY()
            + ', sortNumber=' + entry.getSortNumber()
            + ', pageTypes=' + entry.getPageTypes());
    }

    // 顺便查询一个本书定义的任务，验证 TaskView 全部 getter
    const task = ModonomiconTasks.getTask('kjsdemo:main_task');
    if (task) {
        logTaskViewSnapshot('TaskView kjsdemo:main_task', task);
    }
});