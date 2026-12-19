package com.xuanfeiboss.modonomicon_tasks.task;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * World-global task progress (completion + submitted item counts per player).
 */
public class TaskSavedData extends SavedData {
    public static final String DATA_NAME = "modonomicon_tasks";

    private static final Codec<Map<ResourceLocation, Boolean>> COMPLETED_CODEC =
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.BOOL);
    private static final Codec<Map<ResourceLocation, Integer>> SUBMITTED_CODEC =
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT);

    public static final Codec<TaskSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING.xmap(UUID::fromString, UUID::toString), PlayerTaskState.CODEC)
                    .optionalFieldOf("players", Map.of())
                    .forGetter(data -> data.players)
    ).apply(instance, TaskSavedData::new));

    private final Map<UUID, PlayerTaskState> players;

    public TaskSavedData() {
        this(Map.of());
    }

    public TaskSavedData(Map<UUID, PlayerTaskState> players) {
        this.players = new HashMap<>(players);
    }

    public static TaskSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        return CODEC.parse(NbtOps.INSTANCE, tag.get("data")).result().orElseGet(TaskSavedData::new);
    }

    public static TaskSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TaskSavedData::new, TaskSavedData::load, net.minecraft.util.datafix.DataFixTypes.LEVEL),
                DATA_NAME);
    }

    public PlayerTaskState getPlayerState(UUID playerId) {
        return this.players.computeIfAbsent(playerId, id -> {
            this.setDirty();
            return new PlayerTaskState();
        });
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag, HolderLookup.@NotNull Provider provider) {
        tag.put("data", CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow());
        return tag;
    }

    public static final class PlayerTaskState {
        public static final Codec<PlayerTaskState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                COMPLETED_CODEC.optionalFieldOf("completed", Map.of()).forGetter(state -> state.completed),
                SUBMITTED_CODEC.optionalFieldOf("submitted", Map.of()).forGetter(state -> state.submitted)
        ).apply(instance, PlayerTaskState::new));

        private final Map<ResourceLocation, Boolean> completed;
        private final Map<ResourceLocation, Integer> submitted;

        public PlayerTaskState() {
            this(Map.of(), Map.of());
        }

        public PlayerTaskState(Map<ResourceLocation, Boolean> completed, Map<ResourceLocation, Integer> submitted) {
            this.completed = new HashMap<>(completed);
            this.submitted = new HashMap<>(submitted);
            // defensive: some hand-edited saves may contain explicit false values
            this.completed.entrySet().removeIf(entry -> !Boolean.TRUE.equals(entry.getValue()));
            this.submitted.entrySet().removeIf(entry -> entry.getValue() == null || entry.getValue() <= 0);
        }

        public boolean isCompleted(ResourceLocation taskId) {
            return Boolean.TRUE.equals(this.completed.get(taskId));
        }

        /**
         * @return true if this call changed the state to completed
         */
        public boolean markCompleted(ResourceLocation taskId) {
            if (this.isCompleted(taskId)) {
                return false;
            }
            this.completed.put(taskId, Boolean.TRUE);
            return true;
        }

        public int getSubmitted(ResourceLocation taskId) {
            return this.submitted.getOrDefault(taskId, 0);
        }

        public void setSubmitted(ResourceLocation taskId, int amount) {
            if (amount <= 0) {
                this.submitted.remove(taskId);
            } else {
                this.submitted.put(taskId, amount);
            }
        }

        public void setCompleted(ResourceLocation taskId, boolean completed) {
            if (completed) {
                this.completed.put(taskId, Boolean.TRUE);
            } else {
                this.completed.remove(taskId);
            }
        }

        public void clear(ResourceLocation taskId) {
            this.completed.remove(taskId);
            this.submitted.remove(taskId);
        }

        public boolean isEmpty() {
            return this.completed.isEmpty() && this.submitted.isEmpty();
        }
    }
}