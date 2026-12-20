package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Sent when the player clicks the check button of a task that has no submission item
 * requirement and no automatic completion condition.
 */
public record CompleteTaskMessage(ResourceLocation taskId) implements CustomPacketPayload {
    public static final Type<CompleteTaskMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "complete_task"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CompleteTaskMessage> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, CompleteTaskMessage::taskId,
            CompleteTaskMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}