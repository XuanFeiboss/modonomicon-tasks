package com.xuanfeiboss.modonomicon_tasks.condition;

import com.google.gson.JsonObject;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Special completion condition marker: a task whose {@code complete_when} is this condition
 * (and which has no item submission requirement) is completed by clicking the bottom check
 * button instead of automatic condition evaluation.
 *
 * <p>{@link #test(BookConditionContext, Player)} always returns {@code false} so the task
 * engine never auto-completes it.</p>
 */
public class ClickCompletionCondition extends BookCondition {
    public ClickCompletionCondition(Component tooltip) {
        super(tooltip);
    }

    public static ClickCompletionCondition fromJson(ResourceLocation conditionParentId, JsonObject json, HolderLookup.Provider provider) {
        return new ClickCompletionCondition(tooltipFromJson(json, provider));
    }

    public static ClickCompletionCondition fromNetwork(RegistryFriendlyByteBuf buffer) {
        Component tooltip = buffer.readBoolean() ? ComponentSerialization.STREAM_CODEC.decode(buffer) : null;
        return new ClickCompletionCondition(tooltip);
    }

    @Override
    public ResourceLocation getType() {
        return TaskIds.CONDITION_CLICK;
    }

    @Override
    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeBoolean(this.tooltip != null);
        if (this.tooltip != null) {
            ComponentSerialization.STREAM_CODEC.encode(buffer, this.tooltip);
        }
    }

    @Override
    public boolean test(BookConditionContext context, Player player) {
        // This condition is a manual completion marker, never an automatic completion trigger.
        return false;
    }

    @Override
    public List<Component> getTooltip(Player player, BookConditionContext context) {
        if (this.tooltip != null) {
            return List.of(this.tooltip);
        }
        return List.of(Component.translatable("tooltip.modonomicon_tasks.condition.click"));
    }
}