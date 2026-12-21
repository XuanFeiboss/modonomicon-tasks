package com.xuanfeiboss.modonomicon_tasks;

import net.minecraft.resources.ResourceLocation;

public final class TaskIds {
    public static final ResourceLocation PAGE_TASK = id("task");
    public static final ResourceLocation CONDITION_TASK_COMPLETED = id("task_completed");
    public static final ResourceLocation CONDITION_ALL_TASKS_COMPLETED = id("all_tasks_completed");
    public static final ResourceLocation CONDITION_ANY_TASKS_COMPLETED = id("any_tasks_completed");
    public static final ResourceLocation CONDITION_KJS = id("kjs");
    public static final ResourceLocation CONDITION_CLICK = id("click");
    public static final ResourceLocation GUIDE_BOOK = id("guide");

    private TaskIds() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, path);
    }

    /**
     * Resolves a task id. Ids without a namespace use the namespace of the book/content that declared them.
     */
    public static ResourceLocation resolve(String raw, ResourceLocation parentId) {
        if (raw.indexOf(':') >= 0) {
            return ResourceLocation.parse(raw);
        }
        String namespace = parentId != null ? parentId.getNamespace() : ModonomiconTasks.MOD_ID;
        return ResourceLocation.fromNamespaceAndPath(namespace, raw);
    }
}