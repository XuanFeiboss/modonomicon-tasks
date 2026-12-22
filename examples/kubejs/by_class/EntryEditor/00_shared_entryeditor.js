// ============================================================================
// 共享示例书：EntryEditor
// 作用：定义被 EntryEditor 同目录全部方法示例共同使用的共享示例书 kjsdemo:entryeditor_demo。
// 用法：与本类目录中的方法示例一起复制到 kubejs/server_scripts/ 后执行 /reload；
//       文件名以 00_ 开头，确保先于同目录方法示例加载。
// ============================================================================

ModonomiconBooks.defineBook('kjsdemo:entryeditor_demo', book => {
    book.setName('EntryEditor 共享示例书');
    book.setDescription('EntryEditor 同目录每个方法对应本书中的一个示例条目。');
    book.setTooltip('EntryEditor 共享示例书');
    book.setCreativeTab('misc');
    book.setModel('modonomicon:modonomicon_green');
    book.setGenerateBookItem(true);
    book.setDefaultTitleColor(0x6B4A1E);
    book.setDefaultTextColor(0x2B2118);
});

ModonomiconBooks.addCategory('kjsdemo:entryeditor_demo', 'demo', category => {
    category.setName('EntryEditor 方法示例');
    category.setDescription('每个条目对应同目录下的一个方法示例。');
    category.setIconItem('minecraft:knowledge_book');
    category.setSortNumber(0);
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
    category.setBackgroundSize(512, 512);
    category.setMaxScroll(1024, 1024);
    category.setEntryTextures('modonomicon:textures/gui/entry_textures.png');
});
