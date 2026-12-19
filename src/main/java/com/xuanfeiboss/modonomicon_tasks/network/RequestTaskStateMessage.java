package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RequestTaskStateMessage() implements CustomPacketPayload {
    public static final RequestTaskStateMessage INSTANCE = new RequestTaskStateMessage();

    public static final Type<RequestTaskStateMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "request_task_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestTaskStateMessage> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}