package com.xuanfeiboss.modonomicon_tasks.script;

import com.klikli_dev.modonomicon.bookstate.BookUnlockStateManager;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.condition.ScriptConditionRegistry;
import com.xuanfeiboss.modonomicon_tasks.sidebar.SidebarDataRegistry;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Global KubeJS binding {@code ModonomiconTasks}. Available in server_scripts.
 *
 * <p>All methods are static so ProbeJS can dump them directly as the
 * {@code ModonomiconTasks} namespace for type hints and autocompletion.</p>
 */
public final class TaskApi {
    private TaskApi() {
    }

    // ---------------------------------------------------------------------
    // Task queries
    // ---------------------------------------------------------------------

    public static List<TaskView> getTasks() {
        TaskCatalog catalog = currentCatalog();
        List<TaskView> views = new ArrayList<>();
        for (TaskDefinition definition : catalog.all()) {
            views.add(TaskView.of(definition));
        }
        return views;
    }

    @Nullable
    public static TaskView getTask(String taskId) {
        ResourceLocation id = resolveId(taskId);
        TaskDefinition definition = currentCatalog().get(id);
        return definition == null ? null : TaskView.of(definition);
    }

    public static boolean hasTask(String taskId) {
        return currentCatalog().get(resolveId(taskId)) != null;
    }

    public static int getTaskCount() {
        return currentCatalog().size();
    }

    private static TaskCatalog currentCatalog() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return TaskCatalog.getFor(server.overworld());
        }
        return TaskCatalog.get();
    }

    // ---------------------------------------------------------------------
    // Task modification
    // ---------------------------------------------------------------------

    /**
     * Registers a modifier for a task. The callback receives a fluent {@link TaskEditor};
     * modifications are applied once books are built, survive book rebuilds and are cleanly
     * re-applied after /reload or KubeJS script reloads.
     *
     * @return true if the modifier was registered
     */
    public static boolean modifyTask(String taskId, Consumer<TaskEditor> modifier) {
        if (modifier == null) {
            return false;
        }
        return TaskScriptService.registerModifier(resolveId(taskId), modifier);
    }

    // ---------------------------------------------------------------------
    // Custom unlock conditions
    // ---------------------------------------------------------------------

    /**
     * Registers a simple KubeJS unlock condition: predicate(player) -> boolean.
     * Use the returned id in task unlock/auto-complete conditions, or in book JSON as
     * {@code {"type":"modonomicon_tasks:kjs","id":"yourpack:condition_id"}}.
     */
    public static boolean registerCondition(String conditionId, Predicate<ServerPlayer> predicate) {
        if (predicate == null) {
            return false;
        }
        boolean ok = ScriptConditionRegistry.registerSimple(resolveId(conditionId), predicate);
        if (ok) {
            TaskScriptService.onConditionRegistryChanged();
        }
        return ok;
    }

    /**
     * Registers an unlock condition with a tooltip and evaluation context:
     * predicate(player, context) -> boolean. Context exposes book/category/entry/page ids.
     */
    public static boolean registerCondition(String conditionId, String tooltip, BiPredicate<ServerPlayer, ConditionContext> predicate) {
        if (predicate == null) {
            return false;
        }
        boolean ok = ScriptConditionRegistry.register(resolveId(conditionId), tooltip, predicate);
        if (ok) {
            TaskScriptService.onConditionRegistryChanged();
        }
        return ok;
    }

    public static boolean unregisterCondition(String conditionId) {
        ResourceLocation id = resolveId(conditionId);
        boolean removed = ScriptConditionRegistry.unregister(id);
        if (removed) {
            TaskScriptService.onConditionRegistryChanged();
        }
        return removed;
    }

    public static boolean hasCondition(String conditionId) {
        return ScriptConditionRegistry.has(resolveId(conditionId));
    }

    public static List<String> getConditions() {
        List<String> ids = new ArrayList<>();
        for (ResourceLocation id : ScriptConditionRegistry.ids()) {
            ids.add(id.toString());
        }
        return ids;
    }

    // ---------------------------------------------------------------------
    // Custom live sidebar data (KubeJS)
    // ---------------------------------------------------------------------

    /**
     * Registers a live sidebar data provider evaluated on the server every 0.5 seconds for each
     * online player. The callback receives the player and may return a String, Number, Boolean,
     * Component or null (null / errors fall back to the sidebar entry's static value).
     *
     * <p>Use the provider id in a task page sidebar entry, either via data pack JSON
     * {@code {"type":"data","label":"金币","provider":"yourpack:coins","value":"0"}} or from KJS
     * with {@code PageEditor.addSidebarDynamicData("金币", "yourpack:coins", "0", "minecraft:gold_ingot")}.</p>
     *
     * @param providerId provider id; ids without a namespace use {@code modonomicon_tasks}
     * @return true if the provider was registered
     */
    public static boolean registerSidebarData(String providerId, Function<ServerPlayer, Object> provider) {
        if (provider == null) {
            return false;
        }
        boolean ok = SidebarDataRegistry.register(resolveId(providerId), provider::apply);
        if (ok) {
            SidebarDataRegistry.onProviderRegistryChanged();
        }
        return ok;
    }

    public static boolean unregisterSidebarData(String providerId) {
        boolean removed = SidebarDataRegistry.unregister(resolveId(providerId));
        if (removed) {
            SidebarDataRegistry.onProviderRegistryChanged();
        }
        return removed;
    }

    public static boolean hasSidebarData(String providerId) {
        return SidebarDataRegistry.has(resolveId(providerId));
    }

    public static List<String> getSidebarDataIds() {
        List<String> ids = new ArrayList<>();
        for (ResourceLocation id : SidebarDataRegistry.ids()) {
            ids.add(id.toString());
        }
        return ids;
    }

    // ---------------------------------------------------------------------
    // Player task operations
    // ---------------------------------------------------------------------

    public static boolean isCompleted(ServerPlayer player, String taskId) {
        if (player == null) {
            return false;
        }
        return TaskManager.isCompleted(player, resolveId(taskId));
    }

    public static int getProgress(ServerPlayer player, String taskId) {
        if (player == null) {
            return 0;
        }
        return TaskManager.getSubmitted(player, resolveId(taskId));
    }

    public static boolean isAvailable(ServerPlayer player, String taskId) {
        if (player == null) {
            return false;
        }
        TaskDefinition definition = TaskCatalog.getFor(player.level()).get(resolveId(taskId));
        return definition != null && TaskManager.isAvailable(definition, player);
    }

    public static boolean complete(ServerPlayer player, String taskId) {
        return complete(player, taskId, true);
    }

    public static boolean complete(ServerPlayer player, String taskId, boolean grantRewards) {
        if (player == null) {
            return false;
        }
        return TaskManager.complete(player, resolveId(taskId), grantRewards);
    }

    public static boolean reset(ServerPlayer player, String taskId) {
        if (player == null) {
            return false;
        }
        return TaskManager.reset(player, resolveId(taskId));
    }

    public static boolean setProgress(ServerPlayer player, String taskId, int value) {
        return setProgress(player, taskId, value, true);
    }

    public static boolean setProgress(ServerPlayer player, String taskId, int value, boolean grantRewards) {
        if (player == null) {
            return false;
        }
        return TaskManager.setProgress(player, resolveId(taskId), value, grantRewards);
    }

    public static boolean addProgress(ServerPlayer player, String taskId, int delta) {
        return addProgress(player, taskId, delta, true);
    }

    public static boolean addProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards) {
        if (player == null) {
            return false;
        }
        return TaskManager.addProgress(player, resolveId(taskId), delta, grantRewards);
    }

    public static boolean removeProgress(ServerPlayer player, String taskId, int delta) {
        return removeProgress(player, taskId, delta, true);
    }

    public static boolean removeProgress(ServerPlayer player, String taskId, int delta, boolean grantRewards) {
        if (player == null) {
            return false;
        }
        return TaskManager.addProgress(player, resolveId(taskId), -Math.max(0, delta), grantRewards);
    }

    /** Re-evaluates automatic task completion conditions for the player. */
    public static void evaluate(ServerPlayer player) {
        if (player == null) {
            return;
        }
        TaskManager.evaluatePlayer(player, true);
    }

    /** Re-evaluates auto tasks, unlock conditions and forces a task snapshot sync. */
    public static void refresh(ServerPlayer player) {
        if (player == null || player.getServer() == null) {
            return;
        }
        TaskManager.evaluatePlayer(player, false);
        if (BookDataManager.get().areBooksBuilt()) {
            BookUnlockStateManager.get().updateAndSyncFor(player);
        }
        TaskManager.sendSnapshot(player, true);
    }

    /** Re-evaluates script unlock conditions for every online player. */
    public static void refreshAll() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            refresh(player);
        }
    }

    private static ResourceLocation resolveId(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Task/condition id must not be empty");
        }
        return TaskIds.resolve(raw.trim(), null);
    }
}
