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
    private static final int MARGIN = 10;
    private static final int FIELD_TOP = 22;
    private static final int FIELD_ROW_HEIGHT = 19;
    private static final int PANEL_TOP = 99;
    private static final int LIST_ROW_HEIGHT = 16;

    private static final int COLOR_PANEL = 0xE014110D;
    private static final int COLOR_PANEL_BORDER = 0xFF7A6240;
    private static final int COLOR_ROW_SELECTED = 0x664A3A24;
    private static final int COLOR_ROW_HOVER = 0x223D3324;
    private static final int COLOR_TEXT = 0xFFF1E8D6;
    private static final int COLOR_MUTED = 0xFF9A8F7C;
    private static final int COLOR_ACCENT = 0xFFFFD58A;
    private static final int COLOR_ERROR = 0xFFFF7A6E;
    private static final int COLOR_SUCCESS = 0xFF8FD694;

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
        int labelW = 82;
        int fieldX = MARGIN + labelW;
        int fieldW = this.width - fieldX - MARGIN;

        this.titleBox = new EditBox(this.font, fieldX, FIELD_TOP, fieldW, 16, Component.translatable("editor.modonomicon_tasks.field.page_title"));
        this.titleBox.setMaxLength(256);
        this.titleBox.setValue(this.draft.title == null ? "" : this.draft.title);
        this.titleBox.setHint(Component.translatable("editor.modonomicon_tasks.hint.page_title"));
        this.addRenderableWidget(this.titleBox);

        int textY = FIELD_TOP + FIELD_ROW_HEIGHT;
        this.textBox = new EditBox(this.font, fieldX, textY, fieldW, 16, Component.translatable("editor.modonomicon_tasks.field.page_text"));
        this.textBox.setMaxLength(2048);
        this.textBox.setValue(this.draft.text == null ? "" : this.draft.text);
        this.textBox.setHint(Component.translatable("editor.modonomicon_tasks.hint.page_text"));
        this.addRenderableWidget(this.textBox);

        int unlockY = FIELD_TOP + FIELD_ROW_HEIGHT * 2;
        this.unlockTypeButton = Button.builder(this.unlockLabel(), b -> {
            this.syncFromWidgets();
            this.draft.unlockType = this.nextUnlockType(this.draft.unlockType);
            b.setMessage(this.unlockLabel());
            this.updateFieldState();
        }).bounds(fieldX, unlockY, 150, 16).build();
        this.addRenderableWidget(this.unlockTypeButton);

        int valueY = FIELD_TOP + FIELD_ROW_HEIGHT * 3;
        this.unlockValueBox = new EditBox(this.font, fieldX, valueY, fieldW, 16, Component.translatable("editor.modonomicon_tasks.field.page_unlock_value"));
        this.unlockValueBox.setMaxLength(512);
        this.unlockValueBox.setValue(this.draft.unlockValue == null ? "" : this.draft.unlockValue);
        this.unlockValueBox.setHint(Component.translatable("editor.modonomicon_tasks.hint.page_unlock_value"));
        this.addRenderableWidget(this.unlockValueBox);
        this.updateFieldState();

        int panelBottom = this.panelBottom();
        int row1Y = panelBottom + 4;
        int taskButtons = 5;
        int bw = (this.width - MARGIN * 2 - 4 * (taskButtons - 1)) / taskButtons;
        int x = MARGIN;
        Button newTaskButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.new_task"), b -> this.createTask())
                .bounds(x, row1Y, bw, 18).build();
        this.addRenderableWidget(newTaskButton);
        x += bw + 4;
        this.editTaskButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.edit_task"), b -> this.editSelectedTask())
                .bounds(x, row1Y, bw, 18).build();
        this.addRenderableWidget(this.editTaskButton);
        x += bw + 4;
        this.deleteTaskButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.delete_task"), b -> this.deleteSelectedTask())
                .bounds(x, row1Y, bw, 18).build();
        this.addRenderableWidget(this.deleteTaskButton);
        x += bw + 4;
        this.moveUpButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.move_up"), b -> this.moveSelectedTask(-1))
                .bounds(x, row1Y, bw, 18).build();
        this.addRenderableWidget(this.moveUpButton);
        x += bw + 4;
        this.moveDownButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.move_down"), b -> this.moveSelectedTask(1))
                .bounds(x, row1Y, bw, 18).build();
        this.addRenderableWidget(this.moveDownButton);

        int row2Y = panelBottom + 34;
        int bw2 = (this.width - MARGIN * 2 - 4) / 2;
        Button backButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.back"), b -> this.backToBrowser())
                .bounds(MARGIN, row2Y, bw2, 18).build();
        Button saveButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.save_page"), b -> this.savePage())
                .bounds(MARGIN + bw2 + 4, row2Y, bw2, 18).build();
        this.addRenderableWidget(backButton);
        this.addRenderableWidget(saveButton);

        this.clampTaskSelection();
        this.refreshTaskButtons();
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
        return PANEL_TOP + 16;
    }

    private int listBottom() {
        return this.panelBottom() - 1;
    }

    private int panelBottom() {
        return this.height - 60;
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
        // Render the blurred world background and widgets once at the base layer.
        // Calling renderBackground here and again inside super.render() blurred our own editor content.
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        Component title = Component.translatable("editor.modonomicon_tasks.page_editor.title");
        guiGraphics.drawString(this.font, title, MARGIN, 6, COLOR_ACCENT, false);
        String meta = this.draft.custom ? Component.translatable("editor.modonomicon_tasks.tag.custom").getString() : this.draft.editorId;
        String metaText = this.font.plainSubstrByWidth(this.draft.entryId + " · " + this.draft.editorId + (this.draft.custom ? " · " + meta : ""), this.width - MARGIN * 2 - this.font.width(title) - 12);
        guiGraphics.drawString(this.font, metaText, this.width - MARGIN - this.font.width(metaText), 6, COLOR_MUTED, false);

        int labelX = MARGIN;
        int row0 = FIELD_TOP;
        guiGraphics.drawString(this.font, Component.translatable("editor.modonomicon_tasks.field.page_title"), labelX, row0 + 4, COLOR_TEXT, false);
        guiGraphics.drawString(this.font, Component.translatable("editor.modonomicon_tasks.field.page_text"), labelX, row0 + FIELD_ROW_HEIGHT + 4, COLOR_TEXT, false);
        guiGraphics.drawString(this.font, Component.translatable("editor.modonomicon_tasks.field.page_unlock"), labelX, row0 + FIELD_ROW_HEIGHT * 2 + 4, COLOR_TEXT, false);
        guiGraphics.drawString(this.font, Component.translatable("editor.modonomicon_tasks.field.page_unlock_value"), labelX, row0 + FIELD_ROW_HEIGHT * 3 + 4, COLOR_TEXT, false);

        int panelBottom = this.panelBottom();
        this.drawPanel(guiGraphics, MARGIN, PANEL_TOP, this.width - MARGIN * 2, panelBottom - PANEL_TOP);
        String header = Component.translatable("editor.modonomicon_tasks.task_list_header", this.draft.tasks.size()).getString();
        guiGraphics.drawString(this.font, header, MARGIN + 4, PANEL_TOP + 4, COLOR_ACCENT, false);
        String hint = Component.translatable("editor.modonomicon_tasks.task_list_hint").getString();
        guiGraphics.drawString(this.font, hint, this.width - MARGIN - 4 - this.font.width(hint), PANEL_TOP + 4, COLOR_MUTED, false);

        guiGraphics.enableScissor(MARGIN + 1, this.listTop(), this.width - MARGIN - 1, this.listBottom());
        if (this.draft.tasks.isEmpty()) {
            guiGraphics.drawString(this.font, Component.translatable("editor.modonomicon_tasks.task_list_empty"), MARGIN + 6, this.listTop() + 5, COLOR_MUTED, false);
        }
        int rows = this.visibleTaskRows();
        for (int row = 0; row < rows; row++) {
            int index = this.taskScroll + row;
            if (index >= this.draft.tasks.size()) {
                break;
            }
            int y = this.listTop() + row * LIST_ROW_HEIGHT;
            boolean selected = index == this.selectedTaskIndex;
            boolean hovered = mouseX >= MARGIN + 1 && mouseX < this.width - MARGIN - 1 && mouseY >= y && mouseY < y + LIST_ROW_HEIGHT;
            if (selected) {
                guiGraphics.fill(MARGIN + 1, y, this.width - MARGIN - 1, y + LIST_ROW_HEIGHT, COLOR_ROW_SELECTED);
            } else if (hovered) {
                guiGraphics.fill(MARGIN + 1, y, this.width - MARGIN - 1, y + LIST_ROW_HEIGHT, COLOR_ROW_HOVER);
            }
            TaskData task = this.draft.tasks.get(index);
            String taskTitle = task.title == null || task.title.isBlank() ? task.id : task.title;
            String idPart = task.id == null || task.id.isBlank() ? "" : "  [" + task.id + "]";
            String full = (index + 1) + ". " + taskTitle + idPart;
            full = this.font.plainSubstrByWidth(full, this.width - MARGIN * 2 - 12);
            guiGraphics.drawString(this.font, full, MARGIN + 5, y + 4, selected ? COLOR_TEXT : COLOR_MUTED, false);
        }
        guiGraphics.disableScissor();


        int statusY = panelBottom + 24;
        if (this.statusMessage != null) {
            String text = this.font.plainSubstrByWidth(this.statusMessage.getString(), this.width - MARGIN * 2);
            guiGraphics.drawString(this.font, text, MARGIN, statusY, this.statusError ? COLOR_ERROR : COLOR_SUCCESS, false);
        }
    }

    private void drawPanel(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x, y, x + width, y + height, COLOR_PANEL);
        guiGraphics.fill(x, y, x + width, y + 1, COLOR_PANEL_BORDER);
        guiGraphics.fill(x, y + height - 1, x + width, y + height, COLOR_PANEL_BORDER);
        guiGraphics.fill(x, y, x + 1, y + height, COLOR_PANEL_BORDER);
        guiGraphics.fill(x + width - 1, y, x + width, y + height, COLOR_PANEL_BORDER);
        guiGraphics.fill(x + 1, PANEL_TOP + 15, x + width - 1, PANEL_TOP + 16, 0x557A6240);
    }

    // ---------------------------------------------------------------------
    // Input
    // ---------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0 && mouseX >= MARGIN + 1 && mouseX < this.width - MARGIN - 1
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