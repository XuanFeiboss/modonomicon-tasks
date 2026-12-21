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
    private static final int MARGIN = 10;
    private static final int LABEL_WIDTH = 78;
    private static final int FIELD_TOP = 26;
    private static final int ROW_HEIGHT = 19;
    private static final int BOX_HEIGHT = 16;

    private static final int COLOR_TEXT = 0xFFF1E8D6;
    private static final int COLOR_MUTED = 0xFF9A8F7C;
    private static final int COLOR_ACCENT = 0xFFFFD58A;
    private static final int COLOR_ERROR = 0xFFFF7A6E;
    private static final int COLOR_SUCCESS = 0xFF8FD694;

    private static final String[] SUBMIT_MODES = {"item", "tag", "items"};
    private static final String[] SUBMIT_MODE_KEYS = {
            "editor.modonomicon_tasks.submit_mode.item",
            "editor.modonomicon_tasks.submit_mode.tag",
            "editor.modonomicon_tasks.submit_mode.items"
    };
    private static final String[] AUTO_TYPES = {"none", "click", "advancement", "task_completed", "all_tasks", "any_tasks", "kjs"};
    private static final String[] AUTO_TYPE_KEYS = {
            "editor.modonomicon_tasks.completion.none",
            "editor.modonomicon_tasks.completion.click",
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
        int fieldX = MARGIN + LABEL_WIDTH;
        int fieldW = this.width - fieldX - MARGIN;
        ResourceLocation entryLocation = ResourceLocation.tryParse(this.pageDraft.entryId);

        if (this.page == 0) {
            this.idBox = this.addBox(fieldX, FIELD_TOP, fieldW, 256, this.draft.id,
                    Component.translatable("editor.modonomicon_tasks.hint.task_id"));
            this.titleBox = this.addBox(fieldX, FIELD_TOP + ROW_HEIGHT, fieldW, 256, this.draft.title,
                    Component.translatable("editor.modonomicon_tasks.hint.task_title"));
            this.descBox = this.addBox(fieldX, FIELD_TOP + ROW_HEIGHT * 2, fieldW, 2048, this.draft.description,
                    Component.translatable("editor.modonomicon_tasks.hint.task_description"));
            this.iconBox = this.addBox(fieldX, FIELD_TOP + ROW_HEIGHT * 3, fieldW - 72, 256, this.draft.iconItem,
                    Component.translatable("editor.modonomicon_tasks.hint.item_id"));
            Button mainHandButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.take_main_hand"), b -> this.takeMainHandItem())
                    .bounds(fieldX + fieldW - 68, FIELD_TOP + ROW_HEIGHT * 3, 68, BOX_HEIGHT).build();
            this.addRenderableWidget(mainHandButton);
            String requiresText = this.draft.requires == null ? "" : String.join(", ", this.draft.requires);
            this.requiresBox = this.addBox(fieldX, FIELD_TOP + ROW_HEIGHT * 4, fieldW, 1024, requiresText,
                    Component.translatable("editor.modonomicon_tasks.hint.requires"));
            this.hideLockedButton = Button.builder(this.hideLockedLabel(), b -> {
                this.syncFromWidgets();
                this.draft.hideWhenLocked = !this.draft.hideWhenLocked;
                b.setMessage(this.hideLockedLabel());
            }).bounds(fieldX, FIELD_TOP + ROW_HEIGHT * 5, 150, BOX_HEIGHT).build();
            this.addRenderableWidget(this.hideLockedButton);
        } else {
            this.hasSubmitButton = Button.builder(this.hasSubmitLabel(), b -> {
                this.syncFromWidgets();
                this.draft.hasSubmit = !this.draft.hasSubmit;
                if (this.draft.hasSubmit && "click".equals(this.draft.autoType)) {
                    this.draft.autoType = "none";
                    if (this.autoTypeButton != null) {
                        this.autoTypeButton.setMessage(this.autoTypeLabel());
                    }
                }
                b.setMessage(this.hasSubmitLabel());
                this.updateSubmitFieldState();
            }).bounds(fieldX, FIELD_TOP, 150, BOX_HEIGHT).build();
            this.addRenderableWidget(this.hasSubmitButton);

            this.submitModeButton = Button.builder(this.submitModeLabel(), b -> {
                this.syncFromWidgets();
                this.draft.submitMode = this.nextValue(SUBMIT_MODES, this.draft.submitMode, "item");
                b.setMessage(this.submitModeLabel());
                this.updateSubmitFieldState();
            }).bounds(fieldX, FIELD_TOP + ROW_HEIGHT, 150, BOX_HEIGHT).build();
            this.addRenderableWidget(this.submitModeButton);

            this.submitValueBox = this.addBox(fieldX, FIELD_TOP + ROW_HEIGHT * 2, fieldW, 1024, this.draft.submitValue,
                    this.submitValueHint());
            this.submitCountBox = this.addBox(fieldX, FIELD_TOP + ROW_HEIGHT * 3, 90, 8, String.valueOf(Math.max(1, this.draft.submitCount)),
                    Component.translatable("editor.modonomicon_tasks.hint.submit_count"));
            this.submitConsumeButton = Button.builder(this.submitConsumeLabel(), b -> {
                this.syncFromWidgets();
                this.draft.submitConsume = !this.draft.submitConsume;
                b.setMessage(this.submitConsumeLabel());
            }).bounds(fieldX, FIELD_TOP + ROW_HEIGHT * 4, 150, BOX_HEIGHT).build();
            this.addRenderableWidget(this.submitConsumeButton);

            this.autoTypeButton = Button.builder(this.autoTypeLabel(), b -> {
                this.syncFromWidgets();
                this.draft.autoType = this.nextValue(AUTO_TYPES, this.draft.autoType, "none");
                if ("click".equals(this.draft.autoType)) {
                    this.draft.hasSubmit = false;
                    if (this.hasSubmitButton != null) {
                        this.hasSubmitButton.setMessage(this.hasSubmitLabel());
                    }
                }
                b.setMessage(this.autoTypeLabel());
                if (this.autoValueBox != null) {
                    this.autoValueBox.setHint(this.autoValueHint());
                }
                this.updateSubmitFieldState();
            }).bounds(fieldX, FIELD_TOP + ROW_HEIGHT * 5, 150, BOX_HEIGHT).build();
            this.addRenderableWidget(this.autoTypeButton);

            this.autoValueBox = this.addBox(fieldX, FIELD_TOP + ROW_HEIGHT * 6, fieldW, 1024, this.draft.autoValue,
                    this.autoValueHint());
            this.updateSubmitFieldState();
        }

        int panelBottom = this.height - 60;
        int rowY = panelBottom + 20;
        int bw = (this.width - MARGIN * 2 - 12) / 4;
        Button prevButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.prev_page"), b -> this.setPage(this.page - 1))
                .bounds(MARGIN, rowY, bw, 18).build();
        prevButton.active = this.page > 0;
        Button nextButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.next_page"), b -> this.setPage(this.page + 1))
                .bounds(MARGIN + bw + 4, rowY, bw, 18).build();
        nextButton.active = this.page < 1;
        Button saveButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.save_task"), b -> this.saveTask())
                .bounds(MARGIN + (bw + 4) * 2, rowY, bw, 18).build();
        Button cancelButton = Button.builder(Component.translatable("editor.modonomicon_tasks.button.cancel"), b -> this.cancel())
                .bounds(MARGIN + (bw + 4) * 3, rowY, bw, 18).build();
        this.addRenderableWidget(prevButton);
        this.addRenderableWidget(nextButton);
        this.addRenderableWidget(saveButton);
        this.addRenderableWidget(cancelButton);

        // Keep an entry id reference local for readability of validation errors.
        if (entryLocation == null) {
            this.setStatus(Component.translatable("editor.modonomicon_tasks.error.invalid_entry", this.pageDraft.entryId), true);
        }
    }

    private EditBox addBox(int x, int y, int width, int maxLength, String value, Component hint) {
        EditBox box = new EditBox(this.font, x, y, width, BOX_HEIGHT, hint);
        box.setMaxLength(maxLength);
        box.setValue(value == null ? "" : value);
        box.setHint(hint);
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
            case "click" -> Component.translatable("editor.modonomicon_tasks.hint.auto_click");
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
        if (this.autoValueBox != null) {
            boolean clickMode = "click".equals(this.draft.autoType);
            this.autoValueBox.active = !clickMode;
            this.autoValueBox.setHint(this.autoValueHint());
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
        // Render the blurred world background and widgets once at the base layer.
        // Calling renderBackground here and again inside super.render() blurred our own editor content.
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        Component title = Component.translatable("editor.modonomicon_tasks.task_editor.title");
        guiGraphics.drawString(this.font, title, MARGIN, 6, COLOR_ACCENT, false);
        String pageInfo = (this.page == 0
                ? Component.translatable("editor.modonomicon_tasks.task_editor.page_basic")
                : Component.translatable("editor.modonomicon_tasks.task_editor.page_submit")).getString()
                + "  " + (this.page + 1) + "/2";
        guiGraphics.drawString(this.font, pageInfo, this.width - MARGIN - this.font.width(pageInfo), 6, COLOR_ACCENT, false);
        String subtitle = this.taskIndex >= 0
                ? Component.translatable("editor.modonomicon_tasks.task_editor.editing").getString()
                : Component.translatable("editor.modonomicon_tasks.task_editor.creating").getString();
        guiGraphics.drawString(this.font, subtitle, MARGIN, 15, COLOR_MUTED, false);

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

        int rewardY = FIELD_TOP + ROW_HEIGHT * (this.page == 0 ? 6 : 7) + 2;
        String rewardText = this.rewardSummary();
        guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(rewardText, this.width - MARGIN * 2),
                MARGIN, rewardY, COLOR_MUTED, false);


        int statusY = this.height - 60 + 6;
        if (this.statusMessage != null) {
            String text = this.font.plainSubstrByWidth(this.statusMessage.getString(), this.width - MARGIN * 2);
            guiGraphics.drawString(this.font, text, MARGIN, statusY, this.statusError ? COLOR_ERROR : COLOR_SUCCESS, false);
        }
    }

    private void drawLabel(GuiGraphics guiGraphics, String key, int row) {
        guiGraphics.drawString(this.font, Component.translatable(key), MARGIN, FIELD_TOP + row * ROW_HEIGHT + 4, COLOR_TEXT, false);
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