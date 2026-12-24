package com.xuanfeiboss.modonomicon_tasks.editor;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookAdvancementCondition;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.book.TaskSidebar;
import com.xuanfeiboss.modonomicon_tasks.condition.KjsCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskCompletedCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskListCondition;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Editable, serializable form of a task page, stored per page in the world's editor overrides.
 */
public final class TaskPageData {
    public String entryId = "";
    public String editorId = "";
    public boolean custom = false;
    public boolean removed = false;
    public String anchor = "";
    public String title = "";
    public String text = "";
    public String unlockType = "none";
    public String unlockValue = "";
    public List<TaskData> tasks = new ArrayList<>();
    public TaskSidebar sidebar = new TaskSidebar();

    public TaskPageData copy() {
        TaskPageData copy = new TaskPageData();
        copy.entryId = this.entryId;
        copy.editorId = this.editorId;
        copy.custom = this.custom;
        copy.removed = this.removed;
        copy.anchor = this.anchor;
        copy.title = this.title;
        copy.text = this.text;
        copy.unlockType = this.unlockType;
        copy.unlockValue = this.unlockValue;
        copy.tasks = new ArrayList<>();
        if (this.tasks != null) {
            for (TaskData task : this.tasks) {
                copy.tasks.add(task.copy());
            }
        }
        copy.sidebar = this.sidebar == null ? new TaskSidebar() : this.sidebar.copy();
        return copy;
    }

    public static TaskPageData fromPage(String entryId, BookTaskPage page, int index) {
        TaskPageData data = new TaskPageData();
        data.entryId = entryId;
        data.editorId = page.effectiveEditorId(index);
        data.custom = page.isCustom();
        data.removed = false;
        data.anchor = page.getAnchor() == null ? "" : page.getAnchor();
        data.title = safeHolderText(page.getTitle());
        data.text = safeHolderText(page.getText());
        applyCondition(data, page.getCondition());
        for (TaskDefinition task : page.getTasks()) {
            data.tasks.add(TaskData.fromDefinition(safeEntryId(entryId), task));
        }
        data.sidebar = page.getSidebar().copy();
        return data;
    }

    private static String safeHolderText(BookTextHolder holder) {
        if (holder == null) {
            return "";
        }
        return holder.hasComponent() ? holder.getComponent().getString() : holder.getKey();
    }

    private static ResourceLocation safeEntryId(String entryId) {
        ResourceLocation id = ResourceLocation.tryParse(entryId);
        return id == null ? TaskIds.id("editor") : id;
    }

    private static void applyCondition(TaskPageData data, @Nullable BookCondition condition) {
        if (condition instanceof TaskCompletedCondition completed) {
            data.unlockType = "task_completed";
            data.unlockValue = completed.taskId().toString();
        } else if (condition instanceof TaskListCondition list) {
            data.unlockType = list.requireAll() ? "all_tasks" : "any_tasks";
            List<String> ids = new ArrayList<>();
            for (ResourceLocation taskId : list.taskIds()) {
                ids.add(taskId.toString());
            }
            data.unlockValue = String.join(", ", ids);
        } else if (condition instanceof BookAdvancementCondition advancement) {
            data.unlockType = "advancement";
            data.unlockValue = TaskData.extractAdvancementId(advancement);
        } else if (condition instanceof KjsCondition kjs) {
            data.unlockType = "kjs";
            data.unlockValue = kjs.conditionId().toString();
        } else if (condition != null && !(condition instanceof BookNoneCondition)) {
            // Editor-supported subset: unknown condition types are converted to "none" when the page is saved.
            data.unlockType = "none";
            data.unlockValue = "";
        }
    }

    public BookTaskPage build(HolderLookup.Provider provider) {
        ResourceLocation parentId = ResourceLocation.parse(this.entryId);
        String titleText = this.title == null ? "" : this.title;
        String bodyText = this.text == null ? "" : this.text;
        BookTextHolder titleHolder = titleText.isEmpty() ? BookTextHolder.EMPTY : new BookTextHolder(titleText);
        BookTextHolder textHolder = bodyText.isEmpty() ? BookTextHolder.EMPTY : new BookTextHolder(bodyText);

        BookCondition condition = this.unlockType == null || this.unlockType.isBlank() || "none".equals(this.unlockType)
                ? new BookNoneCondition()
                : TaskData.buildCondition(parentId, this.unlockType, this.unlockValue);

        List<TaskDefinition> definitions = new ArrayList<>();
        if (this.tasks != null) {
            for (TaskData task : this.tasks) {
                definitions.add(task.build(parentId, provider));
            }
        }

        String id = this.editorId == null || this.editorId.isBlank() ? "page_" + System.currentTimeMillis() : this.editorId;
        String pageAnchor = this.anchor == null ? "" : this.anchor;
        BookTaskPage page = new BookTaskPage(titleHolder, textHolder, false, true, definitions, pageAnchor, condition, id, this.custom);
        page.setSidebar(this.sidebar == null ? new TaskSidebar() : this.sidebar.copy());
        return page;
    }

    /**
     * @return a translated error component, or null if this page data is valid.
     */
    @Nullable
    public Component validate() {
        if (this.entryId == null || ResourceLocation.tryParse(this.entryId) == null) {
            return Component.translatable("editor.modonomicon_tasks.error.invalid_entry", this.entryId == null ? "" : this.entryId);
        }
        if (this.editorId == null || this.editorId.isBlank()) {
            return Component.translatable("editor.modonomicon_tasks.error.empty_page_id");
        }
        ResourceLocation parentId = ResourceLocation.parse(this.entryId);
        String unlock = this.unlockType == null ? "none" : this.unlockType;
        String value = this.unlockValue == null ? "" : this.unlockValue.trim();
        if ("kjs".equals(unlock)) {
            if (value.isEmpty()) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", "");
            }
            try {
                TaskIds.resolve(value, parentId);
            } catch (Exception e) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", value);
            }
        } else if ("advancement".equals(unlock)) {
            if (ResourceLocation.tryParse(value) == null) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_advancement", value);
            }
        } else if ("task_completed".equals(unlock)) {
            if (value.isEmpty()) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_list");
            }
            try {
                TaskIds.resolve(value, parentId);
            } catch (Exception e) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", value);
            }
        } else if ("all_tasks".equals(unlock) || "any_tasks".equals(unlock)) {
            try {
                TaskData.parseTaskIdList(value, parentId);
            } catch (Exception e) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_list");
            }
        }

        Set<String> taskIds = new HashSet<>();
        if (this.tasks != null) {
            for (TaskData task : this.tasks) {
                Component error = task.validate(parentId);
                if (error != null) {
                    return error;
                }
                String resolved = TaskIds.resolve(task.id.trim(), parentId).toString();
                if (!taskIds.add(resolved)) {
                    return Component.translatable("editor.modonomicon_tasks.error.duplicate_task_id", resolved);
                }
            }
        }
        return null;
    }
}