package com.xuanfeiboss.modonomicon_tasks.script;

import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskData;

import java.util.List;

/**
 * Read-only snapshot of a task, returned by {@code ModonomiconTasks.getTasks()} and
 * {@code ModonomiconTasks.getTask(id)}. Use {@code modifyTask} to change tasks.
 */
public final class TaskView {
    private final TaskData data;

    private TaskView(TaskData data) {
        this.data = data;
    }

    public static TaskView of(TaskDefinition definition) {
        return new TaskView(TaskData.fromDefinition(TaskIds.id("api_view"), definition));
    }

    public String getId() {
        return this.data.id;
    }

    public String getTitle() {
        return this.data.title;
    }

    public String getDescription() {
        return this.data.description;
    }

    public String getIconItem() {
        return this.data.iconItem;
    }

    public boolean hasSubmit() {
        return this.data.hasSubmit;
    }

    /** "item", "tag" or "items" ("none" if the task has no submission requirement). */
    public String getSubmitMode() {
        return this.data.hasSubmit ? this.data.submitMode : "none";
    }

    public String getSubmitValue() {
        return this.data.hasSubmit ? this.data.submitValue : "";
    }

    public int getSubmitCount() {
        return this.data.hasSubmit ? this.data.submitCount : 0;
    }

    public boolean isSubmitConsume() {
        return this.data.submitConsume;
    }

    /** Task ids that must be completed before this task unlocks. */
    public List<String> getRequires() {
        return List.copyOf(this.data.requires);
    }

    /** KubeJS condition ids attached as unlock conditions. */
    public List<String> getUnlockConditions() {
        return List.copyOf(this.data.kjsConditions);
    }

    /** "none", "advancement", "task_completed", "all_tasks", "any_tasks" or "kjs". */
    public String getCompletionType() {
        return this.data.autoType;
    }

    public String getCompletionValue() {
        return this.data.autoValue;
    }

    /** True when the task has no item submission and no auto-completion condition (click the check to finish). */
    public boolean isManualCompletion() {
        return !this.data.hasSubmit && "none".equals(this.data.autoType);
    }

    public boolean isHideWhenLocked() {
        return this.data.hideWhenLocked;
    }

    public List<String> getRewardItems() {
        return List.copyOf(this.data.rewardItems);
    }

    public int getRewardXp() {
        return this.data.rewardXp;
    }

    public String getRewardCommand() {
        return this.data.rewardCommand;
    }
}
