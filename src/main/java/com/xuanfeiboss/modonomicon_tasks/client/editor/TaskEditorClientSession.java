package com.xuanfeiboss.modonomicon_tasks.client.editor;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskPageData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Client-side editing session shared between the editor screens. Holds a deep-copied list of page overrides
 * as last loaded from or saved to the server.
 */
public final class TaskEditorClientSession {
    private static final TaskEditorClientSession INSTANCE = new TaskEditorClientSession();

    private final List<TaskPageData> overrides = new ArrayList<>();
    private String lastBookId = "";
    private String lastEntryId = "";
    private String selectedPageId = "";
    private boolean awaitingSave;
    private String lastServerError = "";

    private TaskEditorClientSession() {
    }

    public static TaskEditorClientSession get() {
        return INSTANCE;
    }

    public void load(List<TaskPageData> pages) {
        this.overrides.clear();
        if (pages != null) {
            for (TaskPageData page : pages) {
                if (page != null) {
                    this.overrides.add(page.copy());
                }
            }
        }
        this.awaitingSave = false;
        this.lastServerError = "";
    }

    public List<TaskPageData> overrides() {
        return this.overrides;
    }

    public List<TaskPageData> snapshot() {
        List<TaskPageData> copy = new ArrayList<>();
        for (TaskPageData page : this.overrides) {
            copy.add(page.copy());
        }
        return copy;
    }

    @Nullable
    public TaskPageData findOverride(String entryId, String editorId) {
        if (entryId == null || editorId == null) {
            return null;
        }
        for (TaskPageData page : this.overrides) {
            if (entryId.equals(page.entryId) && editorId.equals(page.editorId)) {
                return page;
            }
        }
        return null;
    }

    public boolean hasOverride(String entryId, String editorId) {
        return this.findOverride(entryId, editorId) != null;
    }

    public void putOverride(TaskPageData page) {
        if (page == null) {
            return;
        }
        TaskPageData copy = page.copy();
        copy.removed = false;
        this.removeOverride(copy.entryId, copy.editorId);
        this.overrides.add(copy);
    }

    private void removeOverride(String entryId, String editorId) {
        this.overrides.removeIf(page -> page.entryId.equals(entryId) && page.editorId.equals(editorId));
    }

    /**
     * Marks a page for deletion. Original pages become tombstones so they can still be restored before saving;
     * custom pages are simply marked removed and hidden from the editor.
     */
    public void deletePage(String entryId, String editorId, boolean custom, @Nullable TaskPageData currentDraft) {
        TaskPageData record = this.findOverride(entryId, editorId);
        if (record == null) {
            if (currentDraft == null) {
                return;
            }
            record = currentDraft.copy();
            record.entryId = entryId;
            record.editorId = editorId;
            record.custom = custom;
            this.overrides.add(record);
        }
        record.removed = true;
    }

    public void restorePage(String entryId, String editorId) {
        TaskPageData record = this.findOverride(entryId, editorId);
        if (record != null && !record.custom) {
            record.removed = false;
        }
    }

    public String generateEditorId(String entryId) {
        String base = "page_custom_" + System.currentTimeMillis() % 100000;
        String candidate = base;
        int suffix = 1;
        while (this.findOverride(entryId, candidate) != null) {
            candidate = base + "_" + suffix++;
        }
        return candidate;
    }

    public String getLastBookId() {
        return this.lastBookId;
    }

    public String getLastEntryId() {
        return this.lastEntryId;
    }

    public void setLastLocation(String bookId, String entryId) {
        this.lastBookId = bookId == null ? "" : bookId;
        this.lastEntryId = entryId == null ? "" : entryId;
    }

    public String getSelectedPageId() {
        return this.selectedPageId;
    }

    public void setSelectedPageId(String editorId) {
        this.selectedPageId = editorId == null ? "" : editorId;
    }

    public boolean isAwaitingSave() {
        return this.awaitingSave;
    }

    public void setAwaitingSave(boolean awaitingSave) {
        this.awaitingSave = awaitingSave;
    }

    public String getLastServerError() {
        return this.lastServerError;
    }

    public void setLastServerError(String lastServerError) {
        this.lastServerError = lastServerError == null ? "" : lastServerError;
    }

    // ---------------------------------------------------------------------
    // Live book index helpers (read directly from Modonomicon's built books)
    // ---------------------------------------------------------------------

    public static List<EntryRef> entries() {
        List<EntryRef> result = new ArrayList<>();
        List<Book> books = new ArrayList<>(BookDataManager.get().getBooks().values());
        books.sort(Comparator.comparing(book -> book.getId().toString()));
        for (Book book : books) {
            List<BookCategory> categories = new ArrayList<>(book.getCategories().values());
            categories.sort(Comparator.comparing(category -> category.getId().toString()));
            for (BookCategory category : categories) {
                List<BookEntry> entries = new ArrayList<>(category.getEntries().values());
                entries.sort(Comparator.comparing(entry -> entry.getId().toString()));
                for (BookEntry entry : entries) {
                    if (entry instanceof BookContentEntry contentEntry) {
                        result.add(new EntryRef(book, category, contentEntry));
                    }
                }
            }
        }
        return result;
    }

    @Nullable
    public static EntryRef findEntry(String bookId, String entryId) {
        ResourceLocation entryLocation = ResourceLocation.tryParse(entryId);
        for (EntryRef ref : entries()) {
            if (ref.entry.getId().equals(entryLocation)
                    && (bookId == null || bookId.isEmpty() || ref.book.getId().toString().equals(bookId))) {
                return ref;
            }
        }
        return null;
    }

    public static String entryName(EntryRef ref) {
        String name = ref.entry.getName();
        if (name == null || name.isBlank()) {
            return ref.entry.getId().getPath();
        }
        if (name.contains(".")) {
            return Component.translatable(name).getString();
        }
        return name;
    }

    public static String pageTitle(BookTaskPage page) {
        if (page == null) {
            return "";
        }
        String title = page.getTitle().getString();
        return title == null || title.isBlank() ? Component.translatable("editor.modonomicon_tasks.untitled_page").getString() : title;
    }

    public record EntryRef(Book book, BookCategory category, BookContentEntry entry) {
    }
}