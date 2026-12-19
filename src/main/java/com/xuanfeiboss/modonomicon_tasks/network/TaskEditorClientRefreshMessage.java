package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: Modonomicon book data has just been re-synced; rebuild and prerender the client books.
 */
public final class TaskEditorClientRefreshMessage implements CustomPacketPayload {
    public static final TaskEditorClientRefreshMessage INSTANCE = new TaskEditorClientRefreshMessage();
    public static final Type<TaskEditorClientRefreshMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "editor_client_refresh"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TaskEditorClientRefreshMessage> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    private TaskEditorClientRefreshMessage() {
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
