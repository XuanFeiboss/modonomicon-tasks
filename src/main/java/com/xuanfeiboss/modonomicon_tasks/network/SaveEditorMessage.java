package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: persists the complete list of visual editor overrides.
 */
public record SaveEditorMessage(String overridesJson, String focusEntryId) implements CustomPacketPayload {
    public static final Type<SaveEditorMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "editor_save"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SaveEditorMessage> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> {
                buf.writeUtf(message.overridesJson == null ? "" : message.overridesJson, 2_000_000);
                buf.writeUtf(message.focusEntryId == null ? "" : message.focusEntryId, 512);
            },
            buf -> new SaveEditorMessage(buf.readUtf(2_000_000), buf.readUtf(512))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
