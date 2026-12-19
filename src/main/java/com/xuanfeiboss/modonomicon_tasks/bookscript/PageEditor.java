package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.page.BookImagePage;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.book.page.BookSpotlightPage;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.mojang.datafixers.util.Either;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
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
