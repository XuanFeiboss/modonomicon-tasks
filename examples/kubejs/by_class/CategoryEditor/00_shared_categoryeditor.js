// ============================================================================
// 共享示例书：CategoryEditor
// 作用：定义并被 CategoryEditor 同目录全部方法示例共同修改的共享示例书与章节 kjsdemo:cateditor_demo / demo。
// 用法：与本类目录中的方法示例一起复制到 kubejs/server_scripts/ 后执行 /reload；
//       文件名以 00_ 开头，确保先于同目录方法示例加载。
// ============================================================================

ModonomiconBooks.defineBook('kjsdemo:cateditor_demo', book => {
    book.setName('CategoryEditor 共享示例书');
    book.setDescription('CategoryEditor 同目录全部方法统一修改本书的 demo 章节。');
    book.setTooltip('CategoryEditor 共享示例书');
    book.setCreativeTab('misc');
    book.setModel('modonomicon:modonomicon_green');
    book.setGenerateBookItem(true);
    book.setDefaultTitleColor(0x6B4A1E);
    book.setDefaultTextColor(0x2B2118);
});

ModonomiconBooks.addCategory('kjsdemo:cateditor_demo', 'demo', category => {
    category.setName('CategoryEditor 共享章节');
    category.setDescription('CategoryEditor 各方法共享同一个章节。');
    category.setIconItem('minecraft:knowledge_book');
    category.setSortNumber(0);
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
    category.setBackgroundSize(512, 512);
    category.setMaxScroll(512, 256);
    category.setEntryTextures('modonomicon:textures/gui/entry_textures.png');
});

ModonomiconBooks.addEntry('kjsdemo:cateditor_demo', 'demo', 'demo/entry', entry => {
    entry.setName('示例条目');
    entry.setDescription('供 CategoryEditor.setEntryToOpen 示例指向。');
    entry.setIconItem('minecraft:book');
    entry.setPosition(0, 0);
    entry.setSortNumber(0);
    entry.addTextPage(page => {
        page.setTitle('CategoryEditor 共享章节');
        page.setText('这个条目位于共享章节中，用来让章节可以正常打开。');
    });
});
