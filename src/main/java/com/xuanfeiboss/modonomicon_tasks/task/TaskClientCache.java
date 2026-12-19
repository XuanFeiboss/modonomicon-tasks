package com.xuanfeiboss.modonomicon_tasks.task;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Client-side cache of task snapshots received from the server.
 */
public final class TaskClientCache {
    private static volatile Map<ResourceLocation, TaskClientState> states = Map.of();
    private static volatile boolean canEdit = false;

    private TaskClientCache() {
    }

    /**
     * @return true if the task snapshot differs from the previously cached one
     */
    public static boolean update(Map<ResourceLocation, TaskClientState> newStates, boolean editorAccess) {
        Map<ResourceLocation, TaskClientState> immutable = Map.copyOf(newStates);
        boolean changed = !immutable.equals(states);
        states = immutable;
        canEdit = editorAccess;
        return changed;
    }

    public static void clear() {
        states = Map.of();
        canEdit = false;
    }

    public static boolean canEdit() {
        return canEdit;
    }

    public static TaskClientState get(ResourceLocation taskId) {
        return states.get(taskId);
    }

    public static boolean isCompleted(ResourceLocation taskId) {
        TaskClientState state = states.get(taskId);
        return state != null && state.completed();
    }

    public static int getSubmitted(ResourceLocation taskId) {
        TaskClientState state = states.get(taskId);
        return state == null ? 0 : state.submitted();
    }
}