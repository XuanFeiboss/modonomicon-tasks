package com.xuanfeiboss.modonomicon_tasks.editor;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-world persistent overrides created by the in-game task page editor.
 */
public class TaskEditorSavedData extends SavedData {
    public static final String DATA_NAME = "modonomicon_tasks_editor";
    private static final String TAG_OVERRIDES = "overrides";

    private List<TaskPageData> overrides = new ArrayList<>();

    public static TaskEditorSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        TaskEditorSavedData data = new TaskEditorSavedData();
        data.overrides = TaskEditorJson.fromJson(tag.getString(TAG_OVERRIDES));
        return data;
    }

    public static TaskEditorSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TaskEditorSavedData::new, TaskEditorSavedData::load, DataFixTypes.LEVEL),
                DATA_NAME);
    }

    public List<TaskPageData> overrides() {
        List<TaskPageData> copy = new ArrayList<>();
        for (TaskPageData page : this.overrides) {
            copy.add(page.copy());
        }
        return copy;
    }

    public boolean isEmpty() {
        return this.overrides.isEmpty();
    }

    public void replaceOverrides(List<TaskPageData> newOverrides) {
        List<TaskPageData> copy = new ArrayList<>();
        for (TaskPageData page : TaskEditorJson.normalize(newOverrides)) {
            copy.add(page.copy());
        }
        this.overrides = copy;
        this.setDirty();
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag, HolderLookup.@NotNull Provider provider) {
        tag.putString(TAG_OVERRIDES, TaskEditorJson.toJson(this.overrides));
        return tag;
    }
}