package com.xuanfeiboss.modonomicon_tasks.client;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntrySinglePageScreen;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.klikli_dev.modonomicon.util.GuiGraphicsExt;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.book.TaskSidebar;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Renders and handles the collapsible right sidebar attached to task pages.
 *
 * <p>Implemented with NeoForge screen events (no mixins): the panel is drawn in
 * {@link ScreenEvent.Render.Post} and clicks / scrolling / Escape are intercepted in the
 * cancellable pre-events so they never leak through to the book underneath.</p>
 */
public final class TaskSidebarController {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ModonomiconTasks.MOD_ID, "textures/gui/sidebar_buttons.png");

    private static final int BOOK_WIDTH = 272;
    private static final int BOOK_HEIGHT = 178;
    private static final int HEADER_HEIGHT = 20;
    private static final int LINE_HEIGHT = 9;
    private static final int PADDING = 6;

    private static final int COLOR_SHADOW = 0x66000000;
    private static final int COLOR_BORDER_OUTER = 0xFF4D3A23;
    private static final int COLOR_BORDER_INNER = 0xFFC6A970;
    private static final int COLOR_PAPER = 0xFFF3E7C8;
    private static final int COLOR_HEADER = 0xFFE7D5AD;
    private static final int COLOR_SEPARATOR = 0xFF9A7B4C;
    private static final int COLOR_TITLE = 0xFF4D3A23;
    private static final int COLOR_TEXT = 0xFF2B2118;
    private static final int COLOR_KEY = 0xFF7A5A36;
    private static final int COLOR_LINK = 0xFF355C8B;
    private static final int COLOR_LINK_HOVER = 0xFF8A4B12;
    private static final int COLOR_LINK_MISSING = 0xFF8A7A66;
    private static final int COLOR_SCROLL_TRACK = 0x33000000;
    private static final int COLOR_SCROLL_THUMB = 0xFF8B6D42;

    private static final WeakHashMap<BookEntryScreen, SidebarState> STATES = new WeakHashMap<>();

    @Nullable
    private static final Field UNLOCKED_PAGES_FIELD = findField(BookEntryScreen.class, "unlockedPages");
    @Nullable
    private static final Field OPEN_PAGES_INDEX_FIELD = findField(BookEntryScreen.class, "openPagesIndex");

    private TaskSidebarController() {
    }

    // ---------------------------------------------------------------------
    // Event handlers
    // ---------------------------------------------------------------------

    public static void onRenderPost(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof BookEntryScreen screen)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != screen) {
            return;
        }
        Displayed displayed = findDisplayed(screen);
        if (displayed == null) {
            return;
        }
        SidebarState state = getState(screen, displayed);
        Layout layout = computeLayout(screen);
        GuiGraphics guiGraphics = event.getGuiGraphics();
        Font font = minecraft.font;
        int mouseX = event.getMouseX();
        int mouseY = event.getMouseY();

        if (state.open) {
            renderPanel(guiGraphics, screen, displayed, state, layout, font, mouseX, mouseY);
        }
        // Draw the toggle after the panel so it stays clickable even on very narrow screens where the panel overlaps the book.
        renderToggle(guiGraphics, state, layout, mouseX, mouseY);

        // Tooltips are drawn last so they stay above the panel and buttons.
        if (inside(mouseX, mouseY, layout.toggle)) {
            guiGraphics.renderComponentTooltip(font,
                    List.of(Component.translatable(state.open
                            ? "gui.modonomicon_tasks.sidebar.close"
                            : "gui.modonomicon_tasks.sidebar.open")),
                    mouseX, mouseY);
        } else if (state.open && inside(mouseX, mouseY, layout.close)) {
            guiGraphics.renderComponentTooltip(font,
                    List.of(Component.translatable("gui.modonomicon_tasks.sidebar.close")), mouseX, mouseY);
        } else if (state.open && inside(mouseX, mouseY, layout.panel)) {
            LinkHit hovered = state.hoveredLink;
            if (state.hoveredIcon != null) {
                // The icon is a smaller target inside its row, so show the item name rather than the row tooltip.
                guiGraphics.renderComponentTooltip(font, state.hoveredIcon.tooltip, mouseX, mouseY);
            } else if (hovered != null) {
                guiGraphics.renderComponentTooltip(font, hovered.tooltip, mouseX, mouseY);
            }
        }
    }

    public static void onMouseButtonPressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof BookEntryScreen screen)) {
            return;
        }
        if (Minecraft.getInstance().screen != screen || event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }
        Displayed displayed = findDisplayed(screen);
        if (displayed == null) {
            return;
        }
        SidebarState state = getState(screen, displayed);
        Layout layout = computeLayout(screen);
        double mouseX = event.getMouseX();
        double mouseY = event.getMouseY();

        if (inside(mouseX, mouseY, layout.toggle)) {
            toggle(screen, state);
            event.setCanceled(true);
            return;
        }
        if (!state.open) {
            return;
        }
        if (inside(mouseX, mouseY, layout.close)) {
            state.open = false;
            playClick();
            event.setCanceled(true);
            return;
        }
        if (inside(mouseX, mouseY, layout.panel)) {
            // Consume every click inside the sidebar so the book below never turns a page or closes.
            for (LinkHit hit : state.linkHits) {
                if (inside(mouseX, mouseY, hit.rect)) {
                    if (hit.target != null) {
                        openTarget(screen, hit.target);
                    }
                    break;
                }
            }
            event.setCanceled(true);
        }
    }

    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof BookEntryScreen screen)) {
            return;
        }
        if (Minecraft.getInstance().screen != screen) {
            return;
        }
        Displayed displayed = findDisplayed(screen);
        if (displayed == null) {
            return;
        }
        SidebarState state = getState(screen, displayed);
        if (!state.open) {
            return;
        }
        Layout layout = computeLayout(screen);
        if (!inside(event.getMouseX(), event.getMouseY(), layout.panel)) {
            return;
        }
        int maxScroll = maxScroll(state, layout);
        if (maxScroll > 0) {
            int delta = (int) Math.round(event.getScrollDeltaY() * 12.0D);
            state.scroll = Math.max(0, Math.min(maxScroll, state.scroll - delta));
        }
        // Always consume the scroll while the cursor is over the sidebar, otherwise the book flips pages.
        event.setCanceled(true);
    }

    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (event.getKeyCode() != GLFW.GLFW_KEY_ESCAPE || !(event.getScreen() instanceof BookEntryScreen screen)) {
            return;
        }
        if (Minecraft.getInstance().screen != screen) {
            return;
        }
        Displayed displayed = findDisplayed(screen);
        if (displayed == null) {
            return;
        }
        SidebarState state = STATES.get(screen);
        if (state != null && state.open) {
            state.open = false;
            playClick();
            event.setCanceled(true);
        }
    }

    public static void clear() {
        STATES.clear();
    }

    // ---------------------------------------------------------------------
    // Rendering
    // ---------------------------------------------------------------------

    private static void renderToggle(GuiGraphics guiGraphics, SidebarState state, Layout layout, int mouseX, int mouseY) {
        boolean hovered = inside(mouseX, mouseY, layout.toggle);
        int u = (state.open ? 32 : 0) + (hovered ? 16 : 0);
        guiGraphics.blit(TEXTURE, layout.toggle.x, layout.toggle.y, u, 0, 16, 16, 64, 16);
    }

    private static void renderPanel(GuiGraphics guiGraphics, BookEntryScreen screen, Displayed displayed,
                                    SidebarState state, Layout layout, Font font, int mouseX, int mouseY) {
        Rect panel = layout.panel;
        Rect body = layout.body;

        if (state.contentHeight > 0) {
            state.scroll = Math.max(0, Math.min(maxScroll(state, layout), state.scroll));
        }

        // Panel frame: soft shadow, dark outer border, gold inner line and parchment fill.
        guiGraphics.fill(panel.x + 2, panel.y + 2, panel.x + panel.w + 2, panel.y + panel.h + 2, COLOR_SHADOW);
        guiGraphics.fill(panel.x, panel.y, panel.x + panel.w, panel.y + panel.h, COLOR_BORDER_OUTER);
        guiGraphics.fill(panel.x + 1, panel.y + 1, panel.x + panel.w - 1, panel.y + panel.h - 1, COLOR_BORDER_INNER);
        guiGraphics.fill(panel.x + 2, panel.y + 2, panel.x + panel.w - 2, panel.y + panel.h - 2, COLOR_PAPER);

        // Header band.
        guiGraphics.fill(panel.x + 2, panel.y + 2, panel.x + panel.w - 2, panel.y + HEADER_HEIGHT, COLOR_HEADER);
        guiGraphics.fill(panel.x + 2, panel.y + HEADER_HEIGHT, panel.x + panel.w - 2, panel.y + HEADER_HEIGHT + 1, COLOR_SEPARATOR);

        // Header title (clipped to leave room for the close button).
        String title = displayed.sidebar.title == null || displayed.sidebar.title.isBlank()
                ? Component.translatable("gui.modonomicon_tasks.sidebar.title").getString()
                : displayed.sidebar.title;
        int titleMaxWidth = Math.max(8, panel.w - 28);
        String fittedTitle = font.plainSubstrByWidth(title, titleMaxWidth);
        guiGraphics.drawString(font, fittedTitle, panel.x + 7, panel.y + 6, COLOR_TITLE, false);

        // Close button: reuse Modonomicon's original exit sprite from book_content.png.
        boolean closeHovered = inside(mouseX, mouseY, layout.close);
        ResourceLocation bookContentTexture = screen.getBook().getBookContentTexture();
        guiGraphics.blit(bookContentTexture, layout.close.x, layout.close.y,
                350 + (closeHovered ? 12 : 0), 0, 12, 12, 512, 256);

        // Clip the scrollable body.
        guiGraphics.enableScissor(body.x, body.y, body.x + body.w, body.y + body.h);
        int textX = body.x + 2;
        int textWidth = Math.max(16, body.w - 7);
        int y = body.y - state.scroll;

        state.linkHits = new ArrayList<>();
        state.iconHits = new ArrayList<>();
        state.hoveredLink = null;
        state.hoveredIcon = null;

        TaskSidebar sidebar = displayed.sidebar;
        sidebar.normalize();
        String defaultNamespace = displayed.page.getBook() == null ? null : displayed.page.getBook().getId().getNamespace();
        for (TaskSidebar.Entry entry : sidebar.entries) {
            if (entry == null) {
                continue;
            }
            ItemStack icon = iconStack(entry.icon);
            boolean hasIcon = !icon.isEmpty();
            int indent = hasIcon ? 18 : 0;
            int contentX = textX + indent;
            int contentWidth = Math.max(12, textWidth - indent);
            int entryTop = y;
            if (hasIcon) {
                int iconY = entryTop - 1;
                if (visible(iconY, 16, body)) {
                    guiGraphics.renderItem(icon, textX, iconY);
                    Rect iconRect = new Rect(textX, iconY, 16, 16);
                    TooltipHit hit = new TooltipHit(iconRect, List.of(icon.getHoverName()));
                    state.iconHits.add(hit);
                    if (inside(mouseX, mouseY, iconRect) && inside(mouseX, mouseY, body)) {
                        state.hoveredIcon = hit;
                    }
                }
            }
            // A registered KJS provider supplies the live value; the static value is the fallback.
            String liveValue = entry.hasProvider() ? SidebarClientData.get(entry.provider, defaultNamespace) : null;
            String contentValue = liveValue != null ? liveValue : entry.value;
            if (TaskSidebar.TYPE_TEXT.equals(entry.type)) {
                if (!entry.label.isBlank()) {
                    List<FormattedCharSequence> titleLines = wrap(font, entry.label, contentWidth);
                    for (FormattedCharSequence line : titleLines) {
                        if (visible(y, LINE_HEIGHT, body)) {
                            GuiGraphicsExt.drawString(guiGraphics, font, line, contentX, y, COLOR_TITLE, false);
                        }
                        y += LINE_HEIGHT;
                    }
                    y += 1;
                }
                if (!contentValue.isBlank()) {
                    List<FormattedCharSequence> bodyLines = wrap(font, contentValue, contentWidth);
                    for (FormattedCharSequence line : bodyLines) {
                        if (visible(y, LINE_HEIGHT, body)) {
                            GuiGraphicsExt.drawString(guiGraphics, font, line, contentX, y, COLOR_TEXT, false);
                        }
                        y += LINE_HEIGHT;
                    }
                }
                if (hasIcon) y = Math.max(y, entryTop + 17);
                y += 6;
            } else if (TaskSidebar.TYPE_DATA.equals(entry.type)) {
                if (!entry.label.isBlank()) {
                    List<FormattedCharSequence> keyLines = wrap(font, entry.label, contentWidth);
                    for (FormattedCharSequence line : keyLines) {
                        if (visible(y, LINE_HEIGHT, body)) {
                            GuiGraphicsExt.drawString(guiGraphics, font, line, contentX, y, COLOR_KEY, false);
                        }
                        y += LINE_HEIGHT;
                    }
                }
                if (!contentValue.isBlank()) {
                    List<FormattedCharSequence> valueLines = wrap(font, contentValue, contentWidth);
                    for (FormattedCharSequence line : valueLines) {
                        if (visible(y, LINE_HEIGHT, body)) {
                            GuiGraphicsExt.drawString(guiGraphics, font, line, contentX, y, COLOR_TEXT, false);
                        }
                        y += LINE_HEIGHT;
                    }
                }
                if (hasIcon) y = Math.max(y, entryTop + 17);
                y += 5;
            } else if (TaskSidebar.TYPE_LINK.equals(entry.type)) {
                Target target = resolveTarget(displayed.page, entry);
                String label = entry.label == null || entry.label.isBlank()
                        ? (target != null ? target.displayName().getString() : entry.entry)
                        : entry.label;
                List<FormattedCharSequence> linkLines = wrap(font, "> " + label, contentWidth);
                int height = linkLines.size() * LINE_HEIGHT;
                Rect hitRect = new Rect(textX - 2, y - 1, textWidth + 4, height + 2);
                boolean hovered = inside(mouseX, mouseY, hitRect)
                        && mouseX >= body.x && mouseX < body.x + body.w
                        && mouseY >= body.y && mouseY < body.y + body.h;
                List<Component> tooltip = linkTooltip(label, target);
                state.linkHits.add(new LinkHit(hitRect, entry, target, tooltip));
                if (hovered) {
                    state.hoveredLink = state.linkHits.get(state.linkHits.size() - 1);
                }
                if (visible(y - 1, height + 2, body) && hovered) {
                    guiGraphics.fill(textX - 2, y - 1, textX - 2 + textWidth + 4, y - 1 + height + 2, 0x1A6B4A1E);
                }
                int color = target == null ? COLOR_LINK_MISSING : (hovered ? COLOR_LINK_HOVER : COLOR_LINK);
                for (FormattedCharSequence line : linkLines) {
                    if (visible(y, LINE_HEIGHT, body)) {
                        GuiGraphicsExt.drawString(guiGraphics, font, line, contentX, y, color, false);
                    }
                    y += LINE_HEIGHT;
                }
                if (hasIcon) y = Math.max(y, entryTop + 17);
                y += 5;
            }
        }
        state.contentHeight = Math.max(0, y - (body.y - state.scroll));

        // Scrollbar.
        int maxScroll = maxScroll(state, layout);
        if (maxScroll > 0) {
            int trackX = panel.x + panel.w - 8;
            int trackY = body.y;
            int trackH = body.h;
            guiGraphics.fill(trackX, trackY, trackX + 2, trackY + trackH, COLOR_SCROLL_TRACK);
            int thumbH = Math.max(8, (int) Math.round((double) trackH * trackH / Math.max(trackH, state.contentHeight)));
            int thumbY = trackY + (int) Math.round((double) (trackH - thumbH) * state.scroll / maxScroll);
            guiGraphics.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, COLOR_SCROLL_THUMB);
        }

        guiGraphics.disableScissor();
    }

    @Nullable
    private static ItemStack iconStack(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(raw.trim());
        if (id == null) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
        return item == Items.AIR ? null : new ItemStack(item);
    }

    private static List<Component> linkTooltip(String label, @Nullable Target target) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.literal(label).withStyle(ChatFormatting.WHITE));
        if (target == null) {
            tooltip.add(Component.translatable("gui.modonomicon_tasks.sidebar.link_missing").withStyle(ChatFormatting.RED));
        } else {
            MutableComponent opening = Component.translatable("gui.modonomicon_tasks.sidebar.link_tooltip", target.displayName());
            if (target.page() >= 0) {
                opening.append(" · ")
                        .append(Component.translatable("gui.modonomicon_tasks.sidebar.link_page", target.page() + 1));
            }
            tooltip.add(opening.withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }

    private static List<FormattedCharSequence> wrap(Font font, String text, int width) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return lines;
        }
        String[] paragraphs = text.split("\\R", -1);
        for (String paragraph : paragraphs) {
            if (paragraph.isEmpty()) {
                lines.add(FormattedCharSequence.EMPTY);
            } else {
                lines.addAll(font.split(Component.literal(paragraph), width));
            }
        }
        return lines;
    }

    private static boolean visible(int y, int height, Rect viewport) {
        return y + height > viewport.y && y < viewport.y + viewport.h;
    }

    private static int maxScroll(SidebarState state, Layout layout) {
        return Math.max(0, state.contentHeight - layout.body.h);
    }

    // ---------------------------------------------------------------------
    // Interaction helpers
    // ---------------------------------------------------------------------

    private static void toggle(BookEntryScreen screen, SidebarState state) {
        state.open = !state.open;
        if (state.open) {
            state.scroll = 0;
        }
        playClick();
    }

    private static void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private static void openTarget(BookEntryScreen screen, Target target) {
        BookGuiManager manager = BookGuiManager.get();
        if (screen.getBook() != null && screen.getEntry() != null) {
            manager.pushHistory(screen.getBook().getId(), screen.getEntry().getCategoryId(),
                    screen.getEntry().getId(), screen.getCurrentPageNumber());
        }
        manager.openEntry(target.bookId(), target.categoryId(), target.entryId(), target.page());
    }

    @Nullable
    private static Target resolveTarget(BookTaskPage page, TaskSidebar.Entry entry) {
        if (entry.entry == null || entry.entry.isBlank()) {
            return null;
        }
        ResourceLocation bookId;
        if (entry.book != null && !entry.book.isBlank()) {
            bookId = ResourceLocation.tryParse(entry.book.trim());
        } else if (page.getBook() != null) {
            bookId = page.getBook().getId();
        } else {
            bookId = null;
        }
        if (bookId == null) {
            return null;
        }
        Book book = BookDataManager.get().getBook(bookId);
        if (book == null) {
            return null;
        }
        ResourceLocation entryId = resolveRelative(entry.entry, bookId);
        if (entryId == null) {
            return null;
        }
        BookEntry targetEntry = findEntry(book, entryId);
        if (targetEntry == null) {
            return null;
        }
        int pageNumber = Math.max(-1, entry.page);
        if (entry.anchor != null && !entry.anchor.isBlank() && targetEntry instanceof BookContentEntry contentEntry) {
            int anchorPage = contentEntry.getPageNumberForAnchor(entry.anchor.trim());
            if (anchorPage >= 0) {
                pageNumber = anchorPage;
            }
        }
        Component name = Component.translatable(targetEntry.getName());
        return new Target(bookId, targetEntry.getCategoryId(), entryId, pageNumber, name);
    }

    @Nullable
    private static ResourceLocation resolveRelative(String raw, ResourceLocation bookId) {
        if (raw == null) {
            return null;
        }
        String clean = raw.trim();
        if (clean.isEmpty()) {
            return null;
        }
        if (clean.indexOf(':') >= 0) {
            return ResourceLocation.tryParse(clean);
        }
        ResourceLocation parsed = ResourceLocation.tryParse(clean);
        if (parsed == null) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath(bookId.getNamespace(), clean);
    }

    @Nullable
    private static BookEntry findEntry(Book book, ResourceLocation entryId) {
        for (BookCategory category : book.getCategories().values()) {
            BookEntry entry = category.getEntries().get(entryId);
            if (entry != null) {
                return entry;
            }
        }
        return book.getEntry(entryId);
    }

    // ---------------------------------------------------------------------
    // State and layout
    // ---------------------------------------------------------------------

    private static SidebarState getState(BookEntryScreen screen, Displayed displayed) {
        SidebarState state = STATES.computeIfAbsent(screen, ignored -> new SidebarState());
        if (!state.initialized) {
            state.open = displayed.sidebar.openByDefault;
            state.initialized = true;
        }
        if (!displayed.key.equals(state.pageKey)) {
            state.pageKey = displayed.key;
            state.scroll = 0;
            state.contentHeight = 0;
            state.linkHits = new ArrayList<>();
            state.iconHits = new ArrayList<>();
            state.hoveredLink = null;
            state.hoveredIcon = null;
        }
        return state;
    }

    @Nullable
    private static Displayed findDisplayed(BookEntryScreen screen) {
        if (UNLOCKED_PAGES_FIELD == null || OPEN_PAGES_INDEX_FIELD == null) {
            return null;
        }
        try {
            Object pagesValue = UNLOCKED_PAGES_FIELD.get(screen);
            if (!(pagesValue instanceof List<?> pages) || pages.isEmpty()) {
                return null;
            }
            int openIndex = OPEN_PAGES_INDEX_FIELD.getInt(screen);
            if (openIndex < 0 || openIndex >= pages.size()) {
                return null;
            }
            boolean single = screen instanceof BookEntrySinglePageScreen;
            int first = single ? openIndex : openIndex + 1; // prefer the right page when both are task pages
            int second = single ? -1 : openIndex;
            for (int index : new int[]{first, second}) {
                if (index < 0 || index >= pages.size()) {
                    continue;
                }
                BookPage page = (BookPage) pages.get(index);
                if (page instanceof BookTaskPage taskPage) {
                    TaskSidebar sidebar = taskPage.getSidebar();
                    sidebar.normalize();
                    if (!sidebar.isEmpty()) {
                        String entryId = screen.getEntry() == null ? "" : screen.getEntry().getId().toString();
                        String key = entryId + "#" + taskPage.getPageNumber() + ":" + (taskPage.getAnchor() == null ? "" : taskPage.getAnchor());
                        return new Displayed(taskPage, key, sidebar);
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            ModonomiconTasks.LOG.warn("Failed to inspect Modonomicon entry screen pages for task sidebar", e);
        }
        return null;
    }

    private static Layout computeLayout(BookEntryScreen screen) {
        int bookLeft = screen.getBookLeft();
        int bookTop = screen.getBookTop();
        int bookRight = bookLeft + BOOK_WIDTH;

        int available = screen.width - bookRight - 10;
        int panelWidth = Math.min(104, Math.max(72, available));
        int panelX = Math.min(bookRight + 6, screen.width - 4 - panelWidth);
        panelX = Math.max(4, panelX);
        Rect panel = new Rect(panelX, bookTop, panelWidth, BOOK_HEIGHT);

        Rect toggle = new Rect(bookRight - 4, bookTop + 22, 16, 16);
        Rect close = new Rect(panel.x + panel.w - 16, panel.y + 4, 12, 12);
        Rect body = new Rect(panel.x + PADDING, panel.y + HEADER_HEIGHT + 2,
                panel.w - PADDING * 2, panel.h - HEADER_HEIGHT - 7);
        return new Layout(panel, toggle, close, body);
    }

    @Nullable
    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        ModonomiconTasks.LOG.warn("Could not find field '{}' on {}", name, type.getName());
        return null;
    }

    private static boolean inside(double x, double y, Rect rect) {
        return x >= rect.x && x < rect.x + rect.w && y >= rect.y && y < rect.y + rect.h;
    }

    private record Rect(int x, int y, int w, int h) {
    }

    private record Layout(Rect panel, Rect toggle, Rect close, Rect body) {
    }

    private record Displayed(BookTaskPage page, String key, TaskSidebar sidebar) {
    }

    private record Target(ResourceLocation bookId, ResourceLocation categoryId, ResourceLocation entryId, int page,
                          Component displayName) {
    }

    private record LinkHit(Rect rect, TaskSidebar.Entry entry, @Nullable Target target, List<Component> tooltip) {
    }

    private record TooltipHit(Rect rect, List<Component> tooltip) {
    }

    private static final class SidebarState {
        boolean initialized;
        boolean open;
        int scroll;
        int contentHeight;
        String pageKey = "";
        List<LinkHit> linkHits = new ArrayList<>();
        List<TooltipHit> iconHits = new ArrayList<>();
        @Nullable
        LinkHit hoveredLink;
        @Nullable
        TooltipHit hoveredIcon;
    }
}