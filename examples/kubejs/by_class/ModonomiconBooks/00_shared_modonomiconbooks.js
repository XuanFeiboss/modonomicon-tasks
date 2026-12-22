// ============================================================================
// 共享示例书：ModonomiconBooks
// 作用：定义被 ModonomiconBooks 同目录共享类方法示例共同使用的共享示例书 kjsdemo:books_demo。
// 用法：与本类目录中的方法示例一起复制到 kubejs/server_scripts/ 后执行 /reload；
//       文件名以 00_ 开头，确保先于同目录方法示例加载。
// ============================================================================

ModonomiconBooks.defineBook('kjsdemo:books_demo', book => {
    book.setName('ModonomiconBooks 共享示例书');
    book.setDescription('modifyBook / addCategory / modifyCategory / addEntry / modifyEntry 示例共用本书。');
    book.setTooltip('ModonomiconBooks 共享示例书');
    book.setCreativeTab('misc');
    book.setModel('modonomicon:modonomicon_green');
    book.setGenerateBookItem(true);
    book.setDefaultTitleColor(0x6B4A1E);
    book.setDefaultTextColor(0x2B2118);
});

ModonomiconBooks.addCategory('kjsdemo:books_demo', 'demo', category => {
    category.setName('ModonomiconBooks 示例章节');
    category.setDescription('共享章节，供 modifyCategory 等示例修改。');
    category.setIconItem('minecraft:knowledge_book');
    category.setSortNumber(0);
    category.setBackground('modonomicon:textures/gui/dark_slate_seamless.png');
    category.setBackgroundSize(512, 512);
    category.setMaxScroll(512, 512);
    category.setEntryTextures('modonomicon:textures/gui/entry_textures.png');
});

ModonomiconBooks.addEntry('kjsdemo:books_demo', 'demo', 'demo/overview', entry => {
    entry.setName('共享示例条目');
    entry.setDescription('供 modifyEntry 示例修改。');
    entry.setIconItem('minecraft:book');
    entry.setPosition(0, 0);
    entry.setSortNumber(0);
    entry.addTextPage(page => {
        page.setTitle('ModonomiconBooks 共享示例书');
        page.setText('本书由 00_shared_modonomiconbooks.js 创建，供同目录共享类方法示例使用。');
    });
});
