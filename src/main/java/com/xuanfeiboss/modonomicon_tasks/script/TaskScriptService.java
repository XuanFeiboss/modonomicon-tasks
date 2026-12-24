package com.xuanfeiboss.modonomicon_tasks.script;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.bookstate.BookUnlockStateManager;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.bookscript.BookScriptService;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.condition.ScriptConditionRegistry;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorService;
import com.xuanfeiboss.modonomicon_tasks.sidebar.SidebarDataRegistry;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Server-side lifecycle for KubeJS task modifications. Keeps the original task definitions so
 * /reload or script reloads can restore and re-apply modifiers cleanly without stacking changes.
 */
public final class TaskScriptService {
    private record ActiveModification(BookTaskPage page, int index, TaskDefinition original, TaskDefinition modified) {
    }

    private record TaskLocation(BookTaskPage page, int index) {
    }

    private static final Map<ResourceLocation, List<Consumer<TaskEditor>>> MODIFIERS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, ActiveModification> ACTIVE = new LinkedHashMap<>();
    private static final Set<ResourceLocation> WARNED_MISSING = new LinkedHashSet<>();
    private static boolean pendingSync;

    private TaskScriptService() {
    }

    // ---------------------------------------------------------------------
    // Registration & KubeJS lifecycle
    // ---------------------------------------------------------------------

    public static synchronized boolean registerModifier(ResourceLocation taskId, Consumer<TaskEditor> modifier) {
        if (taskId == null || modifier == null) {
            return false;
        }
        MODIFIERS.computeIfAbsent(taskId, key -> new ArrayList<>()).add(modifier);
        WARNED_MISSING.remove(taskId);
        pendingSync = true;
        scheduleApplyIfReady();
        return true;
    }

    public static synchronized boolean hasModifiers() {
        return !MODIFIERS.isEmpty();
    }

    public static synchronized void onScriptsReloadStart() {
        restoreActiveModifications();
        MODIFIERS.clear();
        WARNED_MISSING.clear();
        ScriptConditionRegistry.clear();
        SidebarDataRegistry.clear();
        TaskCatalog.invalidate();
        pendingSync = true;
    }

    public static void onScriptsReloadEnd() {
        synchronized (TaskScriptService.class) {
            pendingSync = true;
        }
        scheduleApplyIfReady();
    }

    public static void onConditionRegistryChanged() {
        synchronized (TaskScriptService.class) {
            pendingSync = true;
        }
        scheduleApplyIfReady();
    }

    /** Marks a sync as pending without changing task modifiers (e.g. after KJS book structure edits). */
    public static synchronized void markPendingSync() {
        pendingSync = true;
    }

    private static void scheduleApplyIfReady() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && BookDataManager.get().areBooksBuilt()) {
            server.execute(() -> applyAndSync(server));
        }
    }

    /**
     * Called on the server tick to flush script changes once books become available (e.g. after
     * the initial server script load before the first player joins).
     */
    public static void onServerTick(MinecraftServer server) {
        if (!isPending()) {
            return;
        }
        if (!BookDataManager.get().isLoaded()) {
            return;
        }
        if (!BookDataManager.get().areBooksBuilt()) {
            TaskCatalog.ensureBooksBuilt(server.overworld());
            if (!BookDataManager.get().areBooksBuilt()) {
                return;
            }
        }
        applyAndSync(server);
    }

    private static synchronized boolean isPending() {
        return pendingSync;
    }

    public static void applyAndSync(MinecraftServer server) {
        if (server == null || !BookDataManager.get().areBooksBuilt()) {
            return;
        }
        boolean bookChanged = BookScriptService.applyActionsIfPending(server);
        TaskCatalog.invalidate();
        boolean changed = applyModifiers() || bookChanged;
        TaskCatalog.invalidate();
        synchronized (TaskScriptService.class) {
            pendingSync = false;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (changed) {
                TaskEditorService.syncBookToPlayer(player);
            }
            TaskManager.clearPlayerCache(player.getUUID());
            BookUnlockStateManager.get().updateAndSyncFor(player);
            TaskManager.sendSnapshot(player, true);
        }
    }

    // ---------------------------------------------------------------------
    // Applying / restoring modifiers on live book pages
    // ---------------------------------------------------------------------

    /**
     * Applies all registered modifiers to the currently built books. Safe to call repeatedly:
     * already-applied definitions are skipped, and rebuilt pages receive a fresh application.
     *
     * @return true if any task definition was replaced or restored
     */
    public static synchronized boolean applyModifiers() {
        if (MODIFIERS.isEmpty() && ACTIVE.isEmpty()) {
            return false;
        }
        Map<ResourceLocation, TaskLocation> locations = collectLocations();
        boolean changed = false;

        if (!MODIFIERS.isEmpty()) {
            for (Map.Entry<ResourceLocation, List<Consumer<TaskEditor>>> entry : MODIFIERS.entrySet()) {
                ResourceLocation taskId = entry.getKey();
                TaskLocation location = locations.get(taskId);
                if (location == null) {
                    if (WARNED_MISSING.add(taskId)) {
                        ModonomiconTasks.LOG.warn("KJS task modifier target '{}' was not found in loaded Modonomicon books", taskId);
                    }
                    ACTIVE.remove(taskId);
                    continue;
                }
                BookTaskPage page = location.page;
                int index = location.index;
                TaskDefinition current = page.getTasks().get(index);
                ActiveModification active = ACTIVE.get(taskId);
                if (active != null && active.page == page && active.index == index && active.modified == current) {
                    continue;
                }

                TaskDefinition baseline = current;
                if (active != null && active.page == page && active.index == index) {
                    if (current == active.modified || current == active.original) {
                        baseline = active.original;
                    }
                }

                TaskEditor editor = new TaskEditor(baseline);
                for (Consumer<TaskEditor> modifier : entry.getValue()) {
                    try {
                        modifier.accept(editor);
                    } catch (Throwable t) {
                        ModonomiconTasks.LOG.error("Error while running KJS task modifier for '{}'", taskId, t);
                    }
                }

                if (!editor.isDirty()) {
                    if (active != null && active.page == page && active.index == index && current == active.modified) {
                        page.replaceTask(index, active.original);
                        changed = true;
                    }
                    ACTIVE.remove(taskId);
                    continue;
                }

                TaskDefinition modified = editor.build();
                page.replaceTask(index, modified);
                ACTIVE.put(taskId, new ActiveModification(page, index, baseline, modified));
                changed = true;
            }
        }

        if (changed) {
            pendingSync = true;
        }
        return changed;
    }

    private static Map<ResourceLocation, TaskLocation> collectLocations() {
        Map<ResourceLocation, TaskLocation> locations = new LinkedHashMap<>();
        Map<ResourceLocation, Book> books = BookDataManager.get().getBooks();
        if (books == null) {
            return locations;
        }
        for (Book book : books.values()) {
            for (var category : book.getCategories().values()) {
                for (BookEntry entry : category.getEntries().values()) {
                    if (!(entry instanceof BookContentEntry contentEntry)) {
                        continue;
                    }
                    for (BookPage page : contentEntry.getPages()) {
                        if (page instanceof BookTaskPage taskPage) {
                            List<TaskDefinition> tasks = taskPage.getTasks();
                            for (int i = 0; i < tasks.size(); i++) {
                                locations.putIfAbsent(tasks.get(i).id(), new TaskLocation(taskPage, i));
                            }
                        }
                    }
                }
            }
        }
        return locations;
    }

    private static void restoreActiveModifications() {
        for (ActiveModification active : ACTIVE.values()) {
            try {
                List<TaskDefinition> tasks = active.page.getTasks();
                if (active.index >= 0 && active.index < tasks.size() && tasks.get(active.index) == active.modified) {
                    active.page.replaceTask(active.index, active.original);
                }
            } catch (Exception e) {
                ModonomiconTasks.LOG.warn("Failed to restore script-modified task definition", e);
            }
        }
        if (!ACTIVE.isEmpty()) {
            pendingSync = true;
        }
        ACTIVE.clear();
    }

    @Nullable
    public static String activeTargetsDebug() {
        synchronized (TaskScriptService.class) {
            return ACTIVE.isEmpty() ? null : ACTIVE.keySet().toString();
        }
    }
}
