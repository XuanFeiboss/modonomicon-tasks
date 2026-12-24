package com.xuanfeiboss.modonomicon_tasks.book;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.GsonHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Data-driven right sidebar attached to a {@link BookTaskPage}.
 *
 * <p>The sidebar can be opened from a small tab on the right edge of the book while the task page is displayed.
 * It supports three kinds of entries:</p>
 * <ul>
 *     <li>{@code text}: a title plus wrapped body text.</li>
 *     <li>{@code data}: a key/value data row.</li>
 *     <li>{@code link}: a clickable link to another book entry (and optionally a specific page or anchor).</li>
 * </ul>
 *
 * <p>Every entry may also define an {@code icon} item id shown before its content, and text/data
 * entries may define a {@code provider} id registered from KubeJS through
 * {@code ModonomiconTasks.registerSidebarData(id, player => value)}. Dynamic providers replace the
 * entry's {@code value} while available; the static value acts as the fallback.</p>
 */
public final class TaskSidebar {
    public static final String TYPE_TEXT = "text";
    public static final String TYPE_DATA = "data";
    public static final String TYPE_LINK = "link";

    public String title = "";
    public boolean openByDefault = false;
    public List<Entry> entries = new ArrayList<>();

    public TaskSidebar() {
    }

    public boolean isEmpty() {
        return this.entries == null || this.entries.isEmpty();
    }

    public TaskSidebar copy() {
        TaskSidebar copy = new TaskSidebar();
        copy.title = this.title == null ? "" : this.title;
        copy.openByDefault = this.openByDefault;
        if (this.entries != null) {
            for (Entry entry : this.entries) {
                if (entry != null) {
                    copy.entries.add(entry.copy());
                }
            }
        }
        return copy;
    }

    public void normalize() {
        if (this.title == null) {
            this.title = "";
        }
        if (this.entries == null) {
            this.entries = new ArrayList<>();
        }
        this.entries.removeIf(java.util.Objects::isNull);
        for (Entry entry : this.entries) {
            entry.normalize();
        }
    }

    public void addText(String title, String text) {
        this.addText(title, text, "");
    }

    public void addText(String title, String text, String icon) {
        Entry entry = Entry.text(title, text);
        entry.icon = icon == null ? "" : icon.trim();
        this.entries.add(entry);
    }

    public void addData(String key, String value) {
        this.addData(key, value, "");
    }

    public void addData(String key, String value, String icon) {
        Entry entry = Entry.data(key, value);
        entry.icon = icon == null ? "" : icon.trim();
        this.entries.add(entry);
    }

    public void addDynamicData(String key, String provider, String fallback, String icon) {
        Entry entry = Entry.data(key, fallback);
        entry.provider = provider == null ? "" : provider.trim();
        entry.icon = icon == null ? "" : icon.trim();
        this.entries.add(entry);
    }

    public void addDynamicText(String title, String provider, String fallback, String icon) {
        Entry entry = Entry.text(title, fallback);
        entry.provider = provider == null ? "" : provider.trim();
        entry.icon = icon == null ? "" : icon.trim();
        this.entries.add(entry);
    }

    public void addLink(String label, String book, String entry, int page, String anchor) {
        this.entries.add(Entry.link(label, book, entry, page, anchor));
    }

    public void clear() {
        this.entries.clear();
    }

    // ---------------------------------------------------------------------
    // JSON
    // ---------------------------------------------------------------------

    public static TaskSidebar fromJson(JsonElement element) {
        TaskSidebar sidebar = new TaskSidebar();
        if (element == null || element.isJsonNull()) {
            return sidebar;
        }
        if (element.isJsonArray()) {
            parseEntries(element.getAsJsonArray(), sidebar.entries);
            sidebar.normalize();
            return sidebar;
        }
        if (!element.isJsonObject()) {
            return sidebar;
        }
        JsonObject json = element.getAsJsonObject();
        sidebar.title = firstString(json, "title", "");
        sidebar.openByDefault = GsonHelper.getAsBoolean(json, "open_by_default",
                GsonHelper.getAsBoolean(json, "open", false));
        if (json.has("entries") && json.get("entries").isJsonArray()) {
            parseEntries(json.getAsJsonArray("entries"), sidebar.entries);
        }
        sidebar.normalize();
        return sidebar;
    }

    private static void parseEntries(JsonArray array, List<Entry> target) {
        for (JsonElement element : array) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject json = element.getAsJsonObject();
            String type = GsonHelper.getAsString(json, "type", "");
            String label = firstString(json, "label", firstString(json, "title", firstString(json, "key", "")));
            String value = firstString(json, "value", firstString(json, "text", ""));
            String book = firstString(json, "book", firstString(json, "book_id", ""));
            String entry = firstString(json, "entry", firstString(json, "entry_id", ""));
            int page = json.has("page") ? GsonHelper.getAsInt(json, "page", -1) : -1;
            String anchor = firstString(json, "anchor", "");
            String icon = firstString(json, "icon", firstString(json, "icon_item", ""));
            String provider = firstString(json, "provider",
                    firstString(json, "data_provider", firstString(json, "dynamic", "")));
            if (type.isBlank()) {
                if (!entry.isBlank()) {
                    type = TYPE_LINK;
                } else if (json.has("key")) {
                    type = TYPE_DATA;
                } else {
                    type = TYPE_TEXT;
                }
            }
            Entry parsed = new Entry(type, label, value, book, entry, page, anchor);
            parsed.icon = icon;
            parsed.provider = provider;
            target.add(parsed);
        }
    }

    private static String firstString(JsonObject json, String key, String fallback) {
        if (!json.has(key)) {
            return fallback;
        }
        JsonElement value = json.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : fallback;
    }

    // ---------------------------------------------------------------------
    // Network
    // ---------------------------------------------------------------------

    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        this.normalize();
        writeUtf(buffer, this.title);
        buffer.writeBoolean(this.openByDefault);
        buffer.writeVarInt(this.entries.size());
        for (Entry entry : this.entries) {
            writeUtf(buffer, entry.type);
            writeUtf(buffer, entry.label);
            writeUtf(buffer, entry.value);
            writeUtf(buffer, entry.book);
            writeUtf(buffer, entry.entry);
            buffer.writeVarInt(entry.page);
            writeUtf(buffer, entry.anchor);
            writeUtf(buffer, entry.icon);
            writeUtf(buffer, entry.provider);
        }
    }

    public static TaskSidebar fromNetwork(RegistryFriendlyByteBuf buffer) {
        TaskSidebar sidebar = new TaskSidebar();
        sidebar.title = buffer.readUtf();
        sidebar.openByDefault = buffer.readBoolean();
        int count = buffer.readVarInt();
        for (int i = 0; i < count; i++) {
            sidebar.entries.add(new Entry(
                    buffer.readUtf(),
                    buffer.readUtf(),
                    buffer.readUtf(),
                    buffer.readUtf(),
                    buffer.readUtf(),
                    buffer.readVarInt(),
                    buffer.readUtf(),
                    buffer.readUtf(),
                    buffer.readUtf()
            ));
        }
        sidebar.normalize();
        return sidebar;
    }

    private static void writeUtf(RegistryFriendlyByteBuf buffer, String value) {
        buffer.writeUtf(value == null ? "" : value);
    }

    public boolean matchesQuery(String query) {
        String lower = query == null ? "" : query.toLowerCase();
        if (this.title != null && this.title.toLowerCase().contains(lower)) {
            return true;
        }
        if (this.entries != null) {
            for (Entry entry : this.entries) {
                if (entry.matchesQuery(lower)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * A single sidebar row. Public fields keep the editor JSON format simple and stable.
     */
    public static final class Entry {
        public String type = TYPE_TEXT;
        /** Text panel title, data key, or link label. */
        public String label = "";
        /** Text panel body or data value. */
        public String value = "";
        /** Optional book id for links; empty means the current book. */
        public String book = "";
        /** Target entry id for links. */
        public String entry = "";
        /** Optional target page index for links, -1 means the entry's default page. */
        public int page = -1;
        /** Optional target page anchor for links; takes precedence over {@link #page}. */
        public String anchor = "";
        /** Optional item id (e.g. {@code minecraft:gold_ingot}) drawn before the entry content. */
        public String icon = "";
        /** Optional KubeJS sidebar data provider id. When registered, its live value replaces {@link #value}. */
        public String provider = "";

        public Entry() {
        }

        public Entry(String type, String label, String value, String book, String entry, int page, String anchor) {
            this(type, label, value, book, entry, page, anchor, "", "");
        }

        public Entry(String type, String label, String value, String book, String entry, int page, String anchor,
                     String icon, String provider) {
            this.type = type == null ? TYPE_TEXT : type;
            this.label = label == null ? "" : label;
            this.value = value == null ? "" : value;
            this.book = book == null ? "" : book;
            this.entry = entry == null ? "" : entry;
            this.page = page;
            this.anchor = anchor == null ? "" : anchor;
            this.icon = icon == null ? "" : icon;
            this.provider = provider == null ? "" : provider;
        }

        public static Entry text(String title, String text) {
            return new Entry(TYPE_TEXT, title, text, "", "", -1, "");
        }

        public static Entry data(String key, String value) {
            return new Entry(TYPE_DATA, key, value, "", "", -1, "");
        }

        public static Entry link(String label, String book, String entry, int page, String anchor) {
            return new Entry(TYPE_LINK, label, "", book, entry, page, anchor);
        }

        public Entry copy() {
            return new Entry(this.type, this.label, this.value, this.book, this.entry, this.page, this.anchor,
                    this.icon, this.provider);
        }

        public void normalize() {
            if (this.type == null || this.type.isBlank()) {
                this.type = !this.entry.isBlank() ? TYPE_LINK : TYPE_TEXT;
            }
            this.type = this.type.trim().toLowerCase();
            if (!TYPE_TEXT.equals(this.type) && !TYPE_DATA.equals(this.type) && !TYPE_LINK.equals(this.type)) {
                this.type = TYPE_TEXT;
            }
            if (this.label == null) this.label = "";
            if (this.value == null) this.value = "";
            if (this.book == null) this.book = "";
            if (this.entry == null) this.entry = "";
            if (this.anchor == null) this.anchor = "";
            if (this.icon == null) this.icon = "";
            if (this.provider == null) this.provider = "";
            this.icon = this.icon.trim();
            this.provider = this.provider.trim();
            if (this.page < -1) this.page = -1;
        }

        public boolean hasIcon() {
            return this.icon != null && !this.icon.isBlank();
        }

        public boolean hasProvider() {
            return this.provider != null && !this.provider.isBlank();
        }

        public boolean matchesQuery(String lower) {
            return this.label.toLowerCase().contains(lower)
                    || this.value.toLowerCase().contains(lower)
                    || this.entry.toLowerCase().contains(lower)
                    || this.icon.toLowerCase().contains(lower)
                    || this.provider.toLowerCase().contains(lower);
        }
    }
}