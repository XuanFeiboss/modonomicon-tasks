package com.xuanfeiboss.modonomicon_tasks.client.editor;

import com.xuanfeiboss.modonomicon_tasks.editor.TaskData;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskPageData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Page-level editor for a single task board page: title, intro text, page unlock condition and its task list.
 */
public class TaskPageEditScreen extends Screen {
    private static final int FIELD_ROW_HEIGHT = 24;
    private static final int LIST_ROW_HEIGHT = 16;

    private static final int COLOR_ROW_SELECTED = BookEditorTheme.COLOR_ROW_SELECTED;
    private static final int COLOR_ROW_HOVER = BookEditorTheme.COLOR_ROW_HOVER;
    private static final int COLOR_TEXT = BookEditorTheme.COLOR_TEXT;
    private static final int COLOR_MUTED = BookEditorTheme.COLOR_MUTED;
    private static final int COLOR_ACCENT = BookEditorTheme.COLOR_ACCENT;
    private static final int COLOR_ERROR = BookEditorTheme.COLOR_ERROR;
    private static final int COLOR_SUCCESS = BookEditorTheme.COLOR_SUCCESS;

    private BookEditorTheme.Layout layout;
    private int fieldsTop;
    private int fieldX;
    private int buttonsTop;

    private static final String[] UNLOCK_TYPES = {"none", "task_completed", "all_tasks", "any_tasks", "advancement", "kjs"};
    private static final String[] UNLOCK_KEYS = {
            "editor.modonomicon_tasks.unlock.none",
            "editor.modonomicon_tasks.unlock.task_completed",
            "editor.modonomicon_tasks.unlock.all_tasks",
            "editor.modonomicon_tasks.unlock.any_tasks",
            "editor.modonomicon_tasks.unlock.advancement",
            "editor.modonomicon_tasks.unlock.kjs"
    };

    private final TaskEditorClientSession session = TaskEditorClientSession.get();
    private final TaskPageData draft;
    private int selectedTaskIndex;
    private int taskScroll;

    private EditBox titleBox;
    private EditBox textBox;
    private EditBox unlockValueBox;
    private Button unlockTypeButton;
    private Button editTaskButton;
    private Button deleteTaskButton;
    private Button moveUpButton;
    private Button moveDownButton;

    private Component statusMessage;
    private boolean statusError;

    public TaskPageEditScreen(TaskPageData draft, int selectedTaskIndex) {
        super(Component.translatable("editor.modonomicon_tasks.page_editor.title"));
        this.draft = draft;
        this.selectedTaskIndex = selectedTaskIndex;
    }

    public TaskPageEditScreen(TaskPageData draft) {
        this(draft, 0);
    }

    @Override
    protected void init() {
        super.init();
        this.layout = BookEditorTheme.layoutFor(this.width, this.height);
        this.fieldsTop = this.layout.pageTop() + 34;
        int labelW = Math.max(50, Math.min(66, this.layout.leftPageWidth() / 4));
        this.fieldX = this.layout.leftPageX() + labelW;
        int fieldW = this.layout.leftPageWidth() - labelW;

        this.titleBox = new BookEditorEditBox(this.font, this.fieldX, this.fieldY(0), fieldW, 16,
                Component.translatable("editor.modonomicon_tasks.hint.page_title"));
        this.titleBox.setMaxLength(256);
        this.titleBox.setValue(this.draft.title == null ? "" : this.draft.title);
        this.addRenderableWidget(this.titleBox);

        this.textBox = new BookEditorEditBox(this.font, this.fieldX, this.fieldY(1), fieldW, 16,
                Component.translatable("editor.modonomicon_tasks.hint.page_text"));
        this.textBox.setMaxLength(2048);
        this.textBox.setValue(this.draft.text == null ? "" : this.draft.text);
        this.addRenderableWidget(this.textBox);

        this.unlockTypeButton = new BookEditorButton(this.fieldX, this.fieldY(2), Math.min(150, fieldW), 16,
                this.unlockLabel(), b -> {
                    this.syncFromWidgets();
                    this.draft.unlockType = this.nextUnlockType(this.draft.unlockType);
                    b.setMessage(this.unlockLabel());
                    this.updateFieldState();
                });
        this.addRenderableWidget(this.unlockTypeButton);

        this.unlockValueBox = new BookEditorEditBox(this.font, this.fieldX, this.fieldY(3), fieldW, 16,
                Component.translatable("editor.modonomicon_tasks.hint.page_unlock_value"));
        this.unlockValueBox.setMaxLength(512);
        this.unlockValueBox.setValue(this.draft.unlockValue == null ? "" : this.draft.unlockValue);
        this.addRenderableWidget(this.unlockValueBox);
        this.updateFieldState();

        int rx = this.layout.rightPageX();
        int rw = this.layout.rightPageWidth();
        int bh = 15;
        int gap = 3;
        int row3Y = this.layout.pageBottom() - bh - 2;
        int row2Y = row3Y - bh - gap;
        int row1Y = row2Y - bh - gap;
        this.buttonsTop = row1Y;

        int bw3 = (rw - gap * 2) / 3;
        this.addRenderableWidget(new BookEditorButton(rx, row1Y, bw3, bh,
                Component.translatable("editor.modonomicon_tasks.button.new_task"), b -> this.createTask()));
        this.editTaskButton = new BookEditorButton(rx + bw3 + gap, row1Y, bw3, bh,
                Component.translatable("editor.modonomicon_tasks.button.edit_task"), b -> this.editSelectedTask());
        this.addRenderableWidget(this.editTaskButton);
        this.deleteTaskButton = new BookEditorButton(rx + (bw3 + gap) * 2, row1Y, bw3, bh,
                Component.translatable("editor.modonomicon_tasks.button.delete_task"), b -> this.deleteSelectedTask());
        this.addRenderableWidget(this.deleteTaskButton);

        int bw2 = (rw - gap) / 2;
        this.moveUpButton = new BookEditorButton(rx, row2Y, bw2, bh,
                Component.translatable("editor.modonomicon_tasks.button.move_up"), b -> this.moveSelectedTask(-1));
        this.addRenderableWidget(this.moveUpButton);
        this.moveDownButton = new BookEditorButton(rx + bw2 + gap, row2Y, bw2, bh,
                Component.translatable("editor.modonomicon_tasks.button.move_down"), b -> this.moveSelectedTask(1));
        this.addRenderableWidget(this.moveDownButton);

        this.addRenderableWidget(new BookEditorButton(rx, row3Y, bw2, bh,
                Component.translatable("editor.modonomicon_tasks.button.back"), b -> this.backToBrowser()));
        this.addRenderableWidget(new BookEditorButton(rx + bw2 + gap, row3Y, bw2, bh,
                Component.translatable("editor.modonomicon_tasks.button.save_page"), b -> this.savePage(), true));

        this.clampTaskSelection();
        this.refreshTaskButtons();
    }

    private int fieldY(int row) {
        return this.fieldsTop + row * FIELD_ROW_HEIGHT;
    }

    private String nextUnlockType(String current) {
        String value = current == null || current.isBlank() ? "none" : current;
        for (int i = 0; i < UNLOCK_TYPES.length; i++) {
            if (UNLOCK_TYPES[i].equals(value)) {
                return UNLOCK_TYPES[(i + 1) % UNLOCK_TYPES.length];
            }
        }
        return "none";
    }

    private Component unlockLabel() {
        String type = this.draft.unlockType == null || this.draft.unlockType.isBlank() ? "none" : this.draft.unlockType;
        for (int i = 0; i < UNLOCK_TYPES.length; i++) {
            if (UNLOCK_TYPES[i].equals(type)) {
                return Component.translatable(UNLOCK_KEYS[i]);
            }
        }
        return Component.translatable(UNLOCK_KEYS[0]);
    }

    private void updateFieldState() {
        boolean needsValue = this.draft.unlockType != null && !"none".equals(this.draft.unlockType) && !this.draft.unlockType.isBlank();
        if (this.unlockValueBox != null) {
            this.unlockValueBox.active = needsValue;
            this.unlockValueBox.setVisible(true);
        }
    }

    private void syncFromWidgets() {
        if (this.titleBox != null) {
            this.draft.title = this.titleBox.getValue();
        }
        if (this.textBox != null) {
            this.draft.text = this.textBox.getValue();
        }
        if (this.unlockValueBox != null) {
            this.draft.unlockValue = this.unlockValueBox.getValue();
        }
    }

    private void backToBrowser() {
        this.session.setSelectedPageId(this.draft.editorId);
        this.minecraft.setScreen(new TaskEditorBrowserScreen());
    }

    private void savePage() {
        this.syncFromWidgets();
        Component error = this.draft.validate();
        if (error != null) {
            this.setStatus(error, true);
            return;
        }
        this.session.putOverride(this.draft);
        this.session.setSelectedPageId(this.draft.editorId);
        String bookId = this.findBookId(this.draft.entryId);
        if (!bookId.isEmpty()) {
            this.session.setLastLocation(bookId, this.draft.entryId);
        }
        this.minecraft.setScreen(new TaskEditorBrowserScreen());
    }

    private String findBookId(String entryId) {
        for (TaskEditorClientSession.EntryRef ref : TaskEditorClientSession.entries()) {
            if (ref.entry().getId().toString().equals(entryId)) {
                return ref.book().getId().toString();
            }
        }
        return "";
    }

    // ---------------------------------------------------------------------
    // Task list actions
    // ---------------------------------------------------------------------

    private int listTop() {
        return this.layout.pageTop() + 32;
    }

    private int listBottom() {
        return this.buttonsTop - 4;
    }

    private int visibleTaskRows() {
        return Math.max(1, (this.listBottom() - this.listTop()) / LIST_ROW_HEIGHT);
    }

    private void clampTaskSelection() {
        if (this.draft.tasks == null) {
            this.draft.tasks = new java.util.ArrayList<>();
        }
        if (this.selectedTaskIndex >= this.draft.tasks.size()) {
            this.selectedTaskIndex = this.draft.tasks.size() - 1;
        }
        if (this.selectedTaskIndex < 0 && !this.draft.tasks.isEmpty()) {
            this.selectedTaskIndex = 0;
        }
        int rows = this.visibleTaskRows();
        if (this.selectedTaskIndex >= 0) {
            if (this.selectedTaskIndex < this.taskScroll) {
                this.taskScroll = this.selectedTaskIndex;
            } else if (this.selectedTaskIndex >= this.taskScroll + rows) {
                this.taskScroll = this.selectedTaskIndex - rows + 1;
            }
        }
        this.taskScroll = Mth.clamp(this.taskScroll, 0, Math.max(0, this.draft.tasks.size() - rows));
    }

    private void refreshTaskButtons() {
        boolean hasSelection = this.selectedTaskIndex >= 0 && this.selectedTaskIndex < this.draft.tasks.size();
        if (this.editTaskButton != null) {
            this.editTaskButton.active = hasSelection;
        }
        if (this.deleteTaskButton != null) {
            this.deleteTaskButton.active = hasSelection;
        }
        if (this.moveUpButton != null) {
            this.moveUpButton.active = hasSelection && this.selectedTaskIndex > 0;
        }
        if (this.moveDownButton != null) {
            this.moveDownButton.active = hasSelection && this.selectedTaskIndex < this.draft.tasks.size() - 1;
        }
    }

    private String nextTaskId() {
        Set<String> existing = new HashSet<>();
        for (TaskData task : this.draft.tasks) {
            existing.add(task.id == null ? "" : task.id.trim());
        }
        int index = this.draft.tasks.size() + 1;
        String candidate = "task_" + index;
        while (existing.contains(candidate)) {
            index++;
            candidate = "task_" + index;
        }
        return candidate;
    }

    private void createTask() {
        this.syncFromWidgets();
        TaskData task = new TaskData();
        task.id = this.nextTaskId();
        task.title = "";
        task.description = "";
        task.iconItem = "";
        task.hasSubmit = false;
        task.autoType = "none";
        this.openTaskEditor(task, -1);
    }

    private void editSelectedTask() {
        if (this.selectedTaskIndex < 0 || this.selectedTaskIndex >= this.draft.tasks.size()) {
            return;
        }
        this.syncFromWidgets();
        TaskData task = this.draft.tasks.get(this.selectedTaskIndex).copy();
        this.openTaskEditor(task, this.selectedTaskIndex);
    }

    private void openTaskEditor(TaskData task, int index) {
        this.minecraft.setScreen(new TaskEditScreen(this.draft, task, index, this.selectedTaskIndex));
    }

    private void deleteSelectedTask() {
        if (this.selectedTaskIndex < 0 || this.selectedTaskIndex >= this.draft.tasks.size()) {
            return;
        }
        this.draft.tasks.remove(this.selectedTaskIndex);
        if (this.selectedTaskIndex >= this.draft.tasks.size()) {
            this.selectedTaskIndex = this.draft.tasks.size() - 1;
        }
        this.clampTaskSelection();
        this.refreshTaskButtons();
        this.setStatus(Component.translatable("editor.modonomicon_tasks.status.task_deleted"), false);
    }

    private void moveSelectedTask(int direction) {
        int target = this.selectedTaskIndex + direction;
        if (this.selectedTaskIndex < 0 || target < 0 || target >= this.draft.tasks.size()) {
            return;
        }
        TaskData moved = this.draft.tasks.remove(this.selectedTaskIndex);
        this.draft.tasks.add(target, moved);
        this.selectedTaskIndex = target;
        this.clampTaskSelection();
        this.refreshTaskButtons();
        this.setStatus(Component.translatable("editor.modonomicon_tasks.status.task_reordered"), false);
    }

    private void setStatus(Component message, boolean error) {
        this.statusMessage = message;
        this.statusError = error;
    }

    // ---------------------------------------------------------------------
    // Rendering
    // ---------------------------------------------------------------------

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        BookEditorTheme.renderBook(guiGraphics, this.layout);

        int lx = this.layout.leftPageX();
        int lw = this.layout.leftPageWidth();
        int rx = this.layout.rightPageX();
        int rw = this.layout.rightPageWidth();

        BookEditorTheme.drawPageTitle(guiGraphics, this.font, this.layout, true,
                Component.translatable("editor.modonomicon_tasks.page_editor.title"));

        String meta = this.draft.custom ? Component.translatable("editor.modonomicon_tasks.tag.custom").getString() : this.draft.editorId;
        String metaText = this.draft.entryId + " · " + this.draft.editorId + (this.draft.custom ? " · " + meta : "");
        BookEditorTheme.drawClipped(guiGraphics, this.font, metaText, lx, this.layout.pageTop() + 19, lw, COLOR_MUTED);

        int labelW = this.fieldX - lx;
        BookEditorTheme.drawClipped(guiGraphics, this.font,
                Component.translatable("editor.modonomicon_tasks.field.page_title").getString(),
                lx, this.fieldY(0) + 4, labelW, COLOR_TEXT);
        BookEditorTheme.drawClipped(guiGraphics, this.font,
                Component.translatable("editor.modonomicon_tasks.field.page_text").getString(),
                lx, this.fieldY(1) + 4, labelW, COLOR_TEXT);
        BookEditorTheme.drawClipped(guiGraphics, this.font,
                Component.translatable("editor.modonomicon_tasks.field.page_unlock").getString(),
                lx, this.fieldY(2) + 4, labelW, COLOR_TEXT);
        BookEditorTheme.drawClipped(guiGraphics, this.font,
                Component.translatable("editor.modonomicon_tasks.field.page_unlock_value").getString(),
                lx, this.fieldY(3) + 4, labelW, COLOR_TEXT);

        BookEditorTheme.drawPageTitle(guiGraphics, this.font, this.layout, false,
                Component.literal(Component.translatable("editor.modonomicon_tasks.task_list_header", this.draft.tasks.size()).getString()));
        BookEditorTheme.drawClipped(guiGraphics, this.font,
                Component.translatable("editor.modonomicon_tasks.task_list_hint").getString(),
                rx, this.layout.pageTop() + 19, rw, COLOR_MUTED);

        guiGraphics.enableScissor(rx, this.listTop(), rx + rw, this.listBottom());
        if (this.draft.tasks.isEmpty()) {
            BookEditorTheme.drawClipped(guiGraphics, this.font,
                    Component.translatable("editor.modonomicon_tasks.task_list_empty").getString(),
                    rx, this.listTop() + 5, rw, COLOR_MUTED);
        }
        int rows = this.visibleTaskRows();
        for (int row = 0; row < rows; row++) {
            int index = this.taskScroll + row;
            if (index >= this.draft.tasks.size()) {
                break;
            }
            int y = this.listTop() + row * LIST_ROW_HEIGHT;
            boolean selected = index == this.selectedTaskIndex;
            boolean hovered = mouseX >= rx && mouseX < rx + rw && mouseY >= y && mouseY < y + LIST_ROW_HEIGHT - 1;
            if (selected) {
                guiGraphics.fill(rx, y, rx + rw, y + LIST_ROW_HEIGHT - 1, COLOR_ROW_SELECTED);
                guiGraphics.fill(rx, y, rx + 2, y + LIST_ROW_HEIGHT - 1, COLOR_ACCENT);
            } else if (hovered) {
                guiGraphics.fill(rx, y, rx + rw, y + LIST_ROW_HEIGHT - 1, COLOR_ROW_HOVER);
            }
            TaskData task = this.draft.tasks.get(index);
            String taskTitle = task.title == null || task.title.isBlank() ? task.id : task.title;
            String idPart = task.id == null || task.id.isBlank() ? "" : "  [" + task.id + "]";
            String full = (index + 1) + ". " + taskTitle + idPart;
            BookEditorTheme.drawClipped(guiGraphics, this.font, full, rx + 5, y + 4, rw - 8,
                    selected ? COLOR_TEXT : COLOR_MUTED);
        }
        guiGraphics.disableScissor();

        BookEditorTheme.renderWidgets(this, guiGraphics, mouseX, mouseY, partialTick);

        int statusY = this.layout.pageBottom() - 11;
        if (this.statusMessage != null) {
            BookEditorTheme.drawClipped(guiGraphics, this.font, this.statusMessage.getString(),
                    lx, statusY, lw, this.statusError ? COLOR_ERROR : COLOR_SUCCESS);
        }
    }

    // ---------------------------------------------------------------------
    // Input
    // ---------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int rx = this.layout.rightPageX();
        int rw = this.layout.rightPageWidth();
        if (button == 0 && mouseX >= rx && mouseX < rx + rw
                && mouseY >= this.listTop() && mouseY < this.listBottom()) {
            int row = (int) ((mouseY - this.listTop()) / LIST_ROW_HEIGHT);
            int index = this.taskScroll + row;
            if (index >= 0 && index < this.draft.tasks.size()) {
                this.selectedTaskIndex = index;
                this.refreshTaskButtons();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseY >= this.listTop() && mouseY < this.listBottom()) {
            int rows = this.visibleTaskRows();
            int maxScroll = Math.max(0, this.draft.tasks.size() - rows);
            this.taskScroll = Mth.clamp(this.taskScroll + (scrollY > 0 ? -1 : 1), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}