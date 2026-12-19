package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.book.page.BookPage;

import java.util.ArrayList;
import java.util.List;

/** Read-only snapshot of a book entry (content node) for KubeJS inspection. */
public final class EntryView {
    private final String id;
    private final String categoryId;
    private final String name;
    private final String description;
    private final int x;
    private final int y;
    private final int sortNumber;
    private final List<String> pageTypes;

    EntryView(BookEntry entry) {
        this.id = entry.getId().toString();
        this.categoryId = entry.getCategoryId().toString();
        this.name = entry.getName();
        this.description = entry.getDescription();
        this.x = entry.getX();
        this.y = entry.getY();
        this.sortNumber = entry.getSortNumber();
        this.pageTypes = new ArrayList<>();
        for (BookPage page : entry.getPages()) {
            this.pageTypes.add(page.getType().toString());
        }
    }

    public String getId() {
        return this.id;
    }

    public String getCategoryId() {
        return this.categoryId;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getSortNumber() {
        return this.sortNumber;
    }

    public List<String> getPageTypes() {
        return this.pageTypes;
    }
}
