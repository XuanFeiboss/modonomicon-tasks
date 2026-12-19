package com.xuanfeiboss.modonomicon_tasks.condition;

import com.google.gson.JsonObject;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Modonomicon unlock condition that is true once the given task has been completed by the player.
 * Can be used on pages, entries, categories and task availability conditions.
 */
public class TaskCompletedCondition extends BookCondition {
    private final ResourceLocation taskId;

    public TaskCompletedCondition(Component tooltip, ResourceLocation taskId) {
        super(tooltip);
        this.taskId = taskId;
    }

    public static TaskCompletedCondition fromJson(ResourceLocation conditionParentId, JsonObject json, HolderLookup.Provider provider) {
        ResourceLocation taskId = TaskIds.resolve(GsonHelper.getAsString(json, "task_id"), conditionParentId);
        return new TaskCompletedCondition(tooltipFromJson(json, provider), taskId);
    }

    public static TaskCompletedCondition fromNetwork(RegistryFriendlyByteBuf buffer) {
        Component tooltip = buffer.readBoolean() ? ComponentSerialization.STREAM_CODEC.decode(buffer) : null;
        ResourceLocation taskId = buffer.readResourceLocation();
        return new TaskCompletedCondition(tooltip, taskId);
    }

    public ResourceLocation taskId() {
        return this.taskId;
    }

    @Override
    public ResourceLocation getType() {
        return TaskIds.CONDITION_TASK_COMPLETED;
    }

    @Override
    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeBoolean(this.tooltip != null);
        if (this.tooltip != null) {
            ComponentSerialization.STREAM_CODEC.encode(buffer, this.tooltip);
        }
        buffer.writeResourceLocation(this.taskId);
    }

    @Override
    public boolean test(BookConditionContext context, Player player) {
        return TaskManager.isCompleted(player, this.taskId);
    }

    @Override
    public List<Component> getTooltip(Player player, BookConditionContext context) {
        if (this.tooltip != null) {
            return List.of(this.tooltip);
        }
        var definition = TaskCatalog.get().get(this.taskId);
        Component taskName = definition != null ? definition.displayTitle() : Component.literal(this.taskId.toString());
        return List.of(Component.translatable("tooltip.modonomicon_tasks.condition.task_completed", taskName));
    }
}