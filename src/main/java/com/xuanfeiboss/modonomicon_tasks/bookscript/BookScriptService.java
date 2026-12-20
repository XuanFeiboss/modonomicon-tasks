package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorService;
import com.xuanfeiboss.modonomicon_tasks.script.TaskScriptService;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Runtime book scripting engine. KubeJS scripts queue structural/field actions through
 * {@link BookApi}; after Modonomicon's JSON data has loaded, the actions are replayed on the live
 * book model. All mutations are tracked so a script reload restores the original mod books first.
 */
public final class BookScriptService {
    private static final List<ScriptAction> ACTIONS = new ArrayList<>();
    private static final List<Runnable> UNDO = new ArrayList<>();
    private static boolean pending = true;
    private static boolean applying;
    private static boolean needsSync;
    private static MinecraftServer applyingServer;

    private BookScriptService() {
    }

    private record ScriptAction(String description, Consumer<MinecraftServer> action) {
    }

    // ---------------------------------------------------------------------
    // Registration & lifecycle (KubeJS hooks)
    // ---------------------------------------------------------------------

    public static synchronized void registerAction(String description, Consumer<MinecraftServer> action) {
        if (action == null) {
            return;
        }
        ACTIONS.add(new ScriptAction(description == null ? "book script action" : description, action));
        pending = true;
    }

    public static synchronized boolean hasActions() {
        return !ACTIONS.isEmpty();
    }

    public static synchronized boolean isPending() {
        return pending;
    }

    /** Called by the KubeJS plugin before server scripts are reloaded: restore the original books first. */
    public static synchronized void onScriptsReloadStart() {
        boolean restored = !UNDO.isEmpty();
        restoreAll();
        if (restored) {
            needsSync = true;
        }
        ACTIONS.clear();
        pending = true;
    }

    /** Called by the KubeJS plugin after server scripts were loaded. */
    public static synchronized void onScriptsReloadEnd() {
        pending = true;
    }

    /**
     * Called when Modonomicon reloads book JSON (datapack reload). The live book objects are replaced,
     * so the script actions must be replayed against the fresh books.
     */
    public static void onBooksReloaded() {
        synchronized (BookScriptService.class) {
            pending = true;
        }
    }

    /** Called every server tick; flushes pending script actions as soon as Modonomicon books are ready. */
    public static void onServerTick(MinecraftServer server) {
        if (!isPending() || server == null) {
            return;
        }
        BookDataManager manager = BookDataManager.get();
        if (!manager.isLoaded()) {
            return;
        }
        if (!manager.areBooksBuilt()) {
            TaskEditorService.applyOverridesIfNeeded(server);
            if (!manager.tryBuildBooks(server.overworld()) && !manager.areBooksBuilt()) {
                return;
            }
        }
        if (applyActionsIfPending(server)) {
            TaskScriptService.markPendingSync();
        }
    }

    // ---------------------------------------------------------------------
    // Apply / restore
    // ---------------------------------------------------------------------

    public static synchronized boolean applyActionsIfPending(MinecraftServer server) {
        if (!pending || server == null) {
            return false;
        }
        BookDataManager manager = BookDataManager.get();
        if (!manager.isLoaded() || !manager.areBooksBuilt()) {
            return false;
        }

        applying = true;
        applyingServer = server;
        try {
            boolean changed = needsSync || !UNDO.isEmpty();
            restoreAll();
            needsSync = false;
            for (ScriptAction action : ACTIONS) {
                try {
                    action.action().accept(server);
                    changed = true;
                } catch (Throwable t) {
                    ModonomiconTasks.LOG.error("KJS book action failed: {}", action.description(), t);
                }
            }
            if (changed) {
                manager.buildBooks(server.overworld());
                TaskCatalog.invalidate();
                // Runtime script-defined books are not present in the client's initial datapack load.
                // Re-send the rebuilt book data to online players (no-op for integrated-server memory connections).
                for (var player : server.getPlayerList().getPlayers()) {
                    manager.onDatapackSync(player);
                }
            }
            pending = false;
            return changed;
        } finally {
            applying = false;
            applyingServer = null;
        }
    }

    private static void restoreAll() {
        if (UNDO.isEmpty()) {
            return;
        }
        for (int i = UNDO.size() - 1; i >= 0; i--) {
            try {
                UNDO.get(i).run();
            } catch (Throwable t) {
                ModonomiconTasks.LOG.warn("Failed to restore a KJS book modification", t);
            }
        }
        UNDO.clear();
    }

    // ---------------------------------------------------------------------
    // Helpers used by the script editors
    // ---------------------------------------------------------------------

    static void pushUndo(Runnable undo) {
        if (undo != null) {
            UNDO.add(undo);
        }
    }

    static void markChanged() {
        pending = true;
    }

    static boolean isApplying() {
        return applying;
    }

    static HolderLookup.Provider provider() {
        if (applyingServer == null) {
            throw new IllegalStateException("Book script actions can only be evaluated while the server applies KubeJS scripts");
        }
        return applyingServer.registryAccess();
    }

    /** Reflectively sets a field while recording an automatic undo entry. */
    static void setProperty(Object target, String field, Object value) {
        Object old = Reflect.get(target, field);
        if (Objects.equals(old, value)) {
            return;
        }
        pushUndo(() -> Reflect.set(target, field, old));
        Reflect.set(target, field, value);
        markChanged();
    }

    /** Replaces a mutable list/map content by snapshotting it first, so rollback restores the original entries. */
    static <T> List<T> snapshotList(List<T> list) {
        return new ArrayList<>(list);
    }

    static <T> void restoreList(List<T> target, List<T> snapshot) {
        target.clear();
        target.addAll(snapshot);
    }
}
