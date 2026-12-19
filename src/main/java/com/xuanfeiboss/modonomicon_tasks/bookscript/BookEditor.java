package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookDisplayMode;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.PageDisplayMode;

/** Fluent editor for a Modonomicon book's top-level settings. */
public final class BookEditor {
    private final Book book;

    public BookEditor(Book book) {
        this.book = book;
    }

    public String getId() {
        return this.book.getId().toString();
    }

    public BookEditor setName(String name) {
        BookScriptService.setProperty(this.book, "name", name == null ? "" : name);
        return this;
    }

    public BookEditor setDescription(String description) {
        BookScriptService.setProperty(this.book, "description", new BookTextHolder(description == null ? "" : description));
        return this;
    }

    public BookEditor setTooltip(String tooltip) {
        BookScriptService.setProperty(this.book, "tooltip", tooltip == null ? "" : tooltip);
        return this;
    }

    public BookEditor setCreativeTab(String creativeTab) {
        BookScriptService.setProperty(this.book, "creativeTab", creativeTab == null ? "" : creativeTab.trim());
        return this;
    }

    public BookEditor setModel(String model) {
        BookScriptService.setProperty(this.book, "model", BaseEditor.parseLocation(model, "book model"));
        return this;
    }

    public BookEditor setGenerateBookItem(boolean generate) {
        BookScriptService.setProperty(this.book, "generateBookItem", generate);
        return this;
    }

    public BookEditor setCustomBookItem(String itemId) {
        Object value = itemId == null || itemId.isBlank() ? null : BaseEditor.parseLocation(itemId, "custom book item");
        BookScriptService.setProperty(this.book, "customBookItem", value);
        return this;
    }

    public BookEditor setFont(String fontId) {
        BookScriptService.setProperty(this.book, "font", BaseEditor.parseLocation(fontId, "font"));
        return this;
    }

    public BookEditor setBookOverviewTexture(String texture) {
        BookScriptService.setProperty(this.book, "bookOverviewTexture", BaseEditor.parseLocation(texture, "book overview texture"));
        return this;
    }

    public BookEditor setFrameTexture(String texture) {
        BookScriptService.setProperty(this.book, "frameTexture", BaseEditor.parseLocation(texture, "frame texture"));
        return this;
    }

    public BookEditor setBookContentTexture(String texture) {
        BookScriptService.setProperty(this.book, "bookContentTexture", BaseEditor.parseLocation(texture, "book content texture"));
        return this;
    }

    public BookEditor setCraftingTexture(String texture) {
        BookScriptService.setProperty(this.book, "craftingTexture", BaseEditor.parseLocation(texture, "crafting texture"));
        return this;
    }

    public BookEditor setTurnPageSound(String soundId) {
        BookScriptService.setProperty(this.book, "turnPageSound", BaseEditor.parseLocation(soundId, "turn page sound"));
        return this;
    }

    public BookEditor setDefaultTitleColor(int argb) {
        BookScriptService.setProperty(this.book, "defaultTitleColor", argb);
        return this;
    }

    public BookEditor setDefaultTextColor(int argb) {
        BookScriptService.setProperty(this.book, "defaultTextColor", argb);
        return this;
    }

    public BookEditor setCategoryButtonIconScale(float scale) {
        BookScriptService.setProperty(this.book, "categoryButtonIconScale", scale);
        return this;
    }

    public BookEditor setAutoAddReadConditions(boolean value) {
        BookScriptService.setProperty(this.book, "autoAddReadConditions", value);
        return this;
    }

    public BookEditor setDisplayMode(String mode) {
        BookDisplayMode displayMode = BookDisplayMode.byName(mode == null ? "" : mode.trim());
        if (displayMode == null) {
            throw new IllegalArgumentException("Unknown book display mode: '" + mode + "' (expected 'node' or 'index')");
        }
        BookScriptService.setProperty(this.book, "displayMode", displayMode);
        return this;
    }

    public BookEditor setPageDisplayMode(String mode) {
        PageDisplayMode displayMode = PageDisplayMode.byName(mode == null ? "" : mode.trim());
        if (displayMode == null) {
            throw new IllegalArgumentException("Unknown page display mode: '" + mode + "' (expected 'double_page' or 'single_page')");
        }
        BookScriptService.setProperty(this.book, "pageDisplayMode", displayMode);
        return this;
    }

    public BookEditor setSinglePageTexture(String texture) {
        BookScriptService.setProperty(this.book, "singlePageTexture", BaseEditor.parseLocation(texture, "single page texture"));
        return this;
    }

    public BookEditor setAllowOpenBooksWithInvalidLinks(boolean value) {
        BookScriptService.setProperty(this.book, "allowOpenBooksWithInvalidLinks", value);
        return this;
    }

    public BookEditor setTextOffsets(int x, int y, int width, int height) {
        BookScriptService.setProperty(this.book, "bookTextOffsetX", x);
        BookScriptService.setProperty(this.book, "bookTextOffsetY", y);
        BookScriptService.setProperty(this.book, "bookTextOffsetWidth", width);
        BookScriptService.setProperty(this.book, "bookTextOffsetHeight", height);
        return this;
    }

    public BookEditor setTextOffsetX(int x) {
        BookScriptService.setProperty(this.book, "bookTextOffsetX", x);
        return this;
    }

    public BookEditor setTextOffsetY(int y) {
        BookScriptService.setProperty(this.book, "bookTextOffsetY", y);
        return this;
    }

    public BookEditor setTextOffsetWidth(int width) {
        BookScriptService.setProperty(this.book, "bookTextOffsetWidth", width);
        return this;
    }

    public BookEditor setTextOffsetHeight(int height) {
        BookScriptService.setProperty(this.book, "bookTextOffsetHeight", height);
        return this;
    }
}
