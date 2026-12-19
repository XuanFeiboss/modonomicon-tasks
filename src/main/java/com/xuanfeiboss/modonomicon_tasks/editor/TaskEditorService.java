package com.xuanfeiboss.modonomicon_tasks.editor;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.bookstate.BookUnlockStateManager;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.klikli_dev.modonomicon.networking.SyncBookDataMessage;
import com.klikli_dev.modonomicon.platform.Services;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.network.ModNetwork;
import com.xuanfeiboss.modonomicon_tasks.network.SaveEditorMessage;
import com.xuanfeiboss.modonomicon_tasks.network.TaskEditorClientRefreshMessage;
import com.xuanfeiboss.modonomicon_tasks.network.TaskEditorOpenMessage;
import com.xuanfeiboss.modonomicon_tasks.network.TaskEditorResultMessage;
import com.xuanfeiboss.modonomicon_tasks.script.TaskScriptService;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Server-side handler for the in-game visual task page editor:
 * validates and persists overrides, applies them to Modonomicon's live book model and syncs players.
 */
public final class TaskEditorService {
    /** Book instances to which the current override list has already been applied. */
    private static final Set<Book> APPLIED_BOOKS = Collections.newSetFromMap(new WeakHashMap<>());

    private TaskEditorService() {
    }

    // ---------------------------------------------------------------------
    // Opening the editor
    // ---------------------------------------------------------------------

    public static void sendEditorData(ServerPlayer player) {
        if (player == null || player.getServer() == null) {
            return;
        }
        if (!player.hasPermissions(2)) {
            ModNetwork.sendToPlayer(player, new TaskEditorResultMessage(false,
                    Component.translatable("editor.modonomicon_tasks.error.no_permission"), "", "", "", 0));
            return;
        }
        List<TaskPageData> overrides = TaskEditorSavedData.get(player.getServer()).overrides();
        ModNetwork.sendToPlayer(player, new TaskEditorOpenMessage(TaskEditorJson.toJson(overrides)));
    }

    public static void handleOpenRequest(ServerPlayer player) {
        sendEditorData(player);
    }

    // ---------------------------------------------------------------------
    // Applying overrides to Modonomicon books
    // ---------------------------------------------------------------------

    public static boolean needsApply(MinecraftServer server) {
        if (TaskEditorSavedData.get(server).isEmpty()) {
            return false;
        }
        for (Book book : BookDataManager.get().getBooks().values()) {
            if (!APPLIED_BOOKS.contains(book)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Applies persisted overrides to the raw in-memory Modonomicon books. Must run before
     * {@link BookDataManager#tryBuildBooks} or be followed by {@link BookDataManager#buildBooks}.
     */
    public static void applyOverridesToBooks(MinecraftServer server) {
        List<TaskPageData> overrides = TaskEditorSavedData.get(server).overrides();
        HolderLookup.Provider provider = server.registryAccess();

        // Group overrides by entry, keeping list order for custom page appends.
        Map<String, List<TaskPageData>> byEntry = new java.util.LinkedHashMap<>();
        for (TaskPageData page : overrides) {
            byEntry.computeIfAbsent(page.entryId, k -> new ArrayList<>()).add(page);
        }

        Map<ResourceLocation, Book> books = BookDataManager.get().getBooks();
        for (Book book : books.values()) {
            for (BookCategory category : book.getCategories().values()) {
                for (BookEntry rawEntry : category.getEntries().values()) {
                    if (!(rawEntry instanceof BookContentEntry entry)) {
                        continue;
                    }
                    List<BookPage> pages = entry.getPages();
                    // Custom pages are always rebuilt from the override list (also cleans up ones whose override was deleted).
                    pages.removeIf(page -> page instanceof BookTaskPage taskPage && taskPage.isCustom());

                    List<TaskPageData> entryOverrides = byEntry.get(entry.getId().toString());
                    if (entryOverrides == null || entryOverrides.isEmpty()) {
                        continue;
                    }

                    // Assign stable ids to raw task pages before any removal changes their positions.
                    for (int i = 0; i < pages.size(); i++) {
                        if (pages.get(i) instanceof BookTaskPage taskPage) {
                            taskPage.ensureEditorId(i);
                        }
                    }

                    // 1) Tombstones.
                    for (TaskPageData record : entryOverrides) {
                        if (record.removed) {
                            pages.removeIf(page -> page instanceof BookTaskPage taskPage
                                    && record.editorId.equals(taskPage.effectiveEditorId(0)));
                        }
                    }

                    // 2) Edited (or restored) original pages, in place when the original is still present.
                    for (TaskPageData record : entryOverrides) {
                        if (record.removed || record.custom) {
                            continue;
                        }
                        boolean replaced = false;
                        for (int i = 0; i < pages.size(); i++) {
                            if (pages.get(i) instanceof BookTaskPage taskPage
                                    && record.editorId.equals(taskPage.effectiveEditorId(0))) {
                                try {
                                    pages.set(i, record.build(provider));
                                    replaced = true;
                                } catch (Exception e) {
                                    ModonomiconTasks.LOG.error("Failed to apply edited task page '{}' in entry '{}'",
                                            record.editorId, entry.getId(), e);
                                }
                                break;
                            }
                        }
                        if (!replaced) {
                            // The original was tombstoned in this server session; restore it from the override snapshot.
                            try {
                                pages.add(record.build(provider));
                            } catch (Exception e) {
                                ModonomiconTasks.LOG.error("Failed to restore original task page '{}' in entry '{}'",
                                        record.editorId, entry.getId(), e);
                            }
                        }
                    }

                    // 3) Newly added pages appended at the end of the entry.
                    for (TaskPageData record : entryOverrides) {
                        if (record.removed || !record.custom) {
                            continue;
                        }
                        try {
                            pages.add(record.build(provider));
                        } catch (Exception e) {
                            ModonomiconTasks.LOG.error("Failed to add custom task page '{}' to entry '{}'",
                                    record.editorId, entry.getId(), e);
                        }
                    }
                }
            }
        }

        APPLIED_BOOKS.addAll(books.values());
    }

    public static boolean applyOverridesIfNeeded(MinecraftServer server) {
        if (needsApply(server)) {
            applyOverridesToBooks(server);
            return true;
        }
        return false;
    }

    /**
     * Called on the tick after a datapack sync (e.g. login or /reload) to rebuild books with overrides
     * and re-sync players, since Modonomicon's own sync builds raw JSON books without our overrides.
     */
    public static void handleDatapackSync(MinecraftServer server) {
        TaskCatalog.invalidate();
        if (TaskEditorSavedData.get(server).isEmpty()) {
            return;
        }
        boolean applied = applyOverridesIfNeeded(server);
        if (applied && BookDataManager.get().areBooksBuilt()) {
            // Rebuild because Modonomicon may have built raw books before our overrides were applied.
            BookDataManager.get().buildBooks(server.overworld());
            TaskScriptService.applyModifiers();
            TaskCatalog.invalidate();
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                syncBookToPlayer(player);
                TaskManager.clearPlayerCache(player.getUUID());
                BookUnlockStateManager.get().updateAndSyncFor(player);
                TaskManager.sendSnapshot(player, true);
            }
        }
    }

    // ---------------------------------------------------------------------
    // Saving overrides
    // ---------------------------------------------------------------------

    public static void saveOverrides(ServerPlayer player, SaveEditorMessage message) {
        if (player == null || player.getServer() == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (!player.hasPermissions(2)) {
            ModNetwork.sendToPlayer(player, new TaskEditorResultMessage(false,
                    Component.translatable("editor.modonomicon_tasks.error.no_permission"), "", "", "", 0));
            return;
        }

        List<TaskPageData> overrides;
        try {
            overrides = TaskEditorJson.parse(message.overridesJson());
        } catch (Exception e) {
            ModNetwork.sendToPlayer(player, new TaskEditorResultMessage(false,
                    Component.translatable("editor.modonomicon_tasks.error.invalid_data"), "", "", "", 0));
            return;
        }

        Component validationError = validateOverrides(server, overrides);
        if (validationError != null) {
            ModNetwork.sendToPlayer(player, new TaskEditorResultMessage(false, validationError, "", "", "", 0));
            return;
        }

        overrides.removeIf(page -> page.custom && page.removed);
        TaskEditorSavedData.get(server).replaceOverrides(overrides);
        APPLIED_BOOKS.clear();
        applyOverridesToBooks(server);
        BookDataManager.get().buildBooks(server.overworld());
        TaskScriptService.applyModifiers();
        TaskCatalog.invalidate();

        for (ServerPlayer target : server.getPlayerList().getPlayers()) {
            syncBookToPlayer(target);
            TaskManager.clearPlayerCache(target.getUUID());
            BookUnlockStateManager.get().updateAndSyncFor(target);
            TaskManager.sendSnapshot(target, true);
        }

        String focusEntry = message.focusEntryId();
        if (focusEntry == null || focusEntry.isBlank()) {
            for (TaskPageData page : overrides) {
                if (!page.removed) {
                    focusEntry = page.entryId;
                    break;
                }
            }
        }
        EntryLocation location = focusEntry == null ? null : findLocation(BookDataManager.get().getBooks(), focusEntry);
        String bookId = location == null ? "" : location.book.getId().toString();
        String categoryId = location == null || location.entry.getCategory() == null ? "" : location.entry.getCategory().getId().toString();
        String entryId = location == null ? "" : location.entry.getId().toString();
        ModNetwork.sendToPlayer(player, new TaskEditorResultMessage(true,
                Component.translatable("editor.modonomicon_tasks.saved"), bookId, categoryId, entryId, 0));
    }

    @Nullable
    private static Component validateOverrides(MinecraftServer server, List<TaskPageData> overrides) {
        Map<ResourceLocation, Book> books = BookDataManager.get().getBooks();
        HolderLookup.Provider provider = server.registryAccess();
        Set<String> pageKeys = new HashSet<>();

        for (TaskPageData page : overrides) {
            String key = page.entryId + "|" + page.editorId;
            if (!pageKeys.add(key)) {
                return Component.translatable("editor.modonomicon_tasks.error.duplicate_page_id", page.editorId);
            }
            Component error = page.validate();
            if (error != null) {
                return error;
            }
            if (page.removed) {
                continue;
            }
            EntryLocation location = findLocation(books, page.entryId);
            if (location == null) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_entry", page.entryId);
            }
            if (!page.custom && !hasTaskPage(location.entry, page.editorId)
                    && !hasStoredOriginalPage(server, page.entryId, page.editorId)) {
                return Component.translatable("editor.modonomicon_tasks.error.page_not_found", page.editorId);
            }
            try {
                page.build(provider);
            } catch (Exception e) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_page_data", String.valueOf(e.getMessage()));
            }
        }
        return null;
    }

    private static boolean hasStoredOriginalPage(MinecraftServer server, String entryId, String editorId) {
        for (TaskPageData stored : TaskEditorSavedData.get(server).overrides()) {
            if (!stored.custom && entryId.equals(stored.entryId) && editorId.equals(stored.editorId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTaskPage(BookContentEntry entry, String editorId) {
        List<BookPage> pages = entry.getPages();
        for (int i = 0; i < pages.size(); i++) {
            if (pages.get(i) instanceof BookTaskPage taskPage && editorId.equals(taskPage.effectiveEditorId(i))) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------------
    // Syncing
    // ---------------------------------------------------------------------

    public static void syncBookToPlayer(ServerPlayer player) {
        if (player.connection == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        boolean memoryConnection = server != null && server.isSingleplayerOwner(player.getGameProfile());
        if (!memoryConnection) {
            // Same sync payload Modonomicon uses for datapack sync; our refresh packet rebuilds/prerenders it client-side.
            Services.NETWORK.sendToSplit(player, new SyncBookDataMessage(BookDataManager.get().getBooks()));
        }
        // In single-player client and integrated server share book data; the refresh still rebuilds/prerenders markdown.
        ModNetwork.sendToPlayer(player, TaskEditorClientRefreshMessage.INSTANCE);
    }

    private record EntryLocation(Book book, BookContentEntry entry) {
    }

    @Nullable
    private static EntryLocation findLocation(Map<ResourceLocation, Book> books, String entryIdRaw) {
        ResourceLocation entryId = ResourceLocation.tryParse(entryIdRaw);
        if (entryId == null) {
            return null;
        }
        for (Book book : books.values()) {
            for (BookCategory category : book.getCategories().values()) {
                BookEntry entry = category.getEntries().get(entryId);
                if (entry instanceof BookContentEntry contentEntry) {
                    return new EntryLocation(book, contentEntry);
                }
            }
        }
        return null;
    }
}