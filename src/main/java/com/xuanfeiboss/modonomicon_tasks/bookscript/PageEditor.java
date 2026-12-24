package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.page.BookImagePage;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.book.page.BookSpotlightPage;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.book.TaskSidebar;
import com.mojang.datafixers.util.Either;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.script.TaskEditor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Fluent editor for any page inside an entry (text, task, spotlight, image, empty, ...). */
public final class PageEditor extends BaseEditor {
    private final BookPage page;

    public PageEditor(BookPage page, ResourceLocation contextId) {
        super(contextId);
        this.page = page;
    }

    public String getType() {
        return this.page.getType().toString();
    }

    public String getAnchor() {
        return this.page.getAnchor();
    }

    public PageEditor setAnchor(String anchor) {
        BookScriptService.setProperty(this.page, "anchor", anchor == null ? "" : anchor.trim());
        return this;
    }

    private void requireField(String field, String action) {
        if (!Reflect.hasField(this.page.getClass(), field)) {
            throw new IllegalArgumentException("Page type '" + this.getType() + "' does not support " + action);
        }
    }

    public PageEditor setTitle(String title) {
        this.requireField("title", "setTitle");
        BookScriptService.setProperty(this.page, "title", new BookTextHolder(title == null ? "" : title));
        return this;
    }

    public PageEditor setText(String text) {
        this.requireField("text", "setText");
        BookScriptService.setProperty(this.page, "text", new BookTextHolder(text == null ? "" : text));
        return this;
    }

    public PageEditor setUseMarkdownTitle(boolean value) {
        this.requireField("useMarkdownInTitle", "setUseMarkdownTitle");
        BookScriptService.setProperty(this.page, "useMarkdownInTitle", value);
        return this;
    }

    public PageEditor setShowTitleSeparator(boolean value) {
        this.requireField("showTitleSeparator", "setShowTitleSeparator");
        BookScriptService.setProperty(this.page, "showTitleSeparator", value);
        return this;
    }

    // ---------- task page ----------

    private BookTaskPage requireTaskPage() {
        if (!(this.page instanceof BookTaskPage taskPage)) {
            throw new IllegalArgumentException("Page type '" + this.getType() + "' is not a task page");
        }
        return taskPage;
    }

    public int getTaskCount() {
        return this.page instanceof BookTaskPage taskPage ? taskPage.getTasks().size() : 0;
    }

    public PageEditor setEditorId(String editorId) {
        BookTaskPage taskPage = this.requireTaskPage();
        String clean = editorId == null || editorId.isBlank() ? null : editorId.trim();
        BookScriptService.setProperty(taskPage, "editorId", clean);
        return this;
    }

    public PageEditor addTask(String taskId, Consumer<TaskEditor> config) {
        BookTaskPage taskPage = this.requireTaskPage();
        ResourceLocation resolved = this.resolve(taskId);
        TaskEditor editor = TaskEditor.create(resolved);
        if (config != null) {
            config.accept(editor);
        }
        TaskDefinition definition = editor.build();
        List<TaskDefinition> tasks = taskPage.getTasks();
        List<TaskDefinition> snapshot = BookScriptService.snapshotList(tasks);
        BookScriptService.pushUndo(() -> BookScriptService.restoreList(tasks, snapshot));
        tasks.add(definition);
        BookScriptService.markChanged();
        return this;
    }

    public PageEditor editTask(int index, Consumer<TaskEditor> config) {
        BookTaskPage taskPage = this.requireTaskPage();
        List<TaskDefinition> tasks = taskPage.getTasks();
        if (index < 0 || index >= tasks.size()) {
            throw new IndexOutOfBoundsException("Task index " + index + " out of bounds for " + tasks.size() + " tasks");
        }
        TaskDefinition base = tasks.get(index);
        TaskEditor editor = new TaskEditor(base);
        if (config != null) {
            config.accept(editor);
        }
        TaskDefinition replacement = editor.build();
        List<TaskDefinition> snapshot = BookScriptService.snapshotList(tasks);
        BookScriptService.pushUndo(() -> BookScriptService.restoreList(tasks, snapshot));
        tasks.set(index, replacement);
        BookScriptService.markChanged();
        return this;
    }

    public PageEditor removeTask(int index) {
        BookTaskPage taskPage = this.requireTaskPage();
        List<TaskDefinition> tasks = taskPage.getTasks();
        if (index < 0 || index >= tasks.size()) {
            throw new IndexOutOfBoundsException("Task index " + index + " out of bounds for " + tasks.size() + " tasks");
        }
        List<TaskDefinition> snapshot = BookScriptService.snapshotList(tasks);
        BookScriptService.pushUndo(() -> BookScriptService.restoreList(tasks, snapshot));
        tasks.remove(index);
        BookScriptService.markChanged();
        return this;
    }

    public PageEditor clearTasks() {
        BookTaskPage taskPage = this.requireTaskPage();
        List<TaskDefinition> tasks = taskPage.getTasks();
        if (tasks.isEmpty()) {
            return this;
        }
        List<TaskDefinition> snapshot = BookScriptService.snapshotList(tasks);
        BookScriptService.pushUndo(() -> BookScriptService.restoreList(tasks, snapshot));
        tasks.clear();
        BookScriptService.markChanged();
        return this;
    }

    // ---------- task page right sidebar ----------

    private PageEditor editSidebar(BookTaskPage taskPage, java.util.function.Consumer<TaskSidebar> modifier) {
        TaskSidebar snapshot = taskPage.getSidebar().copy();
        TaskSidebar replacement = taskPage.getSidebar().copy();
        modifier.accept(replacement);
        replacement.normalize();
        BookScriptService.pushUndo(() -> taskPage.setSidebar(snapshot));
        taskPage.setSidebar(replacement);
        BookScriptService.markChanged();
        return this;
    }

    /** Sets the title shown in the task page's right sidebar header. */
    public PageEditor setSidebarTitle(String title) {
        BookTaskPage taskPage = this.requireTaskPage();
        return this.editSidebar(taskPage, sidebar -> sidebar.title = title == null ? "" : title.trim());
    }

    /** Whether the right sidebar starts opened the first time the task page is shown. Default false. */
    public PageEditor setSidebarOpenByDefault(boolean value) {
        BookTaskPage taskPage = this.requireTaskPage();
        return this.editSidebar(taskPage, sidebar -> sidebar.openByDefault = value);
    }

    private static String cleanSidebarIcon(String icon) {
        String clean = icon == null ? "" : icon.trim();
        if (clean.isEmpty()) {
            return "";
        }
        if (ResourceLocation.tryParse(clean) == null) {
            throw new IllegalArgumentException("Invalid sidebar icon item id: '" + icon + "'");
        }
        return clean;
    }

    private static String cleanSidebarProvider(String providerId) {
        String clean = providerId == null ? "" : providerId.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Sidebar data provider id must not be empty");
        }
        ResourceLocation id;
        try {
            id = clean.indexOf(':') >= 0 ? ResourceLocation.tryParse(clean) : TaskIds.resolve(clean, null);
        } catch (RuntimeException ex) {
            id = null;
        }
        if (id == null) {
            throw new IllegalArgumentException("Invalid sidebar data provider id: '" + providerId + "'");
        }
        return id.toString();
    }

    /** Adds a text block with an optional title to the task sidebar. */
    public PageEditor addSidebarText(String title, String text) {
        return this.addSidebarText(title, text, "");
    }

    /** Adds a text block with an item icon (e.g. {@code "minecraft:book"}) drawn before its content. */
    public PageEditor addSidebarText(String title, String text, String icon) {
        BookTaskPage taskPage = this.requireTaskPage();
        String cleanIcon = cleanSidebarIcon(icon);
        return this.editSidebar(taskPage, sidebar -> sidebar.addText(title == null ? "" : title, text == null ? "" : text, cleanIcon));
    }

    /** Adds a key/value data row to the task sidebar. */
    public PageEditor addSidebarData(String key, String value) {
        return this.addSidebarData(key, value, "");
    }

    /** Adds a key/value data row with an item icon drawn before the key. */
    public PageEditor addSidebarData(String key, String value, String icon) {
        BookTaskPage taskPage = this.requireTaskPage();
        String cleanIcon = cleanSidebarIcon(icon);
        return this.editSidebar(taskPage, sidebar -> sidebar.addData(key == null ? "" : key, value == null ? "" : value, cleanIcon));
    }

    /** Adds a live data row whose value comes from a KJS provider registered with ModonomiconTasks.registerSidebarData. No fallback value. */
    public PageEditor addSidebarDynamicData(String key, String providerId) {
        return this.addSidebarDynamicData(key, providerId, "", "");
    }

    /** Adds a live data row; {@code fallback} is shown when the provider is missing or returns null. */
    public PageEditor addSidebarDynamicData(String key, String providerId, String fallback) {
        return this.addSidebarDynamicData(key, providerId, fallback, "");
    }

    /**
     * Adds a live data row with a fallback value and an item icon.
     * The value refreshes automatically on the client while the provider is registered.
     */
    public PageEditor addSidebarDynamicData(String key, String providerId, String fallback, String icon) {
        BookTaskPage taskPage = this.requireTaskPage();
        String cleanProvider = cleanSidebarProvider(providerId);
        String cleanIcon = cleanSidebarIcon(icon);
        return this.editSidebar(taskPage, sidebar -> sidebar.addDynamicData(
                key == null ? "" : key, cleanProvider, fallback == null ? "" : fallback, cleanIcon));
    }

    /** Adds a live text block whose body comes from a KJS sidebar data provider (no fallback body). */
    public PageEditor addSidebarDynamicText(String title, String providerId) {
        return this.addSidebarDynamicText(title, providerId, "", "");
    }

    /** Adds a live text block whose body comes from a KJS sidebar data provider; fallback is shown when unavailable. */
    public PageEditor addSidebarDynamicText(String title, String providerId, String fallback) {
        return this.addSidebarDynamicText(title, providerId, fallback, "");
    }

    /** Adds a live text block with fallback body and an item icon. */
    public PageEditor addSidebarDynamicText(String title, String providerId, String fallback, String icon) {
        BookTaskPage taskPage = this.requireTaskPage();
        String cleanProvider = cleanSidebarProvider(providerId);
        String cleanIcon = cleanSidebarIcon(icon);
        return this.editSidebar(taskPage, sidebar -> sidebar.addDynamicText(
                title == null ? "" : title, cleanProvider, fallback == null ? "" : fallback, cleanIcon));
    }

    /**
     * Sets the item icon of an existing sidebar entry (0-based index, in the order entries were added:
     * text/dynamic/link entries all count). Pass an empty string to remove the icon.
     */
    public PageEditor setSidebarEntryIcon(int index, String icon) {
        BookTaskPage taskPage = this.requireTaskPage();
        int size = taskPage.getSidebar().entries.size();
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Sidebar entry index " + index + " out of bounds for " + size + " entries");
        }
        String cleanIcon = cleanSidebarIcon(icon);
        return this.editSidebar(taskPage, sidebar -> sidebar.entries.get(index).icon = cleanIcon);
    }

    /** Adds a clickable link to another entry in the same book (opens the entry's default page). */
    public PageEditor addSidebarLink(String label, String entryId) {
        return this.addSidebarLink(label, "", entryId, -1);
    }

    /** Adds a clickable link to another entry in the same book at a specific 0-based page index. */
    public PageEditor addSidebarLink(String label, String entryId, int page) {
        return this.addSidebarLink(label, "", entryId, page);
    }

    /**
     * Adds a clickable link to an entry in any book.
     *
     * @param bookId target book id, or an empty string to use the current book
     * @param page   target 0-based page index, or -1 to use the entry's default/remembered page
     */
    public PageEditor addSidebarLink(String label, String bookId, String entryId, int page) {
        BookTaskPage taskPage = this.requireTaskPage();
        String cleanEntry = entryId == null ? "" : entryId.trim();
        if (cleanEntry.isEmpty()) {
            throw new IllegalArgumentException("Sidebar link entry id must not be empty");
        }
        String cleanBook = bookId == null ? "" : bookId.trim();
        if (!cleanBook.isEmpty() && ResourceLocation.tryParse(cleanBook) == null) {
            throw new IllegalArgumentException("Invalid sidebar link book id: '" + bookId + "'");
        }
        int cleanPage = Math.max(-1, page);
        return this.editSidebar(taskPage, sidebar -> sidebar.addLink(label == null ? "" : label, cleanBook, cleanEntry, cleanPage, ""));
    }

    /** Adds a clickable link to a page of another entry in the same book identified by its page anchor. */
    public PageEditor addSidebarLinkAnchor(String label, String entryId, String anchor) {
        return this.addSidebarLinkAnchor(label, "", entryId, anchor);
    }

    /**
     * Adds a clickable link to a page of an entry in any book identified by its page anchor.
     *
     * @param bookId target book id, or an empty string to use the current book
     */
    public PageEditor addSidebarLinkAnchor(String label, String bookId, String entryId, String anchor) {
        BookTaskPage taskPage = this.requireTaskPage();
        String cleanEntry = entryId == null ? "" : entryId.trim();
        String cleanAnchor = anchor == null ? "" : anchor.trim();
        String cleanBook = bookId == null ? "" : bookId.trim();
        if (cleanEntry.isEmpty()) {
            throw new IllegalArgumentException("Sidebar link entry id must not be empty");
        }
        if (cleanAnchor.isEmpty()) {
            throw new IllegalArgumentException("Sidebar link anchor must not be empty");
        }
        if (!cleanBook.isEmpty() && ResourceLocation.tryParse(cleanBook) == null) {
            throw new IllegalArgumentException("Invalid sidebar link book id: '" + bookId + "'");
        }
        return this.editSidebar(taskPage, sidebar -> sidebar.addLink(label == null ? "" : label, cleanBook, cleanEntry, -1, cleanAnchor));
    }

    /** Removes all sidebar entries, the title and the open-by-default flag. */
    public PageEditor clearSidebar() {
        BookTaskPage taskPage = this.requireTaskPage();
        return this.editSidebar(taskPage, sidebar -> {
            sidebar.clear();
            sidebar.title = "";
            sidebar.openByDefault = false;
        });
    }

    // ---------- spotlight page ----------

    public PageEditor setSpotlightItem(String itemId) {
        if (!(this.page instanceof BookSpotlightPage)) {
            throw new IllegalArgumentException("Page type '" + this.getType() + "' is not a spotlight page");
        }
        BookScriptService.setProperty(this.page, "item", Either.left(new ItemStack(BaseEditor.parseItem(itemId))));
        return this;
    }

    // ---------- image page ----------

    public PageEditor setImages(List<String> imageIds) {
        if (!(this.page instanceof BookImagePage)) {
            throw new IllegalArgumentException("Page type '" + this.getType() + "' is not an image page");
        }
        List<ResourceLocation> ids = new ArrayList<>();
        if (imageIds != null) {
            for (String raw : imageIds) {
                if (raw != null && !raw.isBlank()) {
                    ids.add(BaseEditor.parseLocation(raw, "page image"));
                }
            }
        }
        ResourceLocation[] old = Reflect.get(this.page, "images", ResourceLocation[].class);
        ResourceLocation[] replacement = ids.toArray(ResourceLocation[]::new);
        BookScriptService.pushUndo(() -> Reflect.set(this.page, "images", old));
        Reflect.set(this.page, "images", replacement);
        BookScriptService.markChanged();
        return this;
    }

    public PageEditor setBorder(boolean border) {
        if (!(this.page instanceof BookImagePage)) {
            throw new IllegalArgumentException("Page type '" + this.getType() + "' is not an image page");
        }
        BookScriptService.setProperty(this.page, "border", border);
        return this;
    }

    public PageEditor setUseLegacyRendering(boolean value) {
        if (!(this.page instanceof BookImagePage)) {
            throw new IllegalArgumentException("Page type '" + this.getType() + "' is not an image page");
        }
        BookScriptService.setProperty(this.page, "useLegacyRendering", value);
        return this;
    }

    @Override
    public BookCondition getCondition() {
        return this.page.getCondition();
    }

    @Override
    protected void storeCondition(BookCondition condition) {
        BookScriptService.setProperty(this.page, "condition", condition);
    }
}
