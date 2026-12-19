package com.xuanfeiboss.modonomicon_tasks.client.editor;

import com.klikli_dev.modonomicon.book.page.BookPage;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.client.ModNetworkClient;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorJson;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskPageData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Main editor browser: pick a book entry on the left, task pages on the right, then add/edit/delete and save+sync.
 */
public class TaskEditorBrowserScreen extends Screen {
    private static final int ROW_HEIGHT = 14;

    private static final int COLOR_ROW_SELECTED = BookEditorTheme.COLOR_ROW_SELECTED;
    private static final int COLOR_ROW_HOVER = BookEditorTheme.COLOR_ROW_HOVER;
    private static final int COLOR_TEXT = BookEditorTheme.COLOR_TEXT;
    private static final int COLOR_MUTED = BookEditorTheme.COLOR_MUTED;
    private static final int COLOR_ACCENT = BookEditorTheme.COLOR_ACCENT;
    private static final int COLOR_ERROR = BookEditorTheme.COLOR_ERROR;
    private static final int COLOR_SUCCESS = BookEditorTheme.COLOR_SUCCESS;

    private BookEditorTheme.Layout layout;
    private int buttonsTop;

    private final TaskEditorClientSession session = TaskEditorClientSession.get();

    private List<TaskEditorClientSession.EntryRef> entries = new ArrayList<>();
    private final List<PageRow> pageRows = new ArrayList<>();
    private int selectedEntryIndex = -1;
    private int selectedPageIndex = -1;
    private int entryScroll;
    private int pageScroll;

    private Button newButton;
    private Button editButton;
    private Button deleteButton;
    private Button restoreButton;
    private Button saveButton;
    private Button closeButton;

    private Component statusMessage;
    private boolean statusError;

    public TaskEditorBrowserScreen() {
        super(Component.translatable("editor.modonomicon_tasks.browser.title"));
    }

    @Override
    protected void init() {
        super.init();
        this.entries = TaskEditorClientSession.entries();
        this.selectedEntryIndex = this.resolveInitialEntry();
        this.rebuildPageRows();
        this.resolveInitialPage();

        this.layout = BookEditorTheme.layoutFor(this.width, this.height);
        int rx = this.rightPanelX();
        int rw = this.rightPanelWidth();
        int bh = 15;
        int gap = 3;
        int bw = (rw - gap * 2) / 3;
        int row2Y = this.layout.pageBottom() - bh - 2;
        int row1Y = row2Y - bh - gap;
        this.buttonsTop = row1Y;
        this.newButton = new BookEditorButton(rx, row1Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.new_page"), b -> this.createNewPage());
        this.editButton = new BookEditorButton(rx + bw + gap, row1Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.edit_page"), b -> this.editSelectedPage());
        this.deleteButton = new BookEditorButton(rx + (bw + gap) * 2, row1Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.delete_page"), b -> this.deleteSelectedPage());
        this.restoreButton = new BookEditorButton(rx, row2Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.restore_page"), b -> this.restoreSelectedPage());
        this.saveButton = new BookEditorButton(rx + bw + gap, row2Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.save_sync"), b -> this.saveAndSync(), true);
        this.closeButton = new BookEditorButton(rx + (bw + gap) * 2, row2Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.close"), b -> this.onClose());
        this.addRenderableWidget(this.newButton);
        this.addRenderableWidget(this.editButton);
        this.addRenderableWidget(this.deleteButton);
        this.addRenderableWidget(this.restoreButton);
        this.addRenderableWidget(this.saveButton);
        this.addRenderableWidget(this.closeButton);

        String serverError = this.session.getLastServerError();
        if (!serverError.isEmpty() && this.statusMessage == null) {
            this.statusMessage = Component.literal(serverError);
            this.statusError = true;
            this.session.setLastServerError("");
        }
        this.refreshButtons();
    }

    private int resolveInitialEntry() {
        if (this.entries.isEmpty()) {
            return -1;
        }
        String lastEntryId = this.session.getLastEntryId();
        String lastBookId = this.session.getLastBookId();
        for (int i = 0; i < this.entries.size(); i++) {
            TaskEditorClientSession.EntryRef ref = this.entries.get(i);
            if (ref.entry().getId().toString().equals(lastEntryId)
                    && (lastBookId.isEmpty() || ref.book().getId().toString().equals(lastBookId))) {
                return i;
            }
        }
        return 0;
    }

    private void resolveInitialPage() {
        this.selectedPageIndex = -1;
        String wanted = this.session.getSelectedPageId();
        if (!wanted.isEmpty()) {
            for (int i = 0; i < this.pageRows.size(); i++) {
                PageRow row = this.pageRows.get(i);
                if (wanted.equals(row.editorId)) {
                    this.selectedPageIndex = i;
                    break;
                }
            }
        }
        if (this.selectedPageIndex < 0 && !this.pageRows.isEmpty()) {
            for (int i = 0; i < this.pageRows.size(); i++) {
                if (this.pageRows.get(i).taskPage && !this.pageRows.get(i).tombstone) {
                    this.selectedPageIndex = i;
                    break;
                }
            }
            if (this.selectedPageIndex < 0) {
                this.selectedPageIndex = 0;
            }
        }
        this.ensureSelectedPageVisible();
    }

    @Nullable
    private TaskEditorClientSession.EntryRef currentEntry() {
        if (this.selectedEntryIndex < 0 || this.selectedEntryIndex >= this.entries.size()) {
            return null;
        }
        return this.entries.get(this.selectedEntryIndex);
    }

    private void rebuildPageRows() {
        this.pageRows.clear();
        TaskEditorClientSession.EntryRef ref = this.currentEntry();
        if (ref == null) {
            return;
        }
        String entryId = ref.entry().getId().toString();
        List<BookPage> pages = ref.entry().getPages();
        Set<String> seen = new HashSet<>();

        for (int i = 0; i < pages.size(); i++) {
            BookPage page = pages.get(i);
            if (page instanceof BookTaskPage taskPage) {
                String editorId = taskPage.effectiveEditorId(i);
                seen.add(editorId);
                boolean custom = taskPage.isCustom();
                TaskPageData override = this.session.findOverride(entryId, editorId);
                if (custom && override != null && override.removed) {
                    continue;
                }
                boolean tombstone = !custom && override != null && override.removed;
                this.pageRows.add(PageRow.task(editorId, i, taskPage, override, custom, tombstone));
            } else {
                this.pageRows.add(PageRow.nonTask(page));
            }
        }

        for (TaskPageData override : this.session.overrides()) {
            if (!entryId.equals(override.entryId) || seen.contains(override.editorId)) {
                continue;
            }
            if (override.custom) {
                if (!override.removed) {
                    // New page created in this editor session; appears after save + sync as a live page.
                    this.pageRows.add(PageRow.task(override.editorId, -1, null, override, true, false));
                }
            } else {
                // Original page that was removed (or restored) in a previous save and is not in the live entry right now.
                this.pageRows.add(PageRow.task(override.editorId, -1, null, override, false, override.removed));
            }
        }

        if (this.selectedPageIndex >= this.pageRows.size()) {
            this.selectedPageIndex = this.pageRows.size() - 1;
        }
        this.clampScroll();
    }

    @Nullable
    private PageRow selectedRow() {
        if (this.selectedPageIndex < 0 || this.selectedPageIndex >= this.pageRows.size()) {
            return null;
        }
        return this.pageRows.get(this.selectedPageIndex);
    }

    // ---------------------------------------------------------------------
    // Actions
    // ---------------------------------------------------------------------

    private void createNewPage() {
        TaskEditorClientSession.EntryRef ref = this.currentEntry();
        if (ref == null) {
            this.setStatus(Component.translatable("editor.modonomicon_tasks.error.no_entry_selected"), true);
            return;
        }
        String entryId = ref.entry().getId().toString();
        TaskPageData draft = new TaskPageData();
        draft.entryId = entryId;
        draft.editorId = this.session.generateEditorId(entryId);
        draft.custom = true;
        draft.removed = false;
        draft.title = "";
        draft.text = "";
        draft.unlockType = "none";
        draft.tasks = new ArrayList<>();
        this.session.setLastLocation(ref.book().getId().toString(), entryId);
        this.minecraft.setScreen(new TaskPageEditScreen(draft, 0));
    }

    private void editSelectedPage() {
        PageRow row = this.selectedRow();
        TaskEditorClientSession.EntryRef ref = this.currentEntry();
        if (row == null || ref == null || !row.taskPage || row.tombstone) {
            return;
        }
        String entryId = ref.entry().getId().toString();
        TaskPageData draft = this.draftForRow(row, entryId);
        if (draft == null) {
            this.setStatus(Component.translatable("editor.modonomicon_tasks.error.page_not_found", row.editorId == null ? "" : row.editorId), true);
            return;
        }
        this.session.setLastLocation(ref.book().getId().toString(), entryId);
        this.session.setSelectedPageId(row.editorId);
        this.minecraft.setScreen(new TaskPageEditScreen(draft, 0));
    }

    @Nullable
    private TaskPageData draftForRow(PageRow row, String entryId) {
        if (row.override != null) {
            return row.override.copy();
        }
        if (row.livePage != null) {
            return TaskPageData.fromPage(entryId, row.livePage, row.liveIndex);
        }
        return null;
    }

    private void deleteSelectedPage() {
        PageRow row = this.selectedRow();
        TaskEditorClientSession.EntryRef ref = this.currentEntry();
        if (row == null || ref == null || !row.taskPage || row.tombstone) {
            return;
        }
        String entryId = ref.entry().getId().toString();
        TaskPageData current = this.draftForRow(row, entryId);
        this.session.deletePage(entryId, row.editorId, row.custom, current);
        this.session.setSelectedPageId(row.editorId);
        this.rebuildPageRows();
        this.resolveSelectedById(row.editorId);
        this.setStatus(Component.translatable("editor.modonomicon_tasks.status.page_deleted"), false);
        this.refreshButtons();
    }

    private void restoreSelectedPage() {
        PageRow row = this.selectedRow();
        TaskEditorClientSession.EntryRef ref = this.currentEntry();
        if (row == null || ref == null || row.editorId == null || row.custom) {
            return;
        }
        this.session.restorePage(ref.entry().getId().toString(), row.editorId);
        this.rebuildPageRows();
        this.resolveSelectedById(row.editorId);
        this.setStatus(Component.translatable("editor.modonomicon_tasks.status.page_restored"), false);
        this.refreshButtons();
    }

    private void resolveSelectedById(String editorId) {
        for (int i = 0; i < this.pageRows.size(); i++) {
            if (editorId.equals(this.pageRows.get(i).editorId)) {
                this.selectedPageIndex = i;
                break;
            }
        }
        this.ensureSelectedPageVisible();
    }

    private void saveAndSync() {
        if (this.session.isAwaitingSave()) {
            return;
        }
        TaskEditorClientSession.EntryRef ref = this.currentEntry();
        String focusEntry = ref == null ? "" : ref.entry().getId().toString();
        for (TaskPageData page : this.session.overrides()) {
            if (page.removed) {
                continue;
            }
            Component error = page.validate();
            if (error != null) {
                this.setStatus(error, true);
                return;
            }
        }
        if (ref != null) {
            this.session.setLastLocation(ref.book().getId().toString(), focusEntry);
            PageRow row = this.selectedRow();
            if (row != null && row.editorId != null) {
                this.session.setSelectedPageId(row.editorId);
            }
        }
        this.session.setAwaitingSave(true);
        this.session.setLastServerError("");
        this.setStatus(Component.translatable("editor.modonomicon_tasks.status.saving"), false);
        ModNetworkClient.saveOverrides(TaskEditorJson.toJson(this.session.snapshot()), focusEntry);
        this.refreshButtons();
    }

    public void onServerResponse(boolean success, Component message) {
        this.session.setAwaitingSave(false);
        if (!success) {
            this.setStatus(message == null ? Component.translatable("editor.modonomicon_tasks.error.save_failed") : message, true);
        }
        this.refreshButtons();
    }

    private void setStatus(Component message, boolean error) {
        this.statusMessage = message;
        this.statusError = error;
    }

    private void refreshButtons() {
        boolean awaiting = this.session.isAwaitingSave();
        PageRow row = this.selectedRow();
        if (this.saveButton != null) {
            this.saveButton.active = !awaiting;
        }
        if (this.closeButton != null) {
            this.closeButton.active = !awaiting;
        }
        if (this.newButton != null) {
            this.newButton.active = !awaiting && this.currentEntry() != null;
        }
        if (this.editButton != null) {
            this.editButton.active = !awaiting && row != null && row.taskPage && !row.tombstone;
        }
        if (this.deleteButton != null) {
            this.deleteButton.active = !awaiting && row != null && row.taskPage && !row.tombstone;
        }
        if (this.restoreButton != null) {
            this.restoreButton.active = !awaiting && row != null && row.taskPage && !row.custom && row.tombstone && row.editorId != null;
        }
    }

    // ---------------------------------------------------------------------
    // Layout
    // ---------------------------------------------------------------------

    private int leftPanelX() {
        return this.layout.leftPageX();
    }

    private int leftPanelWidth() {
        return this.layout.leftPageWidth();
    }

    private int rightPanelX() {
        return this.layout.rightPageX();
    }

    private int rightPanelWidth() {
        return this.layout.rightPageWidth();
    }

    private int listTop() {
        return this.layout.pageTop() + 30;
    }

    private int listBottom() {
        return this.buttonsTop - 4;
    }

    private int visibleRows() {
        return Math.max(1, (this.listBottom() - this.listTop()) / ROW_HEIGHT);
    }

    private void clampScroll() {
        int rows = this.visibleRows();
        this.entryScroll = Mth.clamp(this.entryScroll, 0, Math.max(0, this.entries.size() - rows));
        this.pageScroll = Mth.clamp(this.pageScroll, 0, Math.max(0, this.pageRows.size() - rows));
    }

    private void ensureSelectedPageVisible() {
        int rows = this.visibleRows();
        if (this.selectedPageIndex < 0) {
            return;
        }
        if (this.selectedPageIndex < this.pageScroll) {
            this.pageScroll = this.selectedPageIndex;
        } else if (this.selectedPageIndex >= this.pageScroll + rows) {
            this.pageScroll = this.selectedPageIndex - rows + 1;
        }
        this.clampScroll();
    }

    // ---------------------------------------------------------------------
    // Rendering
    // ---------------------------------------------------------------------

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        BookEditorTheme.renderBook(guiGraphics, this.layout);

        int lx = this.leftPanelX();
        int lw = this.leftPanelWidth();
        int rx = this.rightPanelX();
        int rw = this.rightPanelWidth();

        BookEditorTheme.drawPageTitle(guiGraphics, this.font, this.layout, true,
                Component.translatable("editor.modonomicon_tasks.browser.title"));
        BookEditorTheme.drawClipped(guiGraphics, this.font,
                Component.translatable("editor.modonomicon_tasks.browser.entries").getString(),
                lx, this.layout.pageTop() + 19, lw, COLOR_ACCENT);

        guiGraphics.enableScissor(lx, this.listTop(), lx + lw, this.listBottom());
        if (this.entries.isEmpty()) {
            BookEditorTheme.drawClipped(guiGraphics, this.font,
                    Component.translatable("editor.modonomicon_tasks.browser.no_entries").getString(),
                    lx, this.listTop() + 4, lw, COLOR_MUTED);
        }
        for (int row = 0; row < this.visibleRows(); row++) {
            int index = this.entryScroll + row;
            if (index >= this.entries.size()) {
                break;
            }
            int y = this.listTop() + row * ROW_HEIGHT;
            boolean selected = index == this.selectedEntryIndex;
            boolean hovered = mouseX >= lx && mouseX < lx + lw && mouseY >= y && mouseY < y + ROW_HEIGHT - 1;
            if (selected) {
                guiGraphics.fill(lx, y, lx + lw, y + ROW_HEIGHT - 1, COLOR_ROW_SELECTED);
                guiGraphics.fill(lx, y, lx + 2, y + ROW_HEIGHT - 1, COLOR_ACCENT);
            } else if (hovered) {
                guiGraphics.fill(lx, y, lx + lw, y + ROW_HEIGHT - 1, COLOR_ROW_HOVER);
            }
            TaskEditorClientSession.EntryRef ref = this.entries.get(index);
            String bookPart = ref.book().getId().getPath();
            String label = bookPart + " / " + TaskEditorClientSession.entryName(ref);
            BookEditorTheme.drawClipped(guiGraphics, this.font, label, lx + 5, y + 3, lw - 8,
                    selected ? COLOR_TEXT : COLOR_MUTED);
        }
        guiGraphics.disableScissor();

        TaskEditorClientSession.EntryRef current = this.currentEntry();
        String entryHeader;
        if (current == null) {
            entryHeader = Component.translatable("editor.modonomicon_tasks.browser.no_entry_selected").getString();
        } else {
            entryHeader = Component.translatable("editor.modonomicon_tasks.browser.pages_of",
                    TaskEditorClientSession.entryName(current)).getString();
        }
        BookEditorTheme.drawPageTitle(guiGraphics, this.font, this.layout, false, Component.literal(entryHeader));
        BookEditorTheme.drawClipped(guiGraphics, this.font,
                Component.translatable("editor.modonomicon_tasks.browser.hint").getString(),
                rx, this.layout.pageTop() + 19, rw, COLOR_MUTED);

        guiGraphics.enableScissor(rx, this.listTop(), rx + rw, this.listBottom());
        if (this.pageRows.isEmpty()) {
            BookEditorTheme.drawClipped(guiGraphics, this.font,
                    Component.translatable("editor.modonomicon_tasks.browser.no_pages").getString(),
                    rx, this.listTop() + 4, rw, COLOR_MUTED);
        }
        for (int row = 0; row < this.visibleRows(); row++) {
            int index = this.pageScroll + row;
            if (index >= this.pageRows.size()) {
                break;
            }
            int y = this.listTop() + row * ROW_HEIGHT;
            boolean selected = index == this.selectedPageIndex;
            boolean hovered = mouseX >= rx && mouseX < rx + rw && mouseY >= y && mouseY < y + ROW_HEIGHT - 1;
            if (selected) {
                guiGraphics.fill(rx, y, rx + rw, y + ROW_HEIGHT - 1, COLOR_ROW_SELECTED);
                guiGraphics.fill(rx, y, rx + 2, y + ROW_HEIGHT - 1, COLOR_ACCENT);
            } else if (hovered) {
                guiGraphics.fill(rx, y, rx + rw, y + ROW_HEIGHT - 1, COLOR_ROW_HOVER);
            }
            PageRow pageRow = this.pageRows.get(index);
            String label;
            String tag;
            int color;
            if (!pageRow.taskPage) {
                String anchor = pageRow.rawPage != null && pageRow.rawPage.getAnchor() != null && !pageRow.rawPage.getAnchor().isBlank()
                        ? " (" + pageRow.rawPage.getAnchor() + ")" : "";
                label = Component.translatable("editor.modonomicon_tasks.browser.non_task_page").getString() + anchor;
                tag = "";
                color = COLOR_MUTED;
            } else {
                label = this.pageLabel(pageRow);
                tag = this.pageTag(pageRow);
                color = pageRow.tombstone ? COLOR_MUTED : (pageRow.override != null ? COLOR_ACCENT : COLOR_TEXT);
            }
            int tagWidth = tag.isEmpty() ? 0 : this.font.width(tag) + 4;
            String clipped = this.font.plainSubstrByWidth(label, Math.max(10, rw - 12 - tagWidth));
            guiGraphics.drawString(this.font, clipped, rx + 5, y + 3, color, false);
            if (!tag.isEmpty()) {
                guiGraphics.drawString(this.font, tag, rx + rw - 3 - this.font.width(tag), y + 3, color, false);
            }
        }
        guiGraphics.disableScissor();

        BookEditorTheme.renderWidgets(this, guiGraphics, mouseX, mouseY, partialTick);

        int statusY = this.layout.pageBottom() - 11;
        if (this.statusMessage != null) {
            BookEditorTheme.drawClipped(guiGraphics, this.font, this.statusMessage.getString(),
                    lx, statusY, lw, this.statusError ? COLOR_ERROR : COLOR_SUCCESS);
        } else if (this.session.isAwaitingSave()) {
            BookEditorTheme.drawClipped(guiGraphics, this.font,
                    Component.translatable("editor.modonomicon_tasks.status.saving").getString(),
                    lx, statusY, lw, COLOR_SUCCESS);
        }
    }

    private String pageLabel(PageRow row) {
        String title;
        if (row.override != null && !row.tombstone) {
            title = row.override.title == null || row.override.title.isBlank()
                    ? Component.translatable("editor.modonomicon_tasks.untitled_page").getString() : row.override.title;
        } else if (row.livePage != null) {
            title = TaskEditorClientSession.pageTitle(row.livePage);
        } else if (row.override != null) {
            title = row.override.title == null || row.override.title.isBlank()
                    ? Component.translatable("editor.modonomicon_tasks.untitled_page").getString() : row.override.title;
        } else {
            title = Component.translatable("editor.modonomicon_tasks.untitled_page").getString();
        }
        if (row.taskPage) {
            int count = row.override != null && !row.tombstone ? row.override.tasks.size()
                    : (row.livePage != null ? row.livePage.getTasks().size() : 0);
            title = title + " [" + count + "]";
        }
        return title;
    }

    private String pageTag(PageRow row) {
        if (!row.taskPage) {
            return "";
        }
        if (row.tombstone) {
            return Component.translatable("editor.modonomicon_tasks.tag.deleted").getString();
        }
        if (row.custom) {
            return Component.translatable("editor.modonomicon_tasks.tag.custom").getString();
        }
        if (row.override != null) {
            if (row.livePage == null) {
                return Component.translatable("editor.modonomicon_tasks.tag.pending_restore").getString();
            }
            return Component.translatable("editor.modonomicon_tasks.tag.modified").getString();
        }
        return "";
    }

    // ---------------------------------------------------------------------
    // Input
    // ---------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button != 0) {
            return false;
        }
        int lx = this.leftPanelX();
        int lw = this.leftPanelWidth();
        if (mouseX >= lx && mouseX < lx + lw && mouseY >= this.listTop() && mouseY < this.listBottom()) {
            int row = (int) ((mouseY - this.listTop()) / ROW_HEIGHT);
            int index = this.entryScroll + row;
            if (index >= 0 && index < this.entries.size()) {
                if (index != this.selectedEntryIndex) {
                    this.selectedEntryIndex = index;
                    this.session.setLastLocation(this.entries.get(index).book().getId().toString(),
                            this.entries.get(index).entry().getId().toString());
                    this.session.setSelectedPageId("");
                    this.selectedPageIndex = -1;
                    this.pageScroll = 0;
                    this.rebuildPageRows();
                    this.resolveInitialPage();
                }
                this.refreshButtons();
                return true;
            }
        }
        int rx = this.rightPanelX();
        int rw = this.rightPanelWidth();
        if (mouseX >= rx && mouseX < rx + rw && mouseY >= this.listTop() && mouseY < this.listBottom()) {
            int row = (int) ((mouseY - this.listTop()) / ROW_HEIGHT);
            int index = this.pageScroll + row;
            if (index >= 0 && index < this.pageRows.size()) {
                this.selectedPageIndex = index;
                PageRow pageRow = this.pageRows.get(index);
                if (pageRow.editorId != null) {
                    this.session.setSelectedPageId(pageRow.editorId);
                }
                if (button == 0 && pageRow.taskPage && !pageRow.tombstone && this.lastClickPageIndex == index && System.currentTimeMillis() - this.lastClickTime < 350L) {
                    this.editSelectedPage();
                }
                this.lastClickPageIndex = index;
                this.lastClickTime = System.currentTimeMillis();
                this.refreshButtons();
                return true;
            }
        }
        return false;
    }

    private int lastClickPageIndex = -1;
    private long lastClickTime;

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseY >= listTop() && mouseY < this.listBottom()) {
            int delta = scrollY > 0 ? -1 : 1;
            int lx = this.leftPanelX();
            if (mouseX >= lx && mouseX < lx + this.leftPanelWidth()) {
                this.entryScroll = Mth.clamp(this.entryScroll + delta, 0, Math.max(0, this.entries.size() - this.visibleRows()));
                return true;
            }
            int rx = this.rightPanelX();
            if (mouseX >= rx && mouseX < rx + this.rightPanelWidth()) {
                this.pageScroll = Mth.clamp(this.pageScroll + delta, 0, Math.max(0, this.pageRows.size() - this.visibleRows()));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class PageRow {
        final boolean taskPage;
        final String editorId;
        final int liveIndex;
        final BookTaskPage livePage;
        final BookPage rawPage;
        final TaskPageData override;
        final boolean custom;
        final boolean tombstone;

        private PageRow(boolean taskPage, String editorId, int liveIndex, BookTaskPage livePage, BookPage rawPage,
                        TaskPageData override, boolean custom, boolean tombstone) {
            this.taskPage = taskPage;
            this.editorId = editorId;
            this.liveIndex = liveIndex;
            this.livePage = livePage;
            this.rawPage = rawPage;
            this.override = override;
            this.custom = custom;
            this.tombstone = tombstone;
        }

        static PageRow task(String editorId, int liveIndex, @Nullable BookTaskPage livePage, @Nullable TaskPageData override,
                            boolean custom, boolean tombstone) {
            return new PageRow(true, editorId, liveIndex, livePage, null, override, custom, tombstone);
        }

        static PageRow nonTask(BookPage rawPage) {
            return new PageRow(false, null, -1, null, rawPage, null, false, false);
        }
    }
}