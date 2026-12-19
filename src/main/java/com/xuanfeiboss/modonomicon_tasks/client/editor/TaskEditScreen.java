package com.xuanfeiboss.modonomicon_tasks.client.editor;

import com.xuanfeiboss.modonomicon_tasks.editor.TaskData;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskPageData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Task editor with two form pages: basic info and submission / auto-completion conditions.
 */
public class TaskEditScreen extends Screen {
    private static final int ROW_HEIGHT = 24;
    private static final int BOX_HEIGHT = 16;

    private static final int COLOR_TEXT = BookEditorTheme.COLOR_TEXT;
    private static final int COLOR_MUTED = BookEditorTheme.COLOR_MUTED;
    private static final int COLOR_ACCENT = BookEditorTheme.COLOR_ACCENT;
    private static final int COLOR_ERROR = BookEditorTheme.COLOR_ERROR;
    private static final int COLOR_SUCCESS = BookEditorTheme.COLOR_SUCCESS;

    private BookEditorTheme.Layout layout;
    private int fieldsTop;
    private int labelX;
    private int fieldX;
    private int fieldWidth;

    private static final String[] SUBMIT_MODES = {"item", "tag", "items"};
    private static final String[] SUBMIT_MODE_KEYS = {
            "editor.modonomicon_tasks.submit_mode.item",
            "editor.modonomicon_tasks.submit_mode.tag",
            "editor.modonomicon_tasks.submit_mode.items"
    };
    private static final String[] AUTO_TYPES = {"none", "advancement", "task_completed", "all_tasks", "any_tasks", "kjs"};
    private static final String[] AUTO_TYPE_KEYS = {
            "editor.modonomicon_tasks.completion.none",
            "editor.modonomicon_tasks.completion.advancement",
            "editor.modonomicon_tasks.completion.task_completed",
            "editor.modonomicon_tasks.completion.all_tasks",
            "editor.modonomicon_tasks.completion.any_tasks",
            "editor.modonomicon_tasks.completion.kjs"
    };

    private final TaskPageData pageDraft;
    private final TaskData draft;
    private final int taskIndex;
    private final int returnSelectedTaskIndex;
    private int page;

    private EditBox idBox;
    private EditBox titleBox;
    private EditBox descBox;
    private EditBox iconBox;
    private EditBox requiresBox;
    private Button hideLockedButton;

    private Button hasSubmitButton;
    private Button submitModeButton;
    private EditBox submitValueBox;
    private EditBox submitCountBox;
    private Button submitConsumeButton;
    private Button autoTypeButton;
    private EditBox autoValueBox;

    private Component statusMessage;
    private boolean statusError;

    public TaskEditScreen(TaskPageData pageDraft, TaskData draft, int taskIndex, int returnSelectedTaskIndex) {
        super(Component.translatable("editor.modonomicon_tasks.task_editor.title"));
        this.pageDraft = pageDraft;
        this.draft = draft;
        this.taskIndex = taskIndex;
        this.returnSelectedTaskIndex = returnSelectedTaskIndex;
    }

    @Override
    protected void init() {
        super.init();
        this.layout = BookEditorTheme.layoutFor(this.width, this.height);
        this.fieldsTop = this.layout.pageTop() + 36;
        this.labelX = this.layout.leftPageX();
        int labelW = Math.max(52, Math.min(72, this.layout.leftPageWidth() / 3));
        this.fieldX = this.labelX + labelW;
        this.fieldWidth = this.layout.leftPageWidth() - labelW;
        ResourceLocation entryLocation = ResourceLocation.tryParse(this.pageDraft.entryId);

        if (this.page == 0) {
            this.idBox = this.addBox(this.fieldX, this.rowY(0), this.fieldWidth, 256, this.draft.id,
                    Component.translatable("editor.modonomicon_tasks.hint.task_id"));
            this.titleBox = this.addBox(this.fieldX, this.rowY(1), this.fieldWidth, 256, this.draft.title,
                    Component.translatable("editor.modonomicon_tasks.hint.task_title"));
            this.descBox = this.addBox(this.fieldX, this.rowY(2), this.fieldWidth, 2048, this.draft.description,
                    Component.translatable("editor.modonomicon_tasks.hint.task_description"));
            int handW = Math.min(52, this.fieldWidth / 3);
            this.iconBox = this.addBox(this.fieldX, this.rowY(3), this.fieldWidth - handW - 4, 256, this.draft.iconItem,
                    Component.translatable("editor.modonomicon_tasks.hint.item_id"));
            Button mainHandButton = new BookEditorButton(this.fieldX + this.fieldWidth - handW, this.rowY(3), handW, BOX_HEIGHT,
                    Component.translatable("editor.modonomicon_tasks.button.take_main_hand"), b -> this.takeMainHandItem());
            this.addRenderableWidget(mainHandButton);
            String requiresText = this.draft.requires == null ? "" : String.join(", ", this.draft.requires);
            this.requiresBox = this.addBox(this.fieldX, this.rowY(4), this.fieldWidth, 1024, requiresText,
                    Component.translatable("editor.modonomicon_tasks.hint.requires"));
            this.hideLockedButton = new BookEditorButton(this.fieldX, this.rowY(5), Math.min(160, this.fieldWidth), BOX_HEIGHT,
                    this.hideLockedLabel(), b -> {
                        this.syncFromWidgets();
                        this.draft.hideWhenLocked = !this.draft.hideWhenLocked;
                        b.setMessage(this.hideLockedLabel());
                    });
            this.addRenderableWidget(this.hideLockedButton);
        } else {
            this.hasSubmitButton = new BookEditorButton(this.fieldX, this.rowY(0), Math.min(160, this.fieldWidth), BOX_HEIGHT,
                    this.hasSubmitLabel(), b -> {
                        this.syncFromWidgets();
                        this.draft.hasSubmit = !this.draft.hasSubmit;
                        b.setMessage(this.hasSubmitLabel());
                        this.updateSubmitFieldState();
                    });
            this.addRenderableWidget(this.hasSubmitButton);

            this.submitModeButton = new BookEditorButton(this.fieldX, this.rowY(1), Math.min(160, this.fieldWidth), BOX_HEIGHT,
                    this.submitModeLabel(), b -> {
                        this.syncFromWidgets();
                        this.draft.submitMode = this.nextValue(SUBMIT_MODES, this.draft.submitMode, "item");
                        b.setMessage(this.submitModeLabel());
                        this.updateSubmitFieldState();
                    });
            this.addRenderableWidget(this.submitModeButton);

            this.submitValueBox = this.addBox(this.fieldX, this.rowY(2), this.fieldWidth, 1024, this.draft.submitValue,
                    this.submitValueHint());
            this.submitCountBox = this.addBox(this.fieldX, this.rowY(3), Math.min(90, this.fieldWidth), 8,
                    String.valueOf(Math.max(1, this.draft.submitCount)),
                    Component.translatable("editor.modonomicon_tasks.hint.submit_count"));
            this.submitConsumeButton = new BookEditorButton(this.fieldX, this.rowY(4), Math.min(160, this.fieldWidth), BOX_HEIGHT,
                    this.submitConsumeLabel(), b -> {
                        this.syncFromWidgets();
                        this.draft.submitConsume = !this.draft.submitConsume;
                        b.setMessage(this.submitConsumeLabel());
                    });
            this.addRenderableWidget(this.submitConsumeButton);

            this.autoTypeButton = new BookEditorButton(this.fieldX, this.rowY(5), Math.min(160, this.fieldWidth), BOX_HEIGHT,
                    this.autoTypeLabel(), b -> {
                        this.syncFromWidgets();
                        this.draft.autoType = this.nextValue(AUTO_TYPES, this.draft.autoType, "none");
                        b.setMessage(this.autoTypeLabel());
                        if (this.autoValueBox != null) {
                            this.autoValueBox.setHint(this.autoValueHint());
                        }
                    });
            this.addRenderableWidget(this.autoTypeButton);

            this.autoValueBox = this.addBox(this.fieldX, this.rowY(6), this.fieldWidth, 1024, this.draft.autoValue,
                    this.autoValueHint());
            this.updateSubmitFieldState();
        }

        int rx = this.layout.rightPageX();
        int rw = this.layout.rightPageWidth();
        int bh = 15;
        int gap = 3;
        int row2Y = this.layout.pageBottom() - bh - 2;
        int row1Y = row2Y - bh - gap;
        int bw = (rw - gap) / 2;
        Button prevButton = new BookEditorButton(rx, row1Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.prev_page"), b -> this.setPage(this.page - 1));
        prevButton.active = this.page > 0;
        Button nextButton = new BookEditorButton(rx + bw + gap, row1Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.next_page"), b -> this.setPage(this.page + 1));
        nextButton.active = this.page < 1;
        Button saveButton = new BookEditorButton(rx, row2Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.save_task"), b -> this.saveTask(), true);
        Button cancelButton = new BookEditorButton(rx + bw + gap, row2Y, bw, bh,
                Component.translatable("editor.modonomicon_tasks.button.cancel"), b -> this.cancel());
        this.addRenderableWidget(prevButton);
        this.addRenderableWidget(nextButton);
        this.addRenderableWidget(saveButton);
        this.addRenderableWidget(cancelButton);

        // Keep an entry id reference local for readability of validation errors.
        if (entryLocation == null) {
            this.setStatus(Component.translatable("editor.modonomicon_tasks.error.invalid_entry", this.pageDraft.entryId), true);
        }
    }

    private int rowY(int row) {
        return this.fieldsTop + row * ROW_HEIGHT;
    }

    private EditBox addBox(int x, int y, int width, int maxLength, String value, Component hint) {
        BookEditorEditBox box = new BookEditorEditBox(this.font, x, y, width, BOX_HEIGHT, hint);
        box.setMaxLength(maxLength);
        box.setValue(value == null ? "" : value);
        this.addRenderableWidget(box);
        return box;
    }

    private static String nextValue(String[] values, String current, String fallback) {
        String value = current == null || current.isBlank() ? fallback : current;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) {
                return values[(i + 1) % values.length];
            }
        }
        return fallback;
    }

    private static Component labelFor(String[] values, String[] keys, String current, String fallback) {
        String value = current == null || current.isBlank() ? fallback : current;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) {
                return Component.translatable(keys[i]);
            }
        }
        return Component.translatable(keys[0]);
    }

    private Component hideLockedLabel() {
        return Component.translatable(this.draft.hideWhenLocked
                ? "editor.modonomicon_tasks.toggle.yes" : "editor.modonomicon_tasks.toggle.no_with_prefix",
                Component.translatable("editor.modonomicon_tasks.field.hide_when_locked"));
    }

    private Component hasSubmitLabel() {
        return Component.translatable(this.draft.hasSubmit
                ? "editor.modonomicon_tasks.toggle.yes" : "editor.modonomicon_tasks.toggle.no_with_prefix",
                Component.translatable("editor.modonomicon_tasks.field.has_submit"));
    }

    private Component submitModeLabel() {
        return labelFor(SUBMIT_MODES, SUBMIT_MODE_KEYS, this.draft.submitMode, "item");
    }

    private Component submitConsumeLabel() {
        return Component.translatable(this.draft.submitConsume
                ? "editor.modonomicon_tasks.toggle.yes" : "editor.modonomicon_tasks.toggle.no_with_prefix",
                Component.translatable("editor.modonomicon_tasks.field.submit_consume"));
    }

    private Component autoTypeLabel() {
        return labelFor(AUTO_TYPES, AUTO_TYPE_KEYS, this.draft.autoType, "none");
    }

    private Component submitValueHint() {
        String mode = this.draft.submitMode == null ? "item" : this.draft.submitMode;
        if ("tag".equals(mode)) {
            return Component.translatable("editor.modonomicon_tasks.hint.submit_tag");
        }
        if ("items".equals(mode)) {
            return Component.translatable("editor.modonomicon_tasks.hint.submit_items");
        }
        return Component.translatable("editor.modonomicon_tasks.hint.submit_item");
    }

    private Component autoValueHint() {
        String type = this.draft.autoType == null ? "none" : this.draft.autoType;
        return switch (type) {
            case "advancement" -> Component.translatable("editor.modonomicon_tasks.hint.auto_advancement");
            case "task_completed" -> Component.translatable("editor.modonomicon_tasks.hint.auto_task_completed");
            case "all_tasks", "any_tasks" -> Component.translatable("editor.modonomicon_tasks.hint.auto_task_list");
            case "kjs" -> Component.translatable("editor.modonomicon_tasks.hint.auto_kjs");
            default -> Component.translatable("editor.modonomicon_tasks.hint.auto_none");
        };
    }

    private void updateSubmitFieldState() {
        boolean enabled = this.draft.hasSubmit;
        if (this.submitValueBox != null) {
            this.submitValueBox.active = enabled;
            this.submitValueBox.setHint(this.submitValueHint());
        }
        if (this.submitCountBox != null) {
            this.submitCountBox.active = enabled;
        }
        if (this.submitConsumeButton != null) {
            this.submitConsumeButton.active = enabled;
        }
        if (this.submitModeButton != null) {
            this.submitModeButton.active = enabled;
        }
    }

    private void takeMainHandItem() {
        this.syncFromWidgets();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        ItemStack stack = minecraft.player.getMainHandItem();
        String itemId = TaskData.itemId(stack);
        if (itemId.isEmpty()) {
            this.setStatus(Component.translatable("editor.modonomicon_tasks.error.main_hand_empty"), true);
            return;
        }
        this.draft.iconItem = itemId;
        if (this.iconBox != null) {
            this.iconBox.setValue(itemId);
        }
        this.setStatus(Component.translatable("editor.modonomicon_tasks.status.icon_taken", itemId), false);
    }

    private void syncFromWidgets() {
        if (this.page == 0) {
            if (this.idBox != null) {
                this.draft.id = this.idBox.getValue();
            }
            if (this.titleBox != null) {
                this.draft.title = this.titleBox.getValue();
            }
            if (this.descBox != null) {
                this.draft.description = this.descBox.getValue();
            }
            if (this.iconBox != null) {
                this.draft.iconItem = this.iconBox.getValue();
            }
            if (this.requiresBox != null) {
                this.draft.requires = new ArrayList<>(TaskData.splitList(this.requiresBox.getValue()));
            }
        } else {
            if (this.submitValueBox != null) {
                this.draft.submitValue = this.submitValueBox.getValue();
            }
            if (this.submitCountBox != null) {
                try {
                    this.draft.submitCount = Integer.parseInt(this.submitCountBox.getValue().trim());
                } catch (NumberFormatException e) {
                    this.draft.submitCount = 0;
                }
            }
            if (this.autoValueBox != null) {
                this.draft.autoValue = this.autoValueBox.getValue();
            }
        }
    }

    private void setPage(int newPage) {
        if (newPage < 0 || newPage > 1 || newPage == this.page) {
            return;
        }
        this.syncFromWidgets();
        this.page = newPage;
        this.statusMessage = null;
        this.clearWidgets();
        this.init();
    }

    private void saveTask() {
        this.syncFromWidgets();
        ResourceLocation entryId = ResourceLocation.tryParse(this.pageDraft.entryId);
        if (entryId == null) {
            this.setStatus(Component.translatable("editor.modonomicon_tasks.error.invalid_entry", this.pageDraft.entryId), true);
            return;
        }
        Component error = this.draft.validate(entryId);
        if (error != null) {
            this.setStatus(error, true);
            return;
        }
        TaskData saved = this.draft.copy();
        int resultIndex;
        if (this.taskIndex >= 0 && this.taskIndex < this.pageDraft.tasks.size()) {
            this.pageDraft.tasks.set(this.taskIndex, saved);
            resultIndex = this.taskIndex;
        } else {
            this.pageDraft.tasks.add(saved);
            resultIndex = this.pageDraft.tasks.size() - 1;
        }
        this.minecraft.setScreen(new TaskPageEditScreen(this.pageDraft, resultIndex));
    }

    private void cancel() {
        this.minecraft.setScreen(new TaskPageEditScreen(this.pageDraft, this.returnSelectedTaskIndex));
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
                Component.translatable("editor.modonomicon_tasks.task_editor.title"));

        String pageInfo = (this.page == 0
                ? Component.translatable("editor.modonomicon_tasks.task_editor.page_basic")
                : Component.translatable("editor.modonomicon_tasks.task_editor.page_submit")).getString()
                + " " + (this.page + 1) + "/2";
        int pageInfoWidth = this.font.width(pageInfo);
        String subtitle = this.taskIndex >= 0
                ? Component.translatable("editor.modonomicon_tasks.task_editor.editing").getString()
                : Component.translatable("editor.modonomicon_tasks.task_editor.creating").getString();
        BookEditorTheme.drawClipped(guiGraphics, this.font, subtitle, lx, this.layout.pageTop() + 19,
                Math.max(20, lw - pageInfoWidth - 4), COLOR_MUTED);
        guiGraphics.drawString(this.font, pageInfo, lx + lw - pageInfoWidth, this.layout.pageTop() + 19, COLOR_ACCENT, false);

        if (this.page == 0) {
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.task_id", 0);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.task_title", 1);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.task_description", 2);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.icon_item", 3);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.requires", 4);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.hide_when_locked", 5);
        } else {
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.has_submit", 0);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.submit_mode", 1);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.submit_value", 2);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.submit_count", 3);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.submit_consume", 4);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.auto_type", 5);
            this.drawLabel(guiGraphics, "editor.modonomicon_tasks.field.auto_value", 6);
        }

        BookEditorTheme.drawPageTitle(guiGraphics, this.font, this.layout, false,
                Component.translatable("editor.modonomicon_tasks.task_editor.summary"));

        int y = this.layout.pageTop() + 24;
        y = this.drawSummaryLine(guiGraphics, "editor.modonomicon_tasks.field.task_id",
                this.draft.id == null || this.draft.id.isBlank() ? "-" : this.draft.id, rx, y, rw);
        y = this.drawSummaryLine(guiGraphics, "editor.modonomicon_tasks.field.task_title",
                this.draft.title == null || this.draft.title.isBlank() ? "-" : this.draft.title, rx, y, rw);
        y = this.drawSummaryLine(guiGraphics, "editor.modonomicon_tasks.field.icon_item",
                this.draft.iconItem == null || this.draft.iconItem.isBlank() ? "-" : this.draft.iconItem, rx, y, rw);
        if (this.page == 0) {
            String requires = this.draft.requires == null || this.draft.requires.isEmpty()
                    ? "-" : String.join(", ", this.draft.requires);
            y = this.drawSummaryLine(guiGraphics, "editor.modonomicon_tasks.field.requires", requires, rx, y, rw);
            String hide = this.hideLockedLabel().getString();
            y = this.drawSummaryText(guiGraphics, hide, rx, y, rw, COLOR_TEXT);
        } else {
            y = this.drawSummaryText(guiGraphics, this.hasSubmitLabel().getString(), rx, y, rw, COLOR_TEXT);
            y = this.drawSummaryText(guiGraphics, this.submitModeLabel().getString(), rx, y, rw, COLOR_TEXT);
            y = this.drawSummaryLine(guiGraphics, "editor.modonomicon_tasks.field.submit_value",
                    this.draft.submitValue == null || this.draft.submitValue.isBlank() ? "-" : this.draft.submitValue, rx, y, rw);
            y = this.drawSummaryLine(guiGraphics, "editor.modonomicon_tasks.field.submit_count",
                    String.valueOf(Math.max(1, this.draft.submitCount)), rx, y, rw);
            y = this.drawSummaryText(guiGraphics, this.submitConsumeLabel().getString(), rx, y, rw, COLOR_TEXT);
            y = this.drawSummaryText(guiGraphics, this.autoTypeLabel().getString(), rx, y, rw, COLOR_TEXT);
            y = this.drawSummaryLine(guiGraphics, "editor.modonomicon_tasks.field.auto_value",
                    this.draft.autoValue == null || this.draft.autoValue.isBlank() ? "-" : this.draft.autoValue, rx, y, rw);
        }

        int summaryBottom = this.layout.pageBottom() - 38;
        if (y < summaryBottom - 10) {
            this.drawSummaryText(guiGraphics, this.rewardSummary(), rx, Math.max(y + 4, this.layout.pageTop() + 24), rw, COLOR_MUTED);
        }

        BookEditorTheme.renderWidgets(this, guiGraphics, mouseX, mouseY, partialTick);

        int statusY = this.layout.pageBottom() - 11;
        if (this.statusMessage != null) {
            BookEditorTheme.drawClipped(guiGraphics, this.font, this.statusMessage.getString(),
                    lx, statusY, lw, this.statusError ? COLOR_ERROR : COLOR_SUCCESS);
        }
    }

    private int drawSummaryLine(GuiGraphics guiGraphics, String labelKey, String value, int x, int y, int width) {
        String text = Component.translatable(labelKey).getString() + ": " + value;
        return this.drawSummaryText(guiGraphics, text, x, y, width, COLOR_TEXT);
    }

    private int drawSummaryText(GuiGraphics guiGraphics, String text, int x, int y, int width, int color) {
        if (text == null || text.isEmpty()) {
            return y;
        }
        for (var line : this.font.split(Component.literal(text), Math.max(20, width))) {
            guiGraphics.drawString(this.font, line, x, y, color, false);
            y += 9;
        }
        return y + 2;
    }

    private void drawLabel(GuiGraphics guiGraphics, String key, int row) {
        int labelW = this.fieldX - this.labelX;
        BookEditorTheme.drawClipped(guiGraphics, this.font, Component.translatable(key).getString(),
                this.labelX, this.rowY(row) + 4, labelW, COLOR_TEXT);
    }

    private String rewardSummary() {
        List<String> items = this.draft.rewardItems == null ? List.of() : this.draft.rewardItems;
        String itemsText = items.isEmpty() ? "-" : String.join(", ", items);
        String command = this.draft.rewardCommand == null || this.draft.rewardCommand.isBlank() ? "-" : this.draft.rewardCommand;
        return Component.translatable("editor.modonomicon_tasks.reward_summary", itemsText, Math.max(0, this.draft.rewardXp), command).getString();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}