package com.xuanfeiboss.modonomicon_tasks.task;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Server-authoritative snapshot of one task for the local player, synced to the client.
 */
public record TaskClientState(boolean available, boolean completed, int submitted) {
    public static final StreamCodec<RegistryFriendlyByteBuf, TaskClientState> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, TaskClientState::available,
            ByteBufCodecs.BOOL, TaskClientState::completed,
            ByteBufCodecs.VAR_INT, TaskClientState::submitted,
            TaskClientState::new
    );

    public static final TaskClientState LOCKED = new TaskClientState(false, false, 0);
}