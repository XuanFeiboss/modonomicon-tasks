package com.xuanfeiboss.modonomicon_tasks.script;

import com.klikli_dev.modonomicon.book.conditions.context.BookConditionCategoryContext;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionEntryContext;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionPageContext;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.entries.BookEntry;

/**
 * Read-only context passed to KubeJS unlock condition predicates.
 */
public final class ConditionContext {
    private final String type;
    private final String bookId;
    private final String categoryId;
    private final String entryId;
    private final int pageNumber;

    private ConditionContext(String type, String bookId, String categoryId, String entryId, int pageNumber) {
        this.type = type;
        this.bookId = bookId;
        this.categoryId = categoryId;
        this.entryId = entryId;
        this.pageNumber = pageNumber;
    }

    public static ConditionContext from(BookConditionContext context) {
        String type = "book";
        String bookId = "";
        String categoryId = "";
        String entryId = "";
        int pageNumber = -1;
        if (context == null) {
            return new ConditionContext(type, bookId, categoryId, entryId, pageNumber);
        }
        if (context.getBook() != null) {
            bookId = context.getBook().getId().toString();
        }
        if (context instanceof BookConditionCategoryContext categoryContext) {
            type = "category";
            if (categoryContext.getCategory() != null) {
                categoryId = categoryContext.getCategory().getId().toString();
            }
        } else if (context instanceof BookConditionEntryContext entryContext) {
            type = "entry";
            BookEntry entry = entryContext.getEntry();
            if (entry != null) {
                entryId = entry.getId().toString();
                if (entry.getCategory() != null) {
                    categoryId = entry.getCategory().getId().toString();
                }
            }
        } else if (context instanceof BookConditionPageContext pageContext) {
            type = "page";
            var page = pageContext.getPage();
            if (page != null) {
                pageNumber = page.getPageNumber();
                BookContentEntry entry = page.getParentEntry();
                if (entry != null) {
                    entryId = entry.getId().toString();
                    if (entry.getCategory() != null) {
                        categoryId = entry.getCategory().getId().toString();
                    }
                }
            }
        }
        return new ConditionContext(type, bookId, categoryId, entryId, pageNumber);
    }

    /** One of "book", "category", "entry" or "page". */
    public String getType() {
        return this.type;
    }

    public String getBookId() {
        return this.bookId;
    }

    public String getCategoryId() {
        return this.categoryId;
    }

    public String getEntryId() {
        return this.entryId;
    }

    /** Page index, or -1 when the condition is not evaluated for a page. */
    public int getPageNumber() {
        return this.pageNumber;
    }

    public boolean hasPage() {
        return this.pageNumber >= 0;
    }
}
