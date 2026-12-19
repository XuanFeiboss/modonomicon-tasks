package com.xuanfeiboss.modonomicon_tasks.client;

import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.klikli_dev.modonomicon.client.gui.book.BookContentRenderer;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.client.render.page.BookPageRenderer;
import com.klikli_dev.modonomicon.util.GuiGraphicsExt;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.task.TaskClientCache;
import com.xuanfeiboss.modonomicon_tasks.task.TaskClientState;
import com.xuanfeiboss.modonomicon_tasks.task.TaskInventoryHelper;
import com.xuanfeiboss.modonomicon_tasks.task.TaskItemRequirement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive task board rendered inside Modonomicon's original book page.
 *
 * <p>It directly reuses Modonomicon's rendering pipeline and helpers:
 * {@link BookPageRenderer} (title/text rendering, markdown layout, widget registration),
 * {@link com.klikli_dev.modonomicon.client.gui.book.entry.ContentRenderingScreen#renderItemStack}
 * for item icons and item tooltips, {@link BookContentRenderer#drawLock} for lock badges,
 * {@link BookButton}-derived buttons and {@link GuiGraphicsExt} for text drawing.</p>
 */
public class BookTaskPageRenderer extends BookPageRenderer<BookTaskPage> {
    private static final int VISIBLE_ROWS = 3;
    private static final int ROW_HEIGHT = 18;
    private static final int BUTTON_HEIGHT = 14;
    private static final int BUTTON_Y = BookEntryScreen.PAGE_HEIGHT - BUTTON_HEIGHT - 2; // 139
    private static final int REQUIREMENT_ICON_X = 2;
    private static final int REQUIREMENT_ICON_Y = BUTTON_Y - 1; // 138, 16x16 icon ends at 154
    private static final int COMPLETE_BUTTON_X = (BookEntryScreen.PAGE_WIDTH - 64) / 2; // 30, centered under the requirement
    private static final int COMPLETE_BUTTON_WIDTH = 64;

    private static final int COLOR_TEXT = 0xFF2E2418;
    private static final int COLOR_MUTED = 0xFF6F6455;
    private static final int COLOR_COMPLETED = 0xFF2F6B2F;
    private static final int COLOR_PROGRESS = 0xFFB07A12;
    private static final int COLOR_ROW_SELECTED = 0x337A6240;
    private static final int COLOR_ROW_HOVER = 0x187A6240;
    private static final int COLOR_ACCENT = 0xFF7A6240;

    private TaskUiMemory.Memory memory;

    private TaskButton scrollUpButton;
    private TaskButton scrollDownButton;
    private TaskButton completeButton;
    private TaskButton editButton;

    private int textY;
    private int listTop;
    private int scrollOffset;

    // Bounds of the description area from the last render, used for markdown link clicks.
    private int descBoundsX;
    private int descBoundsY;
    private int descBoundsWidth;
    private int descBoundsHeight;
    private int detailTitleY;

    public BookTaskPageRenderer(BookTaskPage page) {
        super(page);
    }

    @Override
    public void onBeginDisplayPage(BookEntryScreen parentScreen, int left, int top) {
        super.onBeginDisplayPage(parentScreen, left, top);

        this.memory = TaskUiMemory.get(this.page);
        this.textY = this.page.hasTitle() ? (this.page.showTitleSeparator() ? 17 : 9) : 2;
        this.listTop = this.textY + (this.page.hasText() ? 21 : 0);
        this.scrollOffset = 0;

        final int scrollX = BookEntryScreen.PAGE_WIDTH - 10;
        this.scrollUpButton = new TaskButton(parentScreen, scrollX, this.listTop + 2, 10, 10,
                () -> this.visibleTasks().size() > VISIBLE_ROWS,
                () -> this.scrollOffset > 0,
                () -> Component.translatable("gui.modonomicon_tasks.scroll_up"),
                () -> List.of(Component.translatable("gui.modonomicon_tasks.tooltip.scroll_up")),
                button -> this.scroll(-1));
        this.addButton(this.scrollUpButton);

        this.scrollDownButton = new TaskButton(parentScreen, scrollX, this.listTop + 40, 10, 10,
                () -> this.visibleTasks().size() > VISIBLE_ROWS,
                () -> this.scrollOffset < this.maxScroll(),
                () -> Component.translatable("gui.modonomicon_tasks.scroll_down"),
                () -> List.of(Component.translatable("gui.modonomicon_tasks.tooltip.scroll_down")),
                button -> this.scroll(1));
        this.addButton(this.scrollDownButton);

        this.completeButton = new TaskButton(parentScreen, COMPLETE_BUTTON_X, BUTTON_Y, COMPLETE_BUTTON_WIDTH, BUTTON_HEIGHT,
                this::canCompleteSelected,
                this::canCompleteSelected,
                () -> Component.translatable("gui.modonomicon_tasks.complete"),
                () -> List.of(Component.translatable("gui.modonomicon_tasks.tooltip.complete")),
                button -> this.completeSelected());
        this.addButton(this.completeButton);

        // In-game visual editor entry point (shown only to players with editor permission).
        this.editButton = new TaskButton(parentScreen, BookEntryScreen.PAGE_WIDTH - 30, 0, 30, 11,
                TaskClientCache::canEdit,
                TaskClientCache::canEdit,
                () -> Component.translatable("gui.modonomicon_tasks.edit"),
                () -> List.of(Component.translatable("gui.modonomicon_tasks.tooltip.edit")),
                button -> ModNetworkClient.requestEditorOpen());
        this.addButton(this.editButton);

        // Ask the server for a fresh snapshot whenever the page is shown.
        ModNetworkClient.requestTaskState();
    }

    @Override
    public void onEndDisplayPage(BookEntryScreen parentScreen) {
        super.onEndDisplayPage(parentScreen);
        this.memory = null;
    }

    // ---------------------------------------------------------------------
    // Rendering
    // ---------------------------------------------------------------------

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float ticks) {
        if (this.page.hasTitle()) {
            this.renderTitle(guiGraphics, this.page.getTitle(), this.page.showTitleSeparator(), BookEntryScreen.PAGE_WIDTH / 2, 0);
        }
        if (this.page.hasText()) {
            this.renderBookTextHolder(guiGraphics, this.page.getText(), 0, this.textY, BookEntryScreen.PAGE_WIDTH, 18);
        }

        List<TaskDefinition> tasks = this.visibleTasks();
        if (tasks.isEmpty()) {
            Component empty = Component.translatable("gui.modonomicon_tasks.no_tasks");
            int x = (BookEntryScreen.PAGE_WIDTH - this.font.width(empty)) / 2;
            GuiGraphicsExt.drawString(guiGraphics, this.font, empty, x, this.listTop + 20, COLOR_MUTED, false);
            this.drawHoverEffect(guiGraphics, mouseX, mouseY);
            return;
        }

        TaskDefinition selected = this.ensureSelection(tasks);
        this.scrollOffset = Mth.clamp(this.scrollOffset, 0, this.maxScroll());

        int listWidth = tasks.size() > VISIBLE_ROWS ? BookEntryScreen.PAGE_WIDTH - 12 : BookEntryScreen.PAGE_WIDTH;
        int visibleRows = Math.min(VISIBLE_ROWS, tasks.size());

        for (int row = 0; row < visibleRows; row++) {
            int index = this.scrollOffset + row;
            if (index >= tasks.size()) {
                break;
            }
            TaskDefinition task = tasks.get(index);
            int rowY = this.listTop + row * ROW_HEIGHT;
            boolean isSelected = task.id().equals(this.memory.selectedTaskId);
            boolean hovered = mouseX >= 0 && mouseX <= listWidth && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT - 1;

            if (isSelected) {
                guiGraphics.fill(0, rowY, listWidth, rowY + ROW_HEIGHT - 1, COLOR_ROW_SELECTED);
                guiGraphics.fill(0, rowY, 2, rowY + ROW_HEIGHT - 1, COLOR_ACCENT);
            } else if (hovered) {
                guiGraphics.fill(0, rowY, listWidth, rowY + ROW_HEIGHT - 1, COLOR_ROW_HOVER);
            }

            boolean completed = this.isCompleted(task);
            boolean available = this.isAvailable(task);

            // Original Modonomicon item renderer (draws item + count decorations + item tooltip)
            this.parentScreen.renderItemStack(guiGraphics, 2, rowY + 1, mouseX, mouseY, task.icon());

            Component title = task.displayTitle();
            int titleColor = completed ? COLOR_COMPLETED : (available ? this.titleColor() : COLOR_MUTED);
            String clipped = this.font.plainSubstrByWidth(title.getString(), Math.max(10, listWidth - 22 - 20));
            GuiGraphicsExt.drawString(guiGraphics, this.font, clipped, 21, rowY + 4, titleColor, false);

            if (completed) {
                GuiGraphicsExt.drawString(guiGraphics, this.font, "✔", listWidth - 13, rowY + 4, COLOR_COMPLETED, false);
            } else if (!available) {
                // Original Modonomicon lock badge
                BookContentRenderer.drawLock(guiGraphics, this.page.getBook(), listWidth - 17, rowY + 1);
            } else if (task.submit() != null) {
                int submitted = this.submitted(task);
                if (submitted > 0) {
                    String progress = submitted + "/" + task.submit().count();
                    int px = listWidth - this.font.width(progress) - 2;
                    GuiGraphicsExt.drawString(guiGraphics, this.font, progress, px, rowY + 4, COLOR_PROGRESS, false);
                }
            }

            if (hovered && !available) {
                this.parentScreen.setTooltip(this.lockTooltip(task));
            }
        }

        if (selected != null) {
            this.renderDetail(guiGraphics, selected, mouseX, mouseY, visibleRows);
        }

        this.drawHoverEffect(guiGraphics, mouseX, mouseY);
    }

    private void renderDetail(GuiGraphics guiGraphics, TaskDefinition task, int mouseX, int mouseY, int visibleRows) {
        int detailTitleY = this.listTop + visibleRows * ROW_HEIGHT + 4;
        this.detailTitleY = detailTitleY;

        boolean completed = this.isCompleted(task);
        boolean available = this.isAvailable(task);
        TaskItemRequirement requirement = task.submit();
        int submitted = this.submitted(task);
        int remaining = requirement == null ? 0 : Math.max(0, requirement.count() - submitted);

        // Detail title (scaled down if it does not fit)
        Component title = task.displayTitle();
        float titleWidth = this.font.width(title);
        float titleScale = titleWidth > BookEntryScreen.PAGE_WIDTH ? BookEntryScreen.PAGE_WIDTH / titleWidth : 1.0f;
        guiGraphics.pose().pushPose();
        if (titleScale != 1.0f) {
            guiGraphics.pose().translate(0, detailTitleY, 0);
            guiGraphics.pose().scale(titleScale, titleScale, 1.0f);
            GuiGraphicsExt.drawString(guiGraphics, this.font, title, 0.0f, 0.0f, completed ? COLOR_COMPLETED : this.titleColor(), false);
        } else {
            GuiGraphicsExt.drawString(guiGraphics, this.font, title, 0.0f, detailTitleY, completed ? COLOR_COMPLETED : this.titleColor(), false);
        }
        guiGraphics.pose().popPose();

        // Task description via Modonomicon's markdown renderer; the bottom row is reserved for the Thaumcraft-style requirement icon.
        int descY = detailTitleY + 11;
        int descHeight = Math.max(0, REQUIREMENT_ICON_Y - 3 - descY);
        if (descHeight >= 8 && !task.description().isEmpty()) {
            var bounds = this.getBookTextHolderBounds(0, descY, BookEntryScreen.PAGE_WIDTH, descHeight);
            this.descBoundsX = bounds.x;
            this.descBoundsY = bounds.y;
            this.descBoundsWidth = bounds.width;
            this.descBoundsHeight = bounds.height;
            this.renderBookTextHolder(guiGraphics, task.description(), 0, descY, BookEntryScreen.PAGE_WIDTH, descHeight);
        } else {
            this.descBoundsX = 0;
            this.descBoundsY = 0;
            this.descBoundsWidth = 0;
            this.descBoundsHeight = 0;
        }

        if (completed) {
            // Like a completed Thaumcraft stage, satisfied requirements are replaced by a small completion mark.
            Component done = Component.translatable("gui.modonomicon_tasks.status.completed");
            GuiGraphicsExt.drawString(guiGraphics, this.font, done, REQUIREMENT_ICON_X, BUTTON_Y + 3, COLOR_COMPLETED, false);
        } else if (!available) {
            Component locked = Component.translatable("gui.modonomicon_tasks.status.locked");
            GuiGraphicsExt.drawString(guiGraphics, this.font, locked, REQUIREMENT_ICON_X, BUTTON_Y + 3, COLOR_MUTED, false);
        } else if (requirement != null) {
            int have = this.mc.player != null ? TaskInventoryHelper.countMatching(this.mc.player, requirement) : 0;
            boolean ready = remaining > 0 && have >= remaining;
            int iconCount = completed ? 1 : Mth.clamp(Math.max(1, remaining), 1, 64);
            ItemStack icon = requirement.displayStack().copyWithCount(iconCount);

            // Reuse Modonomicon's item renderer for the icon + count decorations, but pass off-screen mouse coordinates
            // so we can replace the vanilla tooltip with the complete requirement list.
            this.parentScreen.renderItemStack(guiGraphics, REQUIREMENT_ICON_X, REQUIREMENT_ICON_Y, -100, -100, icon);

            if (ready) {
                // Thaumcraft draws a green check over satisfied requirement icons; mirror that cue here.
                guiGraphics.fill(REQUIREMENT_ICON_X + 7, REQUIREMENT_ICON_Y - 1, REQUIREMENT_ICON_X + 17, REQUIREMENT_ICON_Y + 9, 0xCCF1E5C6);
                GuiGraphicsExt.drawString(guiGraphics, this.font, "✔", REQUIREMENT_ICON_X + 8, REQUIREMENT_ICON_Y, COLOR_COMPLETED, false);
            }

            boolean hoveringRequirement = mouseX >= REQUIREMENT_ICON_X && mouseX < REQUIREMENT_ICON_X + 16
                    && mouseY >= REQUIREMENT_ICON_Y && mouseY < REQUIREMENT_ICON_Y + 16;
            if (hoveringRequirement) {
                this.parentScreen.setTooltip(this.requirementTooltip(requirement, submitted, remaining, have));
            }
        } else if (task.hasAutoCompletion()) {
            Component auto = Component.translatable("gui.modonomicon_tasks.status.auto");
            int width = this.font.width(auto);
            float scale = width > BookEntryScreen.PAGE_WIDTH ? BookEntryScreen.PAGE_WIDTH / (float) width : 1.0f;
            guiGraphics.pose().pushPose();
            if (scale != 1.0f) {
                guiGraphics.pose().translate(0, BUTTON_Y + 3, 0);
                guiGraphics.pose().scale(scale, scale, 1.0f);
                GuiGraphicsExt.drawString(guiGraphics, this.font, auto, 0.0f, 0.0f, COLOR_MUTED, false);
            } else {
                GuiGraphicsExt.drawString(guiGraphics, this.font, auto, 0.0f, BUTTON_Y + 3, COLOR_MUTED, false);
            }
            guiGraphics.pose().popPose();
        }

        // Locked task tooltip when hovering anywhere in the detail area
        if (!available && mouseY >= detailTitleY && mouseY <= BUTTON_Y + BUTTON_HEIGHT) {
            this.parentScreen.setTooltip(this.lockTooltip(task));
        }
    }

    private List<Component> requirementTooltip(TaskItemRequirement requirement, int submitted, int remaining, int have) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(requirement.describe()).withStyle(ChatFormatting.DARK_PURPLE));
        lines.add(Component.translatable("tooltip.modonomicon_tasks.requirement.required", requirement.count())
                .withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("gui.modonomicon_tasks.progress", submitted, requirement.count())
                .withStyle(ChatFormatting.GRAY));
        if (remaining > 0) {
            ChatFormatting haveColor = have >= remaining ? ChatFormatting.GREEN : ChatFormatting.RED;
            lines.add(Component.translatable("gui.modonomicon_tasks.have", have).withStyle(haveColor));
            if (have >= remaining) {
                lines.add(Component.translatable("tooltip.modonomicon_tasks.requirement.ready")
                        .withStyle(ChatFormatting.GREEN));
            } else {
                lines.add(Component.translatable("tooltip.modonomicon_tasks.requirement.missing", remaining - have)
                        .withStyle(ChatFormatting.GOLD));
            }
        }
        lines.add(Component.translatable(requirement.consume()
                        ? "tooltip.modonomicon_tasks.requirement.consume"
                        : "tooltip.modonomicon_tasks.requirement.keep")
                .withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    private void drawHoverEffect(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        Style style = this.getClickedComponentStyleAt(mouseX, mouseY);
        if (style != null) {
            this.parentScreen.renderComponentHoverEffect(guiGraphics, style, mouseX, mouseY);
        }
    }

    // ---------------------------------------------------------------------
    // Mouse interaction
    // ---------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<TaskDefinition> tasks = this.visibleTasks();
            int listWidth = tasks.size() > VISIBLE_ROWS ? BookEntryScreen.PAGE_WIDTH - 12 : BookEntryScreen.PAGE_WIDTH;
            int visibleRows = Math.min(VISIBLE_ROWS, tasks.size());
            if (mouseX >= 0 && mouseX <= listWidth && mouseY >= this.listTop && mouseY < this.listTop + visibleRows * ROW_HEIGHT) {
                int row = (int) ((mouseY - this.listTop) / ROW_HEIGHT);
                int index = this.scrollOffset + row;
                if (row >= 0 && row < visibleRows && index >= 0 && index < tasks.size()) {
                    this.select(tasks.get(index));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Nullable
    @Override
    public Style getClickedComponentStyleAt(double mouseX, double mouseY) {
        if (mouseX > 0 && mouseY > 0) {
            if (this.page.hasTitle()) {
                Style titleStyle = this.getClickedComponentStyleAtForTitle(
                        this.page.getTitle(), BookEntryScreen.PAGE_WIDTH / 2, 0, mouseX, mouseY);
                if (titleStyle != null) {
                    return titleStyle;
                }
            }
            if (this.page.hasText()) {
                var bounds = this.getBookTextHolderBounds(0, this.textY, BookEntryScreen.PAGE_WIDTH, 18);
                Style textStyle = this.getClickedComponentStyleAtForTextHolder(
                        this.page.getText(), bounds.x, bounds.y, bounds.width, bounds.height, mouseX, mouseY);
                if (textStyle != null) {
                    return textStyle;
                }
            }
            if (this.descBoundsWidth > 0 && this.descBoundsHeight > 0) {
                TaskDefinition selected = this.selectedTask();
                if (selected != null) {
                    Style descStyle = this.getClickedComponentStyleAtForTextHolder(
                            selected.description(), this.descBoundsX, this.descBoundsY,
                            this.descBoundsWidth, this.descBoundsHeight, mouseX, mouseY);
                    if (descStyle != null) {
                        return descStyle;
                    }
                }
            }
        }
        return super.getClickedComponentStyleAt(mouseX, mouseY);
    }

    // ---------------------------------------------------------------------
    // Task list, selection and actions
    // ---------------------------------------------------------------------

    private List<TaskDefinition> visibleTasks() {
        List<TaskDefinition> result = new ArrayList<>();
        for (TaskDefinition task : this.page.getTasks()) {
            if (task.hideWhenLocked() && !this.isAvailable(task)) {
                continue;
            }
            result.add(task);
        }
        return result;
    }

    private int maxScroll() {
        return Math.max(0, this.visibleTasks().size() - VISIBLE_ROWS);
    }

    private void scroll(int delta) {
        this.scrollOffset = Mth.clamp(this.scrollOffset + delta, 0, this.maxScroll());
    }

    private void ensureVisible(int index) {
        if (index < 0) {
            return;
        }
        if (index < this.scrollOffset) {
            this.scrollOffset = index;
        } else if (index >= this.scrollOffset + VISIBLE_ROWS) {
            this.scrollOffset = index - VISIBLE_ROWS + 1;
        }
        this.scrollOffset = Mth.clamp(this.scrollOffset, 0, this.maxScroll());
    }

    @Nullable
    private TaskDefinition ensureSelection(List<TaskDefinition> tasks) {
        if (this.memory == null || tasks.isEmpty()) {
            return null;
        }
        TaskDefinition current = null;
        int currentIndex = -1;
        if (this.memory.selectedTaskId != null) {
            for (int i = 0; i < tasks.size(); i++) {
                if (tasks.get(i).id().equals(this.memory.selectedTaskId)) {
                    current = tasks.get(i);
                    currentIndex = i;
                    break;
                }
            }
        }

        if (current == null) {
            current = this.pickDefault(tasks);
            currentIndex = tasks.indexOf(current);
            this.memory.selectedTaskId = current.id();
            this.memory.selectedWasCompleted = this.isCompleted(current);
            this.ensureVisible(currentIndex);
            return current;
        }

        boolean completedNow = this.isCompleted(current);
        if (!this.memory.selectedWasCompleted && completedNow) {
            TaskDefinition next = this.pickAvailableIncomplete(tasks);
            if (next != null && next != current) {
                current = next;
                currentIndex = tasks.indexOf(next);
                this.memory.selectedTaskId = next.id();
                    this.memory.selectedWasCompleted = this.isCompleted(next);
                this.ensureVisible(currentIndex);
                return current;
            }
        }
        this.memory.selectedWasCompleted = completedNow;
        this.ensureVisible(currentIndex);
        return current;
    }

    private TaskDefinition pickDefault(List<TaskDefinition> tasks) {
        TaskDefinition availableIncomplete = this.pickAvailableIncomplete(tasks);
        if (availableIncomplete != null) {
            return availableIncomplete;
        }
        for (TaskDefinition task : tasks) {
            if (!this.isCompleted(task)) {
                return task;
            }
        }
        return tasks.get(0);
    }

    @Nullable
    private TaskDefinition pickAvailableIncomplete(List<TaskDefinition> tasks) {
        for (TaskDefinition task : tasks) {
            if (!this.isCompleted(task) && this.isAvailable(task)) {
                return task;
            }
        }
        return null;
    }

    private void select(TaskDefinition task) {
        if (this.memory == null) {
            return;
        }
        if (!task.id().equals(this.memory.selectedTaskId)) {
            this.memory.selectedTaskId = task.id();
        }
        this.memory.selectedWasCompleted = this.isCompleted(task);
    }

    @Nullable
    private TaskDefinition selectedTask() {
        if (this.memory == null || this.memory.selectedTaskId == null) {
            return null;
        }
        for (TaskDefinition task : this.visibleTasks()) {
            if (task.id().equals(this.memory.selectedTaskId)) {
                return task;
            }
        }
        return null;
    }

    private int remaining(TaskDefinition task) {
        TaskItemRequirement requirement = task.submit();
        if (requirement == null) {
            return 0;
        }
        return Math.max(0, requirement.count() - this.submitted(task));
    }

    /**
     * The Complete button only appears when the selected task needs items, is unlocked and not yet done,
     * and the player's inventory currently holds enough matching items to finish the remaining requirement.
     */
    private boolean canCompleteSelected() {
        TaskDefinition task = this.selectedTask();
        if (task == null || task.submit() == null || this.mc.player == null) {
            return false;
        }
        if (!this.isAvailable(task) || this.isCompleted(task)) {
            return false;
        }
        int remaining = this.remaining(task);
        if (remaining <= 0) {
            return false;
        }
        return TaskInventoryHelper.countMatching(this.mc.player, task.submit()) >= remaining;
    }

    private void completeSelected() {
        TaskDefinition task = this.selectedTask();
        if (task == null || task.submit() == null || !this.canCompleteSelected()) {
            return;
        }
        int remaining = this.remaining(task);
        if (remaining <= 0) {
            return;
        }
        // Server consumes the full remaining amount (if consume=true), completes the task and syncs the new snapshot.
        ModNetworkClient.submitTask(task.id(), remaining);
    }

    // ---------------------------------------------------------------------
    // Client-side state helpers
    // ---------------------------------------------------------------------

    private boolean isCompleted(TaskDefinition task) {
        return TaskClientCache.isCompleted(task.id());
    }

    private int submitted(TaskDefinition task) {
        return TaskClientCache.getSubmitted(task.id());
    }

    private boolean isAvailable(TaskDefinition task) {
        TaskClientState state = TaskClientCache.get(task.id());
        if (state != null) {
            return state.available();
        }
        // Snapshot not received yet: treat tasks without a server-side condition as available.
        return task.availabilityCondition() == null;
    }

    private List<Component> lockTooltip(TaskDefinition task) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.modonomicon_tasks.task_locked").withStyle(ChatFormatting.GRAY));
        var condition = task.availabilityCondition();
        if (condition != null && this.mc.player != null) {
            var page = task.ownerPage();
            if (page != null && page.getBook() != null) {
                var tooltip = condition.getTooltip(this.mc.player, BookConditionContext.of(page.getBook(), page));
                if (tooltip != null && !tooltip.isEmpty()) {
                    lines.addAll(tooltip);
                }
            }
        }
        return lines;
    }

    private int titleColor() {
        int color = this.page.getBook().getDefaultTitleColor();
        return color == 0 ? 0xFF000000 : color;
    }
}