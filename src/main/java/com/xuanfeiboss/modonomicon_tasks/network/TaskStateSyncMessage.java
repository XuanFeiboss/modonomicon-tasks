package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.task.TaskClientState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record TaskStateSyncMessage(Map<ResourceLocation, TaskClientState> states, boolean canEdit) implements CustomPacketPayload {
    public static final Type<TaskStateSyncMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "task_state_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TaskStateSyncMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ResourceLocation.STREAM_CODEC, TaskClientState.STREAM_CODEC),
            TaskStateSyncMessage::states,
            ByteBufCodecs.BOOL,
            TaskStateSyncMessage::canEdit,
            TaskStateSyncMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}