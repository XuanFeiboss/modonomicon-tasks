package com.xuanfeiboss.modonomicon_tasks.client;

import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Remembers the selected task per book page across screen refreshes.
 * Modonomicon rebuilds the entry screen when our task snapshot arrives, so keeping this in a
 * small client-side map prevents the selection from jumping back after every completion.
 */
final class TaskUiMemory {
    private TaskUiMemory() {
    }

    private static final Map<String, Memory> MEMORIES = new HashMap<>();

    private static String key(BookTaskPage page) {
        String bookId = page.getBook() != null ? page.getBook().getId().toString() : "?";
        String entryId = page.getParentEntry() != null ? page.getParentEntry().getId().toString() : "?";
        return bookId + "|" + entryId + "|" + page.getPageNumber();
    }

    public static Memory get(BookTaskPage page) {
        return MEMORIES.computeIfAbsent(key(page), k -> new Memory());
    }

    public static void clear() {
        MEMORIES.clear();
    }

    public static final class Memory {
        @Nullable
        public ResourceLocation selectedTaskId;
        public boolean selectedWasCompleted;
    }
}