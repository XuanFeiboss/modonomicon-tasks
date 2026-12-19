package com.xuanfeiboss.modonomicon_tasks.condition;

import com.google.gson.JsonObject;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Modonomicon unlock condition that tests a list of tasks:
 * either all of them must be completed, or at least one of them.
 */
public class TaskListCondition extends BookCondition {
    private final List<ResourceLocation> taskIds;
    private final boolean requireAll;

    public TaskListCondition(Component tooltip, List<ResourceLocation> taskIds, boolean requireAll) {
        super(tooltip);
        if (taskIds.isEmpty()) {
            throw new IllegalArgumentException("TaskListCondition needs at least one task id");
        }
        this.taskIds = List.copyOf(taskIds);
        this.requireAll = requireAll;
    }

    public static TaskListCondition fromJson(ResourceLocation conditionParentId, JsonObject json, HolderLookup.Provider provider, boolean requireAll) {
        var array = GsonHelper.getAsJsonArray(json, "tasks");
        List<ResourceLocation> ids = new ArrayList<>();
        for (var element : array) {
            ids.add(TaskIds.resolve(element.getAsString(), conditionParentId));
        }
        return new TaskListCondition(tooltipFromJson(json, provider), ids, requireAll);
    }

    public static TaskListCondition fromNetwork(RegistryFriendlyByteBuf buffer, boolean requireAll) {
        Component tooltip = buffer.readBoolean() ? ComponentSerialization.STREAM_CODEC.decode(buffer) : null;
        int size = buffer.readVarInt();
        List<ResourceLocation> ids = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ids.add(buffer.readResourceLocation());
        }
        return new TaskListCondition(tooltip, ids, requireAll);
    }

    public List<ResourceLocation> taskIds() {
        return this.taskIds;
    }

    public boolean requireAll() {
        return this.requireAll;
    }

    @Override
    public ResourceLocation getType() {
        return this.requireAll ? TaskIds.CONDITION_ALL_TASKS_COMPLETED : TaskIds.CONDITION_ANY_TASKS_COMPLETED;
    }

    @Override
    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeBoolean(this.tooltip != null);
        if (this.tooltip != null) {
            ComponentSerialization.STREAM_CODEC.encode(buffer, this.tooltip);
        }
        buffer.writeVarInt(this.taskIds.size());
        for (ResourceLocation id : this.taskIds) {
            buffer.writeResourceLocation(id);
        }
    }

    @Override
    public boolean test(BookConditionContext context, Player player) {
        if (this.requireAll) {
            for (ResourceLocation id : this.taskIds) {
                if (!TaskManager.isCompleted(player, id)) {
                    return false;
                }
            }
            return true;
        }
        for (ResourceLocation id : this.taskIds) {
            if (TaskManager.isCompleted(player, id)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Component> getTooltip(Player player, BookConditionContext context) {
        if (this.tooltip != null) {
            return List.of(this.tooltip);
        }
        var catalog = TaskCatalog.get();
        List<Component> names = new ArrayList<>();
        for (ResourceLocation id : this.taskIds) {
            TaskDefinition definition = catalog.get(id);
            names.add(definition != null ? definition.displayTitle() : Component.literal(id.toString()));
        }
        Component joined = Component.literal("");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                joined = joined.copy().append(Component.literal(", "));
            }
            joined = joined.copy().append(names.get(i));
        }
        return List.of(Component.translatable(this.requireAll
                ? "tooltip.modonomicon_tasks.condition.all_tasks_completed"
                : "tooltip.modonomicon_tasks.condition.any_tasks_completed", joined));
    }
}