package com.xuanfeiboss.modonomicon_tasks.client;

import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.xuanfeiboss.modonomicon_tasks.network.TaskStateSyncMessage;
import com.xuanfeiboss.modonomicon_tasks.task.TaskClientCache;
import net.minecraft.client.Minecraft;

/**
 * Handles task snapshots on the client. When the snapshot changes while a book entry is open,
 * the entry screen is reopened through Modonomicon's public API so pages unlocked by the new
 * task completion become immediately available in the original book UI.
 */
public final class TaskClientPacketHandler {
    private TaskClientPacketHandler() {
    }

    public static void handle(TaskStateSyncMessage message) {
        boolean changed = TaskClientCache.update(message.states(), message.canEdit());
        if (!changed) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof BookEntryScreen entryScreen) {
            var book = entryScreen.getBook();
            var entry = entryScreen.getEntry();
            if (book == null || entry == null || entry.getCategory() == null) {
                return;
            }
            int pageNumber = Math.max(0, entryScreen.getCurrentPageNumber());
            var bookId = book.getId();
            var categoryId = entry.getCategory().getId();
            var entryId = entry.getId();
            BookGuiManager.get().openEntry(bookId, categoryId, entryId, pageNumber);
        }
    }

    public static void sendRefreshRequest() {
        ModNetworkClient.requestTaskState();
    }
}