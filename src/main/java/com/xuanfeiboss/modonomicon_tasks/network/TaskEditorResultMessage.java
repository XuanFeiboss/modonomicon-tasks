package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client response for editor open/save requests.
 */
public record TaskEditorResultMessage(boolean success, Component message,
                                      String bookId, String categoryId, String entryId, int pageNumber)
        implements CustomPacketPayload {
    public static final Type<TaskEditorResultMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "editor_result"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TaskEditorResultMessage> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> {
                buf.writeBoolean(message.success);
                ComponentSerialization.STREAM_CODEC.encode(buf, message.message);
                buf.writeUtf(message.bookId == null ? "" : message.bookId, 256);
                buf.writeUtf(message.categoryId == null ? "" : message.categoryId, 256);
                buf.writeUtf(message.entryId == null ? "" : message.entryId, 512);
                buf.writeVarInt(message.pageNumber);
            },
            buf -> new TaskEditorResultMessage(
                    buf.readBoolean(),
                    ComponentSerialization.STREAM_CODEC.decode(buf),
                    buf.readUtf(256),
                    buf.readUtf(256),
                    buf.readUtf(512),
                    buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
