package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.book.Book;

import java.util.ArrayList;
import java.util.List;

/** Read-only snapshot of a loadable book for KubeJS inspection. */
public final class BookView {
    private final String id;
    private final String name;
    private final String tooltip;
    private final List<String> categoryIds;

    BookView(Book book) {
        this.id = book.getId().toString();
        this.name = book.getName();
        this.tooltip = book.getTooltip();
        this.categoryIds = new ArrayList<>();
        book.getCategories().keySet().forEach(id -> this.categoryIds.add(id.toString()));
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getTooltip() {
        return this.tooltip;
    }

    public List<String> getCategoryIds() {
        return this.categoryIds;
    }
}
