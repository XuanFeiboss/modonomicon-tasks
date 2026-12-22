// ============================================================================
// 共享示例书：BookEditor
// 作用：定义并被 BookEditor 同目录全部方法示例共同修改的共享示例书 kjsdemo:bookeditor_demo。
// 用法：与本类目录中的方法示例一起复制到 kubejs/server_scripts/ 后执行 /reload；
//       文件名以 00_ 开头，确保先于同目录方法示例加载。
// ============================================================================

ModonomiconBooks.defineBook('kjsdemo:bookeditor_demo', book => {
    book.setName('BookEditor 共享示例书');
    book.setDescription('BookEditor 同目录全部方法统一修改这本共享示例书。');
    book.setTooltip('BookEditor 共享示例书');
    book.setCreativeTab('misc');
    book.setModel('modonomicon:modonomicon_green');
    book.setGenerateBookItem(true);
    book.setDefaultTitleColor(0x6B4A1E);
    book.setDefaultTextColor(0x2B2118);
});

ModonomiconBooks.addCategory('kjsdemo:bookeditor_demo', 'demo', category => {
    category.setName('BookEditor 示例');
    category.setDescription('共享示例书的默认章节。');
    category.setIconItem('minecraft:knowledge_book');
    category.setSortNumber(0);
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
    category.setBackgroundSize(512, 512);
    category.setMaxScroll(512, 256);
    category.setEntryTextures('modonomicon:textures/gui/entry_textures.png');
});

ModonomiconBooks.addEntry('kjsdemo:bookeditor_demo', 'demo', 'demo/overview', entry => {
    entry.setName('BookEditor 共享示例');
    entry.setDescription('打开本书可查看 BookEditor 各方法对同一本书的配置效果。');
    entry.setIconItem('minecraft:book');
    entry.setPosition(0, 0);
    entry.setSortNumber(0);
    entry.addTextPage(page => {
        page.setTitle('BookEditor 共享示例书');
        page.setText('本书由 00_shared_bookeditor.js 创建，同目录下的 BookEditor 方法示例都会修改这本书。');
    });
});
