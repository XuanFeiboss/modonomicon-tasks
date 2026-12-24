package com.xuanfeiboss.modonomicon_tasks.book;

import com.google.gson.JsonObject;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.RenderedBookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.client.gui.book.markdown.BookTextRenderer;
import com.klikli_dev.modonomicon.util.BookGsonHelper;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Modonomicon book page that keeps the original text page layout in its upper area and
 * shows only a bottom task hint row using Modonomicon's own page renderer pipeline and GUI widgets.
 */
public class BookTaskPage extends BookPage {
    private BookTextHolder title;
    private final boolean useMarkdownInTitle;
    private final boolean showTitleSeparator;
    private BookTextHolder text;
    private final List<TaskDefinition> tasks;
    /**
     * Optional right sidebar shown while this task page is open (defined by data pack JSON or KJS).
     */
    private TaskSidebar sidebar = new TaskSidebar();
    /**
     * Stable id used by the in-game editor to address this page across reloads.
     * Falls back to "page_<index>" for pages defined without an explicit JSON "id".
     */
    private String editorId;
    private final boolean custom;

    public BookTaskPage(BookTextHolder title, BookTextHolder text, boolean useMarkdownInTitle, boolean showTitleSeparator,
                        List<TaskDefinition> tasks, String anchor, BookCondition condition) {
        this(title, text, useMarkdownInTitle, showTitleSeparator, tasks, anchor, condition, null, false);
    }

    public BookTaskPage(BookTextHolder title, BookTextHolder text, boolean useMarkdownInTitle, boolean showTitleSeparator,
                        List<TaskDefinition> tasks, String anchor, BookCondition condition, String editorId, boolean custom) {
        super(anchor, condition);
        this.title = isNullHolder(title) ? new BookTextHolder("") : title;
        this.text = isNullHolder(text) ? new BookTextHolder("") : text;
        this.useMarkdownInTitle = useMarkdownInTitle;
        this.showTitleSeparator = showTitleSeparator;
        this.tasks = new ArrayList<>(tasks);
        this.editorId = editorId == null || editorId.isBlank() ? null : editorId;
        this.custom = custom;
    }

    private static boolean isNullHolder(BookTextHolder holder) {
        if (holder == null) {
            return true;
        }
        if (holder.hasComponent()) {
            return holder.getComponent() == null;
        }
        return holder.getKey() == null;
    }

    public static BookTaskPage fromJson(ResourceLocation entryId, JsonObject json, HolderLookup.Provider provider) {
        BookTextHolder title = BookGsonHelper.getAsBookTextHolder(json, "title", BookTextHolder.EMPTY, provider);
        boolean useMarkdownInTitle = GsonHelper.getAsBoolean(json, "use_markdown_title", false);
        boolean showTitleSeparator = GsonHelper.getAsBoolean(json, "show_title_separator", true);
        BookTextHolder text = BookGsonHelper.getAsBookTextHolder(json, "text", BookTextHolder.EMPTY, provider);
        String anchor = GsonHelper.getAsString(json, "anchor", "");
        BookCondition condition = json.has("condition")
                ? BookCondition.fromJson(entryId, json.getAsJsonObject("condition"), provider)
                : new BookNoneCondition();

        String editorId = GsonHelper.getAsString(json, "id", "");
        List<TaskDefinition> tasks = new ArrayList<>();
        if (json.has("tasks")) {
            for (var element : GsonHelper.getAsJsonArray(json, "tasks")) {
                if (element.isJsonObject()) {
                    tasks.add(TaskDefinition.fromJson(entryId, element.getAsJsonObject(), provider));
                }
            }
        }
        TaskSidebar sidebar = json.has("sidebar") ? TaskSidebar.fromJson(json.get("sidebar")) : new TaskSidebar();
        BookTaskPage page = new BookTaskPage(title, text, useMarkdownInTitle, showTitleSeparator, tasks, anchor, condition,
                editorId.isBlank() ? null : editorId, false);
        page.setSidebar(sidebar);
        return page;
    }

    public static BookTaskPage fromNetwork(RegistryFriendlyByteBuf buffer) {
        BookTextHolder title = BookTextHolder.fromNetwork(buffer);
        boolean useMarkdownInTitle = buffer.readBoolean();
        boolean showTitleSeparator = buffer.readBoolean();
        BookTextHolder text = BookTextHolder.fromNetwork(buffer);
        int count = buffer.readVarInt();
        List<TaskDefinition> tasks = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            tasks.add(TaskDefinition.fromNetwork(buffer));
        }
        TaskSidebar sidebar = TaskSidebar.fromNetwork(buffer);
        String anchor = buffer.readUtf();
        BookCondition condition = BookCondition.fromNetwork(buffer);
        String editorId = buffer.readUtf();
        boolean custom = buffer.readBoolean();
        BookTaskPage page = new BookTaskPage(title, text, useMarkdownInTitle, showTitleSeparator, tasks, anchor, condition,
                editorId.isBlank() ? null : editorId, custom);
        page.setSidebar(sidebar);
        return page;
    }

    @Override
    public ResourceLocation getType() {
        return TaskIds.PAGE_TASK;
    }

    @Override
    public void build(Level level, BookContentEntry parentEntry, int pageNum) {
        super.build(level, parentEntry, pageNum);
        this.ensureEditorId(pageNum);
        for (TaskDefinition task : this.tasks) {
            task.bind(this);
        }
        TaskCatalog.invalidate();
    }

    @Override
    public void prerenderMarkdown(BookTextRenderer textRenderer) {
        super.prerenderMarkdown(textRenderer);
        int titleColor = this.getParentEntry().getCategory().getBook().getDefaultTitleColor();

        if (!this.title.hasComponent()) {
            if (this.useMarkdownInTitle) {
                this.title = new RenderedBookTextHolder(this.title, textRenderer.render(this.title.getString()));
            } else {
                this.title = new BookTextHolder(Component.translatable(this.title.getKey())
                        .withStyle(Style.EMPTY.withBold(true).withColor(titleColor)));
            }
        }
        if (!this.text.hasComponent() && !this.text.isEmpty()) {
            this.text = new RenderedBookTextHolder(this.text, textRenderer.render(this.text.getString()));
        }
        for (TaskDefinition task : this.tasks) {
            task.prerenderMarkdown(textRenderer, titleColor);
        }
    }

    @Override
    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        this.title.toNetwork(buffer);
        buffer.writeBoolean(this.useMarkdownInTitle);
        buffer.writeBoolean(this.showTitleSeparator);
        this.text.toNetwork(buffer);
        buffer.writeVarInt(this.tasks.size());
        for (TaskDefinition task : this.tasks) {
            task.toNetwork(buffer);
        }
        this.getSidebar().toNetwork(buffer);
        super.toNetwork(buffer);
        buffer.writeUtf(this.editorId == null ? "" : this.editorId);
        buffer.writeBoolean(this.custom);
    }

    @Override
    public boolean matchesQuery(String query) {
        String lower = query.toLowerCase();
        if (this.title.getString().toLowerCase().contains(lower) || this.text.getString().toLowerCase().contains(lower)) {
            return true;
        }
        for (TaskDefinition task : this.tasks) {
            if (task.id().toString().toLowerCase().contains(lower)
                    || task.displayTitle().getString().toLowerCase().contains(lower)
                    || task.plainDescription().toLowerCase().contains(lower)) {
                return true;
            }
        }
        return this.getSidebar().matchesQuery(lower);
    }

    public boolean useMarkdownInTitle() {
        return this.useMarkdownInTitle;
    }

    public boolean showTitleSeparator() {
        return this.showTitleSeparator;
    }

    public BookTextHolder getTitle() {
        return this.title;
    }

    public boolean hasTitle() {
        return !this.title.isEmpty();
    }

    public BookTextHolder getText() {
        return this.text;
    }

    public boolean hasText() {
        return !this.text.isEmpty();
    }

    public List<TaskDefinition> getTasks() {
        return this.tasks;
    }

    public TaskSidebar getSidebar() {
        if (this.sidebar == null) {
            this.sidebar = new TaskSidebar();
        }
        return this.sidebar;
    }

    public void setSidebar(TaskSidebar sidebar) {
        this.sidebar = sidebar == null ? new TaskSidebar() : sidebar;
        this.sidebar.normalize();
    }

    /**
     * Replaces the task definition at the given index and re-binds it to this page.
     * Used by script modifiers and restore logic.
     */
    public void replaceTask(int index, TaskDefinition definition) {
        definition.bind(this);
        this.tasks.set(index, definition);
        TaskCatalog.invalidate();
    }

    public String editorId() {
        return this.editorId;
    }

    public boolean isCustom() {
        return this.custom;
    }

    public String effectiveEditorId(int fallbackIndex) {
        return this.editorId == null || this.editorId.isBlank() ? "page_" + fallbackIndex : this.editorId;
    }

    public void ensureEditorId(int fallbackIndex) {
        if (this.editorId == null || this.editorId.isBlank()) {
            this.editorId = "page_" + fallbackIndex;
        }
    }
}