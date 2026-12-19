package com.xuanfeiboss.modonomicon_tasks.task;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.bookscript.BookScriptService;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorService;
import com.xuanfeiboss.modonomicon_tasks.script.TaskScriptService;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Index of all task definitions declared in the currently loaded Modonomicon books.
 * Rebuilt lazily; invalidated whenever books are (re)built or synced.
 */
public final class TaskCatalog {
    private static volatile TaskCatalog cached;

    private final Map<ResourceLocation, TaskDefinition> byId;
    private final java.util.List<TaskDefinition> all;

    private TaskCatalog(Map<ResourceLocation, TaskDefinition> byId) {
        this.byId = Collections.unmodifiableMap(byId);
        this.all = java.util.List.copyOf(byId.values());
    }

    /**
     * Ensures the Modonomicon book tree is built on the logical server before tasks are looked up.
     * Modonomicon normally builds books lazily when the first player joins; commands and tick scans
     * may query tasks earlier (e.g. on a freshly started dedicated server), so we trigger that build here.
     */
    public static void ensureBooksBuilt(@Nullable Level level) {
        if (level == null || level.isClientSide()) {
            return;
        }
        BookDataManager manager = BookDataManager.get();
        if (!manager.isLoaded()) {
            return;
        }
        if (manager.areBooksBuilt()) {
            if (level instanceof ServerLevel serverLevel && TaskEditorService.needsApply(serverLevel.getServer())) {
                TaskEditorService.applyOverridesToBooks(serverLevel.getServer());
                manager.buildBooks(level);
                BookScriptService.applyActionsIfPending(serverLevel.getServer());
                TaskScriptService.applyModifiers();
                invalidate();
            }
            return;
        }
        try {
            if (level instanceof ServerLevel serverLevel) {
                TaskEditorService.applyOverridesIfNeeded(serverLevel.getServer());
            }
            if (manager.tryBuildBooks(level)) {
                if (level instanceof ServerLevel serverLevel) {
                    BookScriptService.applyActionsIfPending(serverLevel.getServer());
                }
                TaskScriptService.applyModifiers();
                invalidate();
            }
        } catch (Exception e) {
            ModonomiconTasks.LOG.error("Failed to build Modonomicon books while indexing tasks", e);
        }
    }

    public static TaskCatalog getFor(@Nullable Level level) {
        ensureBooksBuilt(level);
        return get();
    }

    public static TaskCatalog get() {
        TaskCatalog local = cached;
        if (local == null) {
            local = rebuild();
            cached = local;
        }
        return local;
    }

    public static void invalidate() {
        cached = null;
    }

    private static TaskCatalog rebuild() {
        // Script modifiers must be reflected before indexing tasks (also covers pages rebuilt by the editor).
        TaskScriptService.applyModifiers();
        Map<ResourceLocation, TaskDefinition> map = new LinkedHashMap<>();
        Map<ResourceLocation, Book> books = BookDataManager.get().getBooks();
        if (books != null) {
            for (Book book : books.values()) {
                for (BookEntry entry : book.getEntries().values()) {
                    for (BookPage page : entry.getPages()) {
                        if (page instanceof BookTaskPage taskPage) {
                            for (TaskDefinition definition : taskPage.getTasks()) {
                                TaskDefinition previous = map.putIfAbsent(definition.id(), definition);
                                if (previous != null) {
                                    ModonomiconTasks.LOG.error("Duplicate task id '{}' in entry '{}'; keeping the first definition.",
                                            definition.id(), entry.getId());
                                }
                            }
                        }
                    }
                }
            }
        }
        return new TaskCatalog(map);
    }

    @Nullable
    public TaskDefinition get(ResourceLocation id) {
        return this.byId.get(id);
    }

    public Collection<TaskDefinition> all() {
        return this.all;
    }

    public int size() {
        return this.all.size();
    }
}