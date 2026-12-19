package com.xuanfeiboss.modonomicon_tasks.client.editor;

import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorJson;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskPageData;
import com.xuanfeiboss.modonomicon_tasks.network.TaskEditorOpenMessage;
import com.xuanfeiboss.modonomicon_tasks.network.TaskEditorResultMessage;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Client-side entry point for editor network payloads. Kept in the client package so the payload classes
 * themselves stay safe to load on a dedicated server.
 */
public final class EditorClientPacketHandler {
    private EditorClientPacketHandler() {
    }

    public static void handleOpen(TaskEditorOpenMessage message) {
        List<TaskPageData> pages;
        try {
            pages = TaskEditorJson.parse(message.overridesJson());
        } catch (Exception e) {
            ModonomiconTasks.LOG.error("Failed to parse editor data received from server", e);
            pages = List.of();
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            BookDataManager manager = BookDataManager.get();
            if (!manager.areBooksBuilt() && !manager.getBooks().isEmpty()) {
                manager.registries(minecraft.level.registryAccess());
                manager.tryBuildBooks(minecraft.level);
                manager.prerenderMarkdown(minecraft.level.registryAccess());
            }
        }
        TaskEditorClientSession.get().load(pages);
        minecraft.setScreen(new TaskEditorBrowserScreen());
    }

    public static void handleRefresh() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        BookDataManager manager = BookDataManager.get();
        if (manager.getBooks().isEmpty()) {
            return;
        }
        manager.registries(minecraft.level.registryAccess());
        if (!manager.areBooksBuilt()) {
            manager.tryBuildBooks(minecraft.level);
        } else {
            manager.buildBooks(minecraft.level);
        }
        manager.prerenderMarkdown(minecraft.level.registryAccess());
        TaskCatalog.invalidate();
    }

    public static void handleResult(TaskEditorResultMessage message) {
        TaskEditorClientSession session = TaskEditorClientSession.get();
        session.setAwaitingSave(false);
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (!message.success()) {
            String errorText = message.message() == null ? "" : message.message().getString();
            session.setLastServerError(errorText);
            if (minecraft.screen instanceof TaskEditorBrowserScreen browser) {
                browser.onServerResponse(false, message.message());
            } else if (player != null) {
                player.displayClientMessage(message.message(), false);
            }
            return;
        }

        if (player != null && message.message() != null) {
            player.displayClientMessage(message.message(), false);
        }
        ResourceLocation bookId = ResourceLocation.tryParse(message.bookId());
        ResourceLocation categoryId = ResourceLocation.tryParse(message.categoryId());
        ResourceLocation entryId = ResourceLocation.tryParse(message.entryId());
        if (minecraft.screen instanceof TaskEditorBrowserScreen browser) {
            browser.onServerResponse(true, message.message());
        }
        if (bookId != null && entryId != null) {
            minecraft.setScreen(null);
            BookGuiManager.get().openEntry(bookId, categoryId, entryId, message.pageNumber());
        } else if (minecraft.screen instanceof TaskEditorBrowserScreen) {
            minecraft.setScreen(null);
        }
    }

    @Nullable
    public static ResourceLocation parseOrNull(String raw) {
        return raw == null || raw.isBlank() ? null : ResourceLocation.tryParse(raw);
    }
}