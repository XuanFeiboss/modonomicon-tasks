package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * KubeJS-facing API for defining and modifying Modonomicon books, categories, entries and pages
 * at runtime. Bound in server scripts as both {@code ModonomiconBooks} and {@code Modonomicon}.
 */
public final class BookApi {
    private BookApi() {
    }

    private static final String DEFAULT_BOOK_JSON = """
            {
              "allow_open_book_with_invalid_links": true,
              "auto_add_read_conditions": false,
              "book_content_texture": "modonomicon:textures/gui/book_content.png",
              "book_overview_texture": "modonomicon:textures/gui/book_overview.png",
              "book_text_offset_height": 0,
              "book_text_offset_width": -5,
              "book_text_offset_x": 5,
              "book_text_offset_y": 0,
              "bottom_frame_overlay": {
                "frame_height": 8,
                "frame_width": 72,
                "frame_x_offset": 0,
                "frame_y_offset": -4,
                "texture": "modonomicon:textures/gui/book_frame_bottom_overlay.png",
                "texture_height": 256,
                "texture_width": 256
              },
              "category_button_icon_scale": 1.0,
              "category_button_x_offset": 0,
              "category_button_y_offset": 0,
              "crafting_texture": "modonomicon:textures/gui/crafting_textures.png",
              "creative_tab": "misc",
              "default_text_color": 0,
              "default_title_color": 0,
              "description": "",
              "display_mode": "node",
              "font": "modonomicon:default",
              "frame_texture": "modonomicon:textures/gui/book_frame.png",
              "generate_book_item": false,
              "left_frame_overlay": {
                "frame_height": 70,
                "frame_width": 7,
                "frame_x_offset": 3,
                "frame_y_offset": 0,
                "texture": "modonomicon:textures/gui/book_frame_left_overlay.png",
                "texture_height": 256,
                "texture_width": 256
              },
              "model": "modonomicon:modonomicon_green",
              "name": "book",
              "page_display_mode": "double_page",
              "read_all_button_y_offset": 0,
              "right_frame_overlay": {
                "frame_height": 70,
                "frame_width": 8,
                "frame_x_offset": -4,
                "frame_y_offset": 0,
                "texture": "modonomicon:textures/gui/book_frame_right_overlay.png",
                "texture_height": 256,
                "texture_width": 256
              },
              "search_button_x_offset": 0,
              "search_button_y_offset": 0,
              "single_page_texture": "modonomicon:textures/gui/single_page_entry.png",
              "tooltip": "",
              "top_frame_overlay": {
                "frame_height": 7,
                "frame_width": 72,
                "frame_x_offset": 0,
                "frame_y_offset": 4,
                "texture": "modonomicon:textures/gui/book_frame_top_overlay.png",
                "texture_height": 256,
                "texture_width": 256
              },
              "turn_page_sound": "modonomicon:turn_page"
            }
            """;

    // ---------------------------------------------------------------------
    // Read helpers
    // ---------------------------------------------------------------------

    public static List<BookView> getBooks() {
        List<BookView> result = new ArrayList<>();
        for (Book book : books().values()) {
            result.add(new BookView(book));
        }
        result.sort(Comparator.comparing(BookView::getId));
        return result;
    }

    @Nullable
    public static BookView getBook(String bookId) {
        Book book = books().get(parseId(bookId, null, "book"));
        return book == null ? null : new BookView(book);
    }

    public static List<CategoryView> getCategories(String bookId) {
        List<CategoryView> result = new ArrayList<>();
        Book book = books().get(parseId(bookId, null, "book"));
        if (book != null) {
            for (BookCategory category : book.getCategories().values()) {
                result.add(new CategoryView(category));
            }
            result.sort(Comparator.comparingInt(CategoryView::getSortNumber).thenComparing(CategoryView::getId));
        }
        return result;
    }

    @Nullable
    public static CategoryView getCategory(String bookId, String categoryId) {
        ResourceLocation bookKey = parseId(bookId, null, "book");
        Book book = books().get(bookKey);
        if (book == null) {
            return null;
        }
        BookCategory category = book.getCategories().get(resolveId(categoryId, bookKey, "category"));
        return category == null ? null : new CategoryView(category);
    }

    public static List<EntryView> getEntries(String bookId, @Nullable String categoryId) {
        List<EntryView> result = new ArrayList<>();
        ResourceLocation bookKey = parseId(bookId, null, "book");
        Book book = books().get(bookKey);
        if (book == null) {
            return result;
        }
        if (categoryId == null || categoryId.isBlank()) {
            for (BookEntry entry : book.getEntries().values()) {
                result.add(new EntryView(entry));
            }
        } else {
            BookCategory category = book.getCategories().get(resolveId(categoryId, bookKey, "category"));
            if (category != null) {
                for (BookEntry entry : category.getEntries().values()) {
                    result.add(new EntryView(entry));
                }
            }
        }
        result.sort(Comparator.comparingInt(EntryView::getSortNumber).thenComparing(EntryView::getId));
        return result;
    }

    @Nullable
    public static EntryView getEntry(String bookId, String entryId) {
        ResourceLocation bookKey = parseId(bookId, null, "book");
        Book book = books().get(bookKey);
        if (book == null) {
            return null;
        }
        BookEntry entry = findEntry(book, resolveId(entryId, bookKey, "entry"));
        return entry == null ? null : new EntryView(entry);
    }

    // ---------------------------------------------------------------------
    // Book operations
    // ---------------------------------------------------------------------

    public static void addBook(String bookIdRaw, Consumer<BookEditor> editor) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        BookScriptService.registerAction("addBook " + bookId, server -> {
            Map<ResourceLocation, Book> books = books();
            if (books.containsKey(bookId)) {
                throw new IllegalArgumentException("Book already exists: " + bookId);
            }
            JsonObject json = JsonParser.parseString(DEFAULT_BOOK_JSON).getAsJsonObject();
            json.addProperty("name", bookId.toString());
            Book book = Book.fromJson(bookId, json, server.registryAccess());
            books.put(bookId, book);
            BookScriptService.pushUndo(() -> books.remove(bookId));
            if (editor != null) {
                editor.accept(new BookEditor(book));
            }
        });
    }

    /**
     * Creates a fresh book with the given id, replacing any existing book with the same id.
     * Useful for scripts that define a complete book (works both for new ids and overrides).
     */
    public static void defineBook(String bookIdRaw, Consumer<BookEditor> editor) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        BookScriptService.registerAction("defineBook " + bookId, server -> {
            Map<ResourceLocation, Book> books = books();
            Book previous = books.remove(bookId);
            if (previous != null) {
                BookScriptService.pushUndo(() -> books.put(bookId, previous));
            }
            JsonObject json = JsonParser.parseString(DEFAULT_BOOK_JSON).getAsJsonObject();
            json.addProperty("name", bookId.toString());
            Book book = Book.fromJson(bookId, json, server.registryAccess());
            books.put(bookId, book);
            BookScriptService.pushUndo(() -> books.remove(bookId));
            if (editor != null) {
                editor.accept(new BookEditor(book));
            }
        });
    }

    public static void modifyBook(String bookIdRaw, Consumer<BookEditor> editor) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        BookScriptService.registerAction("modifyBook " + bookId, server -> {
            Book book = requireBook(bookId);
            if (editor != null) {
                editor.accept(new BookEditor(book));
            }
        });
    }

    public static void removeBook(String bookIdRaw) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        BookScriptService.registerAction("removeBook " + bookId, server -> {
            Map<ResourceLocation, Book> books = books();
            Book removed = books.get(bookId);
            if (removed == null) {
                throw new IllegalArgumentException("Unknown book: " + bookId);
            }
            books.remove(bookId);
            BookScriptService.pushUndo(() -> books.put(bookId, removed));
        });
    }

    // ---------------------------------------------------------------------
    // Category operations
    // ---------------------------------------------------------------------

    public static void addCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        ResourceLocation categoryId = resolveId(categoryIdRaw, bookId, "category");
        BookScriptService.registerAction("addCategory " + categoryId, server -> {
            Book book = requireBook(bookId);
            if (book.getCategories().containsKey(categoryId)) {
                throw new IllegalArgumentException("Category already exists in book " + bookId + ": " + categoryId);
            }
            JsonObject json = new JsonObject();
            json.addProperty("name", categoryId.getPath());
            json.addProperty("description", "");
            json.addProperty("sort_number", book.getCategories().size());
            json.add("icon", itemIcon("minecraft:book"));
            json.addProperty("display_mode", "node");
            json.addProperty("background", "modonomicon:textures/gui/dark_slate_seamless.png");
            json.addProperty("background_width", 512);
            json.addProperty("background_height", 512);
            json.addProperty("background_texture_zoom_multiplier", 1.0f);
            json.addProperty("max_scroll_x", 512);
            json.addProperty("max_scroll_y", 256);
            json.addProperty("entry_textures", "modonomicon:textures/gui/entry_textures.png");
            json.addProperty("show_category_button", true);
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "modonomicon:none");
            json.add("condition", condition);

            BookCategory category = BookCategory.fromJson(categoryId, json, server.registryAccess());
            book.addCategory(category);
            BookScriptService.pushUndo(() -> book.getCategories().remove(categoryId));
            if (editor != null) {
                editor.accept(new CategoryEditor(category));
            }
        });
    }

    public static void modifyCategory(String bookIdRaw, String categoryIdRaw, Consumer<CategoryEditor> editor) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        ResourceLocation categoryId = resolveId(categoryIdRaw, bookId, "category");
        BookScriptService.registerAction("modifyCategory " + categoryId, server -> {
            Book book = requireBook(bookId);
            BookCategory category = book.getCategories().get(categoryId);
            if (category == null) {
                throw new IllegalArgumentException("Unknown category in book " + bookId + ": " + categoryId);
            }
            if (editor != null) {
                editor.accept(new CategoryEditor(category));
            }
        });
    }

    public static void removeCategory(String bookIdRaw, String categoryIdRaw) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        ResourceLocation categoryId = resolveId(categoryIdRaw, bookId, "category");
        BookScriptService.registerAction("removeCategory " + categoryId, server -> {
            Book book = requireBook(bookId);
            BookCategory category = book.getCategories().get(categoryId);
            if (category == null) {
                throw new IllegalArgumentException("Unknown category in book " + bookId + ": " + categoryId);
            }
            Map<ResourceLocation, BookEntry> entries = new LinkedHashMap<>(category.getEntries());
            book.getCategories().remove(categoryId);
            for (Map.Entry<ResourceLocation, BookEntry> entry : entries.entrySet()) {
                book.getEntries().remove(entry.getKey(), entry.getValue());
            }
            BookScriptService.pushUndo(() -> {
                book.getCategories().put(categoryId, category);
                for (Map.Entry<ResourceLocation, BookEntry> entry : entries.entrySet()) {
                    book.getEntries().put(entry.getKey(), entry.getValue());
                }
            });
        });
    }

    // ---------------------------------------------------------------------
    // Entry operations
    // ---------------------------------------------------------------------

    public static void addEntry(String bookIdRaw, String categoryIdRaw, String entryIdRaw, Consumer<EntryEditor> editor) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        ResourceLocation categoryId = resolveId(categoryIdRaw, bookId, "category");
        ResourceLocation entryId = resolveId(entryIdRaw, bookId, "entry");
        BookScriptService.registerAction("addEntry " + entryId, server -> {
            Book book = requireBook(bookId);
            BookCategory category = book.getCategories().get(categoryId);
            if (category == null) {
                throw new IllegalArgumentException("Unknown category in book " + bookId + ": " + categoryId);
            }
            if (findEntry(book, entryId) != null) {
                throw new IllegalArgumentException("Entry already exists in book " + bookId + ": " + entryId);
            }
            JsonObject json = new JsonObject();
            json.addProperty("category", categoryId.toString());
            json.addProperty("x", 0);
            json.addProperty("y", 0);
            json.addProperty("name", entryId.getPath());
            json.addProperty("description", "");
            json.add("icon", itemIcon("minecraft:book"));
            json.addProperty("background_u_index", 0);
            json.addProperty("background_v_index", 0);
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "modonomicon:none");
            json.add("condition", condition);
            json.addProperty("hide_while_locked", false);
            json.addProperty("show_when_any_parent_unlocked", false);
            json.addProperty("sort_number", category.getEntries().size());
            json.add("pages", new com.google.gson.JsonArray());

            BookContentEntry entry = BookContentEntry.fromJson(entryId, json, false, server.registryAccess());
            category.addEntry(entry);
            book.addEntry(entry);
            BookScriptService.pushUndo(() -> {
                category.getEntries().remove(entryId);
                book.getEntries().remove(entryId, entry);
            });
            if (editor != null) {
                editor.accept(new EntryEditor(entry));
            }
        });
    }

    public static void modifyEntry(String bookIdRaw, String entryIdRaw, Consumer<EntryEditor> editor) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        ResourceLocation entryId = resolveId(entryIdRaw, bookId, "entry");
        BookScriptService.registerAction("modifyEntry " + entryId, server -> {
            Book book = requireBook(bookId);
            BookEntry entry = findEntry(book, entryId);
            if (entry == null) {
                throw new IllegalArgumentException("Unknown entry in book " + bookId + ": " + entryId);
            }
            if (!(entry instanceof BookContentEntry contentEntry)) {
                throw new IllegalArgumentException("Entry '" + entryId + "' is not a content entry and has no editable pages");
            }
            if (editor != null) {
                editor.accept(new EntryEditor(contentEntry));
            }
        });
    }

    public static void removeEntry(String bookIdRaw, String entryIdRaw) {
        ResourceLocation bookId = parseId(bookIdRaw, null, "book");
        ResourceLocation entryId = resolveId(entryIdRaw, bookId, "entry");
        BookScriptService.registerAction("removeEntry " + entryId, server -> {
            Book book = requireBook(bookId);
            BookEntry entry = findEntry(book, entryId);
            if (entry == null) {
                throw new IllegalArgumentException("Unknown entry in book " + bookId + ": " + entryId);
            }
            BookCategory category = entry.getCategory();
            if (category == null) {
                for (BookCategory candidate : book.getCategories().values()) {
                    if (candidate.getEntries().get(entryId) == entry) {
                        category = candidate;
                        break;
                    }
                }
            }
            if (category == null) {
                throw new IllegalArgumentException("Entry '" + entryId + "' has no category");
            }
            final BookCategory owner = category;
            owner.getEntries().remove(entryId, entry);
            book.getEntries().remove(entryId, entry);
            BookScriptService.pushUndo(() -> {
                owner.getEntries().put(entryId, entry);
                book.getEntries().put(entryId, entry);
            });
        });
    }

    // ---------------------------------------------------------------------
    // Internal lookup helpers
    // ---------------------------------------------------------------------

    private static Map<ResourceLocation, Book> books() {
        return BookDataManager.get().getBooks();
    }

    private static Book requireBook(ResourceLocation bookId) {
        Book book = books().get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Unknown Modonomicon book: " + bookId);
        }
        return book;
    }

    private static ResourceLocation parseId(String raw, @Nullable ResourceLocation parent, String kind) {
        String clean = raw == null ? "" : raw.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Book " + kind + " id must not be empty");
        }
        ResourceLocation location = ResourceLocation.tryParse(clean);
        if (location == null) {
            throw new IllegalArgumentException("Invalid " + kind + " id: '" + raw + "'");
        }
        return location;
    }

    private static ResourceLocation resolveId(String raw, ResourceLocation parent, String kind) {
        String clean = raw == null ? "" : raw.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Book " + kind + " id must not be empty");
        }
        ResourceLocation location = ResourceLocation.tryParse(clean);
        if (location == null) {
            throw new IllegalArgumentException("Invalid " + kind + " id: '" + raw + "'");
        }
        if (clean.indexOf(':') >= 0) {
            return location;
        }
        return ResourceLocation.fromNamespaceAndPath(parent.getNamespace(), location.getPath());
    }

    private static JsonObject itemIcon(String itemId) {
        JsonObject icon = new JsonObject();
        icon.addProperty("item", itemId);
        return icon;
    }

    @Nullable
    private static BookEntry findEntry(Book book, ResourceLocation entryId) {
        for (BookCategory category : book.getCategories().values()) {
            BookEntry entry = category.getEntries().get(entryId);
            if (entry != null) {
                return entry;
            }
        }
        return book.getEntries().get(entryId);
    }
}
