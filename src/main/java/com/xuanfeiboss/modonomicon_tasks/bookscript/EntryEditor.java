package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.klikli_dev.modonomicon.book.BookEntryParent;
import com.klikli_dev.modonomicon.book.BookIcon;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.book.page.BookEmptyPage;
import com.klikli_dev.modonomicon.book.page.BookImagePage;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.book.page.BookSpotlightPage;
import com.klikli_dev.modonomicon.book.page.BookTextPage;
import com.klikli_dev.modonomicon.data.BookPageJsonLoader;
import com.klikli_dev.modonomicon.data.JsonLoader;
import com.klikli_dev.modonomicon.data.LoaderRegistry;
import com.mojang.datafixers.util.Either;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/** Fluent editor for a Modonomicon content entry (chapter node) and its pages. */
public final class EntryEditor extends BaseEditor {
    private final BookContentEntry entry;

    public EntryEditor(BookContentEntry entry) {
        super(entry.getId());
        this.entry = entry;
    }

    public String getId() {
        return this.entry.getId().toString();
    }

    public String getName() {
        return this.entry.getName();
    }

    private void updateData(UnaryOperator<BookEntry.BookEntryData> updater) {
        BookEntry.BookEntryData old = Reflect.get(this.entry, "data", BookEntry.BookEntryData.class);
        BookEntry.BookEntryData updated = updater.apply(old);
        if (updated.equals(old)) {
            return;
        }
        BookScriptService.pushUndo(() -> Reflect.set(this.entry, "data", old));
        Reflect.set(this.entry, "data", updated);
        BookScriptService.markChanged();
    }

    // ---------- entry fields ----------

    public EntryEditor setName(String name) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                name == null ? "" : name, d.description(), d.icon(), d.entryBackgroundUIndex(),
                d.entryBackgroundVIndex(), d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setDescription(String description) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), description == null ? "" : description, d.icon(), d.entryBackgroundUIndex(),
                d.entryBackgroundVIndex(), d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setIconItem(String itemId) {
        BookIcon icon = new BookIcon(new ItemStack(BaseEditor.parseItem(itemId)));
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), d.description(), icon, d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setIconTexture(String texture, int width, int height) {
        BookIcon icon = new BookIcon(BaseEditor.parseLocation(texture, "entry icon texture"), width, height);
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), d.description(), icon, d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setPosition(int x, int y) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), x, y,
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setX(int x) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), x, d.y(),
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setY(int y) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), y,
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setSortNumber(int sortNumber) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), sortNumber));
        return this;
    }

    public EntryEditor setBackgroundIndices(int u, int v) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), d.description(), d.icon(), u, v,
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setHideWhileLocked(boolean value) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), value, d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setShowWhenAnyParentUnlocked(boolean value) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), value, d.sortNumber()));
        return this;
    }

    public EntryEditor setParents(List<String> parentEntryIds) {
        List<BookEntryParent> parents = new ArrayList<>();
        if (parentEntryIds != null) {
            for (String raw : parentEntryIds) {
                if (raw == null || raw.isBlank()) {
                    continue;
                }
                JsonObject json = new JsonObject();
                json.addProperty("entry", raw.trim());
                json.addProperty("draw_arrow", true);
                json.addProperty("line_enabled", true);
                json.addProperty("line_reversed", false);
                parents.add(BookEntryParent.fromJson(this.contextId, json));
            }
        }
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), parents, d.x(), d.y(),
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                d.condition(), d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
        return this;
    }

    public EntryEditor setParent(String parentEntryId) {
        return this.setParents(List.of(parentEntryId));
    }

    public EntryEditor clearParents() {
        return this.setParents(List.of());
    }

    // ---------- pages ----------

    public int getPageCount() {
        return this.entry.getPages().size();
    }

    public List<String> getPageTypes() {
        List<String> types = new ArrayList<>();
        for (BookPage page : this.entry.getPages()) {
            types.add(page.getType().toString());
        }
        return types;
    }

    private void appendPage(BookPage page) {
        List<BookPage> pages = this.entry.getPages();
        List<BookPage> snapshot = BookScriptService.snapshotList(pages);
        BookScriptService.pushUndo(() -> BookScriptService.restoreList(pages, snapshot));
        pages.add(page);
        BookScriptService.markChanged();
    }

    public EntryEditor addTextPage(Consumer<PageEditor> config) {
        BookTextPage page = new BookTextPage(BookTextHolder.EMPTY, BookTextHolder.EMPTY, false, true, "", new BookNoneCondition());
        this.appendPage(page);
        if (config != null) {
            config.accept(new PageEditor(page, this.contextId));
        }
        return this;
    }

    public EntryEditor addTaskPage(Consumer<PageEditor> config) {
        BookTaskPage page = new BookTaskPage(BookTextHolder.EMPTY, BookTextHolder.EMPTY, false, true,
                new ArrayList<>(), "", new BookNoneCondition(), null, false);
        this.appendPage(page);
        if (config != null) {
            config.accept(new PageEditor(page, this.contextId));
        }
        return this;
    }

    public EntryEditor addSpotlightPage(Consumer<PageEditor> config) {
        BookSpotlightPage page = new BookSpotlightPage(BookTextHolder.EMPTY, BookTextHolder.EMPTY,
                Either.left(new ItemStack(Items.BOOK)), "", new BookNoneCondition());
        this.appendPage(page);
        if (config != null) {
            config.accept(new PageEditor(page, this.contextId));
        }
        return this;
    }

    public EntryEditor addImagePage(Consumer<PageEditor> config) {
        BookImagePage page = new BookImagePage(BookTextHolder.EMPTY, BookTextHolder.EMPTY,
                new ResourceLocation[0], true, false, "", new BookNoneCondition());
        this.appendPage(page);
        if (config != null) {
            config.accept(new PageEditor(page, this.contextId));
        }
        return this;
    }

    public EntryEditor addEmptyPage(Consumer<PageEditor> config) {
        BookEmptyPage page = new BookEmptyPage("", new BookNoneCondition());
        this.appendPage(page);
        if (config != null) {
            config.accept(new PageEditor(page, this.contextId));
        }
        return this;
    }

    /** Adds any page type registered in Modonomicon from its JSON string (recipe, multiblock, etc.). */
    public EntryEditor addPageJson(String pageJson) {
        try {
            JsonObject json = JsonParser.parseString(pageJson).getAsJsonObject();
            String typeRaw = GsonHelper.getAsString(json, "type");
            ResourceLocation type = ResourceLocation.parse(typeRaw);
            JsonLoader<? extends BookPage> loader = LoaderRegistry.getPageJsonLoader(type);
            if (loader == null) {
                throw new IllegalArgumentException("Unknown Modonomicon page type: " + typeRaw);
            }
            BookPage page;
            if (loader instanceof BookPageJsonLoader<?> pageLoader) {
                page = pageLoader.fromJson(this.contextId, json, BookScriptService.provider());
            } else {
                page = loader.fromJson(json, BookScriptService.provider());
            }
            this.appendPage(page);
            return this;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to create page from JSON: " + e.getMessage(), e);
        }
    }

    public EntryEditor editPage(int index, Consumer<PageEditor> config) {
        List<BookPage> pages = this.entry.getPages();
        if (index < 0 || index >= pages.size()) {
            throw new IndexOutOfBoundsException("Page index " + index + " out of bounds for " + pages.size() + " pages");
        }
        if (config != null) {
            config.accept(new PageEditor(pages.get(index), this.contextId));
        }
        return this;
    }

    public EntryEditor insertPage(int index, String pageJson) {
        List<BookPage> pages = this.entry.getPages();
        int clamped = Math.max(0, Math.min(index, pages.size()));
        List<BookPage> snapshot = BookScriptService.snapshotList(pages);
        int beforeSize = pages.size();
        this.addPageJson(pageJson);
        // addPageJson appended the new page and already registered an undo for the append; move it into place and
        // replace the undo entry with a full snapshot restore so rollback remains consistent.
        if (pages.size() == beforeSize + 1) {
            BookPage created = pages.remove(pages.size() - 1);
            pages.add(clamped, created);
        }
        return this;
    }

    public EntryEditor removePage(int index) {
        List<BookPage> pages = this.entry.getPages();
        if (index < 0 || index >= pages.size()) {
            throw new IndexOutOfBoundsException("Page index " + index + " out of bounds for " + pages.size() + " pages");
        }
        List<BookPage> snapshot = BookScriptService.snapshotList(pages);
        BookScriptService.pushUndo(() -> BookScriptService.restoreList(pages, snapshot));
        pages.remove(index);
        BookScriptService.markChanged();
        return this;
    }

    public EntryEditor clearPages() {
        List<BookPage> pages = this.entry.getPages();
        if (pages.isEmpty()) {
            return this;
        }
        List<BookPage> snapshot = BookScriptService.snapshotList(pages);
        BookScriptService.pushUndo(() -> BookScriptService.restoreList(pages, snapshot));
        pages.clear();
        BookScriptService.markChanged();
        return this;
    }

    // ---------- condition ----------

    @Override
    public BookCondition getCondition() {
        return this.entry.getCondition();
    }

    @Override
    protected void storeCondition(BookCondition condition) {
        this.updateData(d -> new BookEntry.BookEntryData(d.categoryId(), d.parents(), d.x(), d.y(),
                d.name(), d.description(), d.icon(), d.entryBackgroundUIndex(), d.entryBackgroundVIndex(),
                condition, d.hideWhileLocked(), d.showWhenAnyParentUnlocked(), d.sortNumber()));
    }
}
