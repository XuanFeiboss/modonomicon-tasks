package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: asks the server to verify permissions and send the editor data.
 */
public final class RequestEditorOpenMessage implements CustomPacketPayload {
    public static final RequestEditorOpenMessage INSTANCE = new RequestEditorOpenMessage();
    public static final Type<RequestEditorOpenMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "editor_open_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestEditorOpenMessage> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    private RequestEditorOpenMessage() {
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
