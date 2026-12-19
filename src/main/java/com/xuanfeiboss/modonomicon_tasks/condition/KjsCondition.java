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
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Modonomicon unlock condition backed by a KubeJS-registered predicate.
 * The condition only stores the script condition id (plus optional tooltip) so it is fully
 * serializable to clients and can be used on pages, entries, categories and task conditions.
 */
public class KjsCondition extends BookCondition {
    private final ResourceLocation conditionId;

    public KjsCondition(Component tooltip, ResourceLocation conditionId) {
        super(tooltip);
        this.conditionId = conditionId;
    }

    public static KjsCondition fromJson(ResourceLocation conditionParentId, JsonObject json, HolderLookup.Provider provider) {
        String raw;
        if (json.has("id")) {
            raw = GsonHelper.getAsString(json, "id");
        } else if (json.has("condition_id")) {
            raw = GsonHelper.getAsString(json, "condition_id");
        } else {
            throw new com.google.gson.JsonSyntaxException("KJS condition needs an 'id' field");
        }
        if (raw == null || raw.isBlank()) {
            throw new com.google.gson.JsonSyntaxException("KJS condition 'id' must not be empty");
        }
        return new KjsCondition(tooltipFromJson(json, provider), TaskIds.resolve(raw.trim(), conditionParentId));
    }

    public static KjsCondition fromNetwork(RegistryFriendlyByteBuf buffer) {
        Component tooltip = buffer.readBoolean() ? ComponentSerialization.STREAM_CODEC.decode(buffer) : null;
        ResourceLocation conditionId = buffer.readResourceLocation();
        return new KjsCondition(tooltip, conditionId);
    }

    public ResourceLocation conditionId() {
        return this.conditionId;
    }

    @Override
    public ResourceLocation getType() {
        return TaskIds.CONDITION_KJS;
    }

    @Override
    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeBoolean(this.tooltip != null);
        if (this.tooltip != null) {
            ComponentSerialization.STREAM_CODEC.encode(buffer, this.tooltip);
        }
        buffer.writeResourceLocation(this.conditionId);
    }

    @Override
    public boolean test(BookConditionContext context, Player player) {
        return ScriptConditionRegistry.test(this.conditionId, context, player);
    }

    @Override
    public List<Component> getTooltip(Player player, BookConditionContext context) {
        if (this.tooltip != null) {
            return List.of(this.tooltip);
        }
        String registeredTooltip = ScriptConditionRegistry.getTooltip(this.conditionId);
        if (registeredTooltip != null && !registeredTooltip.isBlank()) {
            return List.of(Component.translatable(registeredTooltip));
        }
        return List.of(Component.translatable("tooltip.modonomicon_tasks.condition.kjs", this.conditionId.toString()));
    }
}
