package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SubmitTaskMessage(ResourceLocation taskId, int quantity) implements CustomPacketPayload {
    public static final Type<SubmitTaskMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "submit_task"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SubmitTaskMessage> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, SubmitTaskMessage::taskId,
            ByteBufCodecs.VAR_INT, SubmitTaskMessage::quantity,
            SubmitTaskMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}