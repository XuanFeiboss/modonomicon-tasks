package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.book.BookCategory;

import java.util.ArrayList;
import java.util.List;

/** Read-only snapshot of a book category (chapter) for KubeJS inspection. */
public final class CategoryView {
    private final String id;
    private final String name;
    private final int sortNumber;
    private final List<String> entryIds;

    CategoryView(BookCategory category) {
        this.id = category.getId().toString();
        this.name = category.getName();
        this.sortNumber = category.getSortNumber();
        this.entryIds = new ArrayList<>();
        category.getEntries().keySet().forEach(id -> this.entryIds.add(id.toString()));
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public int getSortNumber() {
        return this.sortNumber;
    }

    public List<String> getEntryIds() {
        return this.entryIds;
    }
}
