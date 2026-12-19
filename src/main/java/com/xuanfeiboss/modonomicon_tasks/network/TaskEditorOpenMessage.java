package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: opens the visual task page editor with the current world overrides.
 */
public record TaskEditorOpenMessage(String overridesJson) implements CustomPacketPayload {
    public static final Type<TaskEditorOpenMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "editor_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TaskEditorOpenMessage> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> buf.writeUtf(message.overridesJson == null ? "" : message.overridesJson, 2_000_000),
            buf -> new TaskEditorOpenMessage(buf.readUtf(2_000_000))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
