package com.xuanfeiboss.modonomicon_tasks.task;

import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.klikli_dev.modonomicon.bookstate.BookUnlockStateManager;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.condition.ScriptConditionRegistry;
import com.xuanfeiboss.modonomicon_tasks.network.ModNetwork;
import com.xuanfeiboss.modonomicon_tasks.network.TaskStateSyncMessage;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative task engine: submission, condition evaluation, rewards, persistence and syncing.
 */
public final class TaskManager {
    private static final Map<UUID, Map<ResourceLocation, TaskClientState>> LAST_SENT_SNAPSHOTS = new ConcurrentHashMap<>();

    private TaskManager() {
    }

    // ---------------------------------------------------------------------
    // Queries
    // ---------------------------------------------------------------------

    public static boolean isCompleted(Player player, ResourceLocation taskId) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.getServer() == null) {
                return false;
            }
            return TaskSavedData.get(serverPlayer.getServer())
                    .getPlayerState(serverPlayer.getUUID())
                    .isCompleted(taskId);
        }
        if (player != null) {
            return TaskClientCache.isCompleted(taskId);
        }
        return false;
    }

    public static int getSubmitted(Player player, ResourceLocation taskId) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.getServer() == null) {
                return 0;
            }
            return TaskSavedData.get(serverPlayer.getServer())
                    .getPlayerState(serverPlayer.getUUID())
                    .getSubmitted(taskId);
        }
        if (player != null) {
            return TaskClientCache.getSubmitted(taskId);
        }
        return 0;
    }

    public static boolean isAvailable(TaskDefinition definition, ServerPlayer player) {
        var condition = definition.availabilityCondition();
        if (condition == null) {
            return true;
        }
        var page = definition.ownerPage();
        if (page == null || page.getBook() == null) {
            ModonomiconTasks.LOG.warn("Task '{}' is not bound to a built book page yet; treating it as locked.", definition.id());
            return false;
        }
        return condition.test(BookConditionContext.of(page.getBook(), page), player);
    }

    // ---------------------------------------------------------------------
    // Submission from the book UI
    // ---------------------------------------------------------------------

    public static void submit(ServerPlayer player, ResourceLocation taskId, int requestedQuantity) {
        TaskDefinition definition = TaskCatalog.getFor(player.level()).get(taskId);
        if (definition == null) {
            error(player, "message.modonomicon_tasks.unknown_task", taskId.toString());
            return;
        }

        TaskSavedData data = TaskSavedData.get(player.getServer());
        TaskSavedData.PlayerTaskState state = data.getPlayerState(player.getUUID());

        if (state.isCompleted(taskId)) {
            error(player, "message.modonomicon_tasks.already_completed", definition.displayTitle());
            return;
        }
        if (!isAvailable(definition, player)) {
            error(player, "message.modonomicon_tasks.task_locked", definition.displayTitle());
            return;
        }
        TaskItemRequirement requirement = definition.submit();
        if (requirement == null) {
            error(player, "message.modonomicon_tasks.no_submit_requirement", definition.displayTitle());
            return;
        }

        int submitted = state.getSubmitted(taskId);
        int remaining = requirement.count() - submitted;
        if (remaining <= 0) {
            finishCompletion(player, data, state, definition, true);
            return;
        }

        int quantity = Mth.clamp(requestedQuantity, 1, remaining);
        int available = TaskInventoryHelper.countMatching(player, requirement);
        if (available < quantity) {
            error(player, "message.modonomicon_tasks.not_enough_items", quantity, available);
            return;
        }

        if (requirement.consume()) {
            int removed = TaskInventoryHelper.consumeMatching(player, requirement, quantity);
            if (removed < quantity) {
                error(player, "message.modonomicon_tasks.not_enough_items", quantity, available);
                return;
            }
        }

        int newSubmitted = submitted + quantity;
        state.setSubmitted(taskId, newSubmitted);
        data.setDirty();

        if (newSubmitted >= requirement.count()) {
            finishCompletion(player, data, state, definition, true);
        } else {
            player.displayClientMessage(Component.translatable("message.modonomicon_tasks.submitted",
                    quantity, definition.displayTitle(), newSubmitted, requirement.count()).withStyle(ChatFormatting.GREEN), true);
            sendSnapshot(player, true);
            evaluatePlayer(player, false);
        }
    }

    /**
     * Completes a task that has no item submission and no automatic completion condition
     * (clicked directly on the bottom check button).
     */
    public static void completeManual(ServerPlayer player, ResourceLocation taskId) {
        TaskDefinition definition = TaskCatalog.getFor(player.level()).get(taskId);
        if (definition == null) {
            error(player, "message.modonomicon_tasks.unknown_task", taskId.toString());
            return;
        }
        TaskSavedData data = TaskSavedData.get(player.getServer());
        TaskSavedData.PlayerTaskState state = data.getPlayerState(player.getUUID());
        if (state.isCompleted(taskId)) {
            error(player, "message.modonomicon_tasks.already_completed", definition.displayTitle());
            return;
        }
        if (!definition.isManualCompletion()) {
            error(player, "message.modonomicon_tasks.not_manual_task", definition.displayTitle());
            return;
        }
        if (!isAvailable(definition, player)) {
            error(player, "message.modonomicon_tasks.task_locked", definition.displayTitle());
            return;
        }
        finishCompletion(player, data, state, definition, true);
    }

    private static void finishCompletion(ServerPlayer player, TaskSavedData data, TaskSavedData.PlayerTaskState state,
                                         TaskDefinition definition, boolean grantRewards) {
        if (!state.markCompleted(definition.id())) {
            return;
        }
        TaskItemRequirement requirement = definition.submit();
        if (requirement != null) {
            state.setSubmitted(definition.id(), Math.max(state.getSubmitted(definition.id()), requirement.count()));
        }
        data.setDirty();
        if (grantRewards) {
            definition.reward().grant(player);
        }
        player.displayClientMessage(Component.translatable("message.modonomicon_tasks.completed", definition.displayTitle())
                .withStyle(ChatFormatting.GREEN), false);
        // Update the original Modonomicon unlock states first, then refresh our own task snapshot.
        BookUnlockStateManager.get().updateAndSyncFor(player);
        sendSnapshot(player, true);
        // A completed task may unlock another automatic task immediately.
        evaluatePlayer(player, false);
    }

    // ---------------------------------------------------------------------
    // Operator / API operations (add, remove, reset progress)
    // ---------------------------------------------------------------------

    /**
     * Marks a task as completed for the player, granting rewards if requested.
     *
     * @return true if the task changed from incomplete to complete
     */
    public static boolean complete(ServerPlayer player, ResourceLocation taskId, boolean grantRewards) {
        TaskDefinition definition = TaskCatalog.getFor(player.level()).get(taskId);
        if (definition == null) {
            return false;
        }
        TaskSavedData data = TaskSavedData.get(player.getServer());
        TaskSavedData.PlayerTaskState state = data.getPlayerState(player.getUUID());
        if (!state.markCompleted(taskId)) {
            return false;
        }
        TaskItemRequirement requirement = definition.submit();
        if (requirement != null) {
            state.setSubmitted(taskId, Math.max(state.getSubmitted(taskId), requirement.count()));
        }
        data.setDirty();
        if (grantRewards) {
            definition.reward().grant(player);
        }
        player.displayClientMessage(Component.translatable("message.modonomicon_tasks.completed", definition.displayTitle())
                .withStyle(ChatFormatting.GREEN), false);
        BookUnlockStateManager.get().updateAndSyncFor(player);
        sendSnapshot(player, true);
        evaluatePlayer(player, false);
        return true;
    }

    /**
     * Removes completion and submitted progress for a task.
     * Note: Modonomicon's own unlock state is monotonic, so pages/entries already unlocked stay unlocked.
     */
    public static boolean reset(ServerPlayer player, ResourceLocation taskId) {
        TaskDefinition definition = TaskCatalog.getFor(player.level()).get(taskId);
        if (definition == null) {
            return false;
        }
        TaskSavedData data = TaskSavedData.get(player.getServer());
        TaskSavedData.PlayerTaskState state = data.getPlayerState(player.getUUID());
        state.clear(taskId);
        data.setDirty();
        BookUnlockStateManager.get().updateAndSyncFor(player);
        sendSnapshot(player, true);
        return true;
    }

    /**
     * Sets the submitted item progress for a task (used by commands/API).
     * Handles completion and un-completion when crossing the required count.
     */
    public static boolean setProgress(ServerPlayer player, ResourceLocation taskId, int value, boolean grantRewards) {
        TaskDefinition definition = TaskCatalog.getFor(player.level()).get(taskId);
        if (definition == null || definition.submit() == null) {
            return false;
        }
        int required = definition.submit().count();
        int clamped = Mth.clamp(value, 0, required);
        TaskSavedData data = TaskSavedData.get(player.getServer());
        TaskSavedData.PlayerTaskState state = data.getPlayerState(player.getUUID());
        boolean wasCompleted = state.isCompleted(taskId);

        state.setSubmitted(taskId, clamped);
        if (clamped >= required) {
            data.setDirty();
            if (!wasCompleted) {
                complete(player, taskId, grantRewards);
            }
        } else {
            if (wasCompleted) {
                state.setCompleted(taskId, false);
            }
            data.setDirty();
            BookUnlockStateManager.get().updateAndSyncFor(player);
            sendSnapshot(player, true);
        }
        return true;
    }

    public static boolean addProgress(ServerPlayer player, ResourceLocation taskId, int delta, boolean grantRewards) {
        TaskDefinition definition = TaskCatalog.getFor(player.level()).get(taskId);
        if (definition == null || definition.submit() == null) {
            return false;
        }
        int current = getSubmitted(player, taskId);
        return setProgress(player, taskId, current + delta, grantRewards);
    }

    // ---------------------------------------------------------------------
    // Automatic condition evaluation
    // ---------------------------------------------------------------------

    public static void evaluatePlayer(ServerPlayer player, boolean forceSync) {
        if (player.getServer() == null) {
            return;
        }
        TaskSavedData data = TaskSavedData.get(player.getServer());
        TaskSavedData.PlayerTaskState state = data.getPlayerState(player.getUUID());
        boolean anyCompleted = false;

        for (TaskDefinition definition : TaskCatalog.getFor(player.level()).all()) {
            if (state.isCompleted(definition.id())) {
                continue;
            }
            if (definition.completionCondition() == null) {
                continue;
            }
            if (!isAvailable(definition, player)) {
                continue;
            }
            var page = definition.ownerPage();
            if (page == null || page.getBook() == null) {
                continue;
            }
            var context = BookConditionContext.of(page.getBook(), page);
            if (definition.completionCondition().test(context, player)) {
                if (state.markCompleted(definition.id())) {
                    TaskItemRequirement requirement = definition.submit();
                    if (requirement != null) {
                        state.setSubmitted(definition.id(), Math.max(state.getSubmitted(definition.id()), requirement.count()));
                    }
                    data.setDirty();
                    definition.reward().grant(player);
                    player.displayClientMessage(Component.translatable("message.modonomicon_tasks.completed", definition.displayTitle())
                            .withStyle(ChatFormatting.GREEN), false);
                    anyCompleted = true;
                }
            }
        }

        if (anyCompleted) {
            BookUnlockStateManager.get().updateAndSyncFor(player);
            sendSnapshot(player, true);
        } else {
            sendSnapshot(player, forceSync);
        }
    }

    public static void onServerTick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) {
            return;
        }
        boolean refreshScriptConditions = ScriptConditionRegistry.hasConditions();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            evaluatePlayer(player, false);
            if (refreshScriptConditions) {
                ScriptConditionRegistry.updateUnlockIfChanged(player);
            }
        }
    }

    // ---------------------------------------------------------------------
    // Snapshot syncing
    // ---------------------------------------------------------------------

    public static Map<ResourceLocation, TaskClientState> buildSnapshot(ServerPlayer player) {
        Map<ResourceLocation, TaskClientState> snapshot = new LinkedHashMap<>();
        if (player.getServer() == null) {
            return snapshot;
        }
        TaskSavedData.PlayerTaskState state = TaskSavedData.get(player.getServer()).getPlayerState(player.getUUID());
        for (TaskDefinition definition : TaskCatalog.getFor(player.level()).all()) {
            boolean completed = state.isCompleted(definition.id());
            boolean available = completed || isAvailable(definition, player);
            snapshot.put(definition.id(), new TaskClientState(available, completed, state.getSubmitted(definition.id())));
        }
        return snapshot;
    }

    public static void sendSnapshot(ServerPlayer player, boolean force) {
        if (player == null || player.getServer() == null || player.connection == null) {
            return;
        }
        Map<ResourceLocation, TaskClientState> snapshot = buildSnapshot(player);
        Map<ResourceLocation, TaskClientState> previous = LAST_SENT_SNAPSHOTS.get(player.getUUID());
        if (!force && snapshot.equals(previous)) {
            return;
        }
        LAST_SENT_SNAPSHOTS.put(player.getUUID(), snapshot);
        ModNetwork.sendToPlayer(player, new TaskStateSyncMessage(snapshot, player.hasPermissions(2)));
    }

    public static void clearPlayerCache(UUID playerId) {
        LAST_SENT_SNAPSHOTS.remove(playerId);
    }

    public static void clearAllCaches() {
        LAST_SENT_SNAPSHOTS.clear();
        TaskClientCache.clear();
    }

    private static void error(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args).withStyle(ChatFormatting.RED), true);
    }
}