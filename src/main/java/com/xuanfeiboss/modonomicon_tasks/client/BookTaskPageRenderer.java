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
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Task page rendered inside Modonomicon's original book page.
 *
 * <p>The upper area keeps the exact original Modonomicon text page layout (title, separator and
 * full markdown body text). Only a native-looking bottom hint row remains: original-style pixel
 * glyph buttons, the original padlock sprite, item rendering with a compact hover tooltip, and a
 * checkmark glyph button that appears once the player carries enough items.</p>
 */
public class BookTaskPageRenderer extends BookPageRenderer<BookTaskPage> {
    private static final int ICON_SIZE = 16;
    private static final int REQUIREMENT_ICON_X = 2;
    private static final int REQUIREMENT_ICON_Y = BookEntryScreen.PAGE_HEIGHT - ICON_SIZE - 1; // 138
    private static final int COMPLETE_BUTTON_X = (BookEntryScreen.PAGE_WIDTH - ICON_SIZE) / 2; // 54
    private static final int EDIT_BUTTON_X = BookEntryScreen.PAGE_WIDTH - ICON_SIZE - 1; // 107
    private static final int BUTTON_Y = REQUIREMENT_ICON_Y;
    private static final int EDIT_BUTTON_Y = 1;

    private TaskUiMemory.Memory memory;

    private TaskButton completeButton;
    private TaskButton editButton;

    /** Matches Modonomicon's BookTextPageRenderer text baseline: 17 (with separator), 7 (title only) or -4 (no title). */
    private int textY;

    public BookTaskPageRenderer(BookTaskPage page) {
        super(page);
    }

    @Override
    public void onBeginDisplayPage(BookEntryScreen parentScreen, int left, int top) {
        super.onBeginDisplayPage(parentScreen, left, top);

        this.memory = TaskUiMemory.get(this.page);
        this.textY = this.page.hasTitle() ? (this.page.showTitleSeparator() ? 17 : 7) : -4;

        this.completeButton = new TaskButton(parentScreen, COMPLETE_BUTTON_X, BUTTON_Y,
                TaskButton.U_CHECK_NORMAL, TaskButton.U_CHECK_HOVER,
                this::canCompleteSelected,
                this::completeButtonTooltip,
                button -> this.completeSelected());
        this.addButton(this.completeButton);

        // In-game visual editor entry point (shown only to players with editor permission).
        this.editButton = new TaskButton(parentScreen, EDIT_BUTTON_X, EDIT_BUTTON_Y,
                TaskButton.U_EDIT_NORMAL, TaskButton.U_EDIT_HOVER,
                TaskClientCache::canEdit,
                () -> List.of(Component.translatable("gui.modonomicon_tasks.tooltip.edit")),
                button -> ModNetworkClient.requestEditorOpen());
        this.addButton(this.editButton);

        // Select the default task early so the Complete button's visibility is correct on the first frame.
        List<TaskDefinition> tasks = this.visibleTasks();
        if (!tasks.isEmpty()) {
            this.ensureSelection(tasks);
        }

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
        if (this.completeButton != null) {
            this.completeButton.refresh();
        }
        if (this.editButton != null) {
            this.editButton.refresh();
        }
        if (this.page.hasTitle()) {
            this.renderTitle(guiGraphics, this.page.getTitle(), this.page.showTitleSeparator(), BookEntryScreen.PAGE_WIDTH / 2, 0);
        }
        if (this.page.hasText()) {
            // Full original-style page body, leaving only the bottom hint row untouched.
            int textHeight = Math.max(8, REQUIREMENT_ICON_Y - 3 - this.textY);
            this.renderBookTextHolder(guiGraphics, this.page.getText(), 0, this.textY, BookEntryScreen.PAGE_WIDTH, textHeight);
        }

        List<TaskDefinition> tasks = this.visibleTasks();
        if (tasks.isEmpty()) {
            Component empty = Component.translatable("gui.modonomicon_tasks.no_tasks");
            GuiGraphicsExt.drawString(guiGraphics, this.font, empty, REQUIREMENT_ICON_X, BUTTON_Y + 4, this.bookTextColor(), false);
        } else {
            TaskDefinition selected = this.ensureSelection(tasks);
            if (selected != null) {
                int index = tasks.indexOf(selected);
                this.renderBottomRow(guiGraphics, selected, mouseX, mouseY, index + 1, tasks.size());
            }
        }

        this.drawHoverEffect(guiGraphics, mouseX, mouseY);
    }

    private void renderBottomRow(GuiGraphics guiGraphics, TaskDefinition task, int mouseX, int mouseY,
                                 int taskIndex, int taskCount) {
        boolean completed = this.isCompleted(task);
        boolean available = this.isAvailable(task);
        TaskItemRequirement requirement = task.submit();
        int submitted = this.submitted(task);
        int remaining = requirement == null ? 0 : Math.max(0, requirement.count() - submitted);
        boolean hoveringBottomRow = mouseX >= 0 && mouseX <= BookEntryScreen.PAGE_WIDTH
                && mouseY >= REQUIREMENT_ICON_Y && mouseY <= BookEntryScreen.PAGE_HEIGHT;

        if (completed) {
            // Native-style completed glyph (green pixel check, same palette family as Modonomicon sprites).
            this.drawGlyph(guiGraphics, REQUIREMENT_ICON_X, REQUIREMENT_ICON_Y, TaskButton.U_CHECK_GREEN);
            if (hoveringBottomRow) {
                this.parentScreen.setTooltip(this.statusTooltip(task, taskIndex, taskCount, true));
            }
        } else if (!available) {
            // Original Modonomicon padlock sprite + its standard tooltip behaviour.
            BookContentRenderer.drawLock(guiGraphics, this.page.getBook(), REQUIREMENT_ICON_X, REQUIREMENT_ICON_Y);
            if (hoveringBottomRow) {
                this.parentScreen.setTooltip(this.lockTooltip(task));
            }
        } else if (requirement != null) {
            int have = this.mc.player != null ? TaskInventoryHelper.countMatching(this.mc.player, requirement) : 0;
            boolean ready = remaining > 0 && have >= remaining;
            int iconCount = Mth.clamp(Math.max(1, remaining), 1, 64);
            ItemStack icon = requirement.displayStack().copyWithCount(iconCount);

            // Reuse Modonomicon's item renderer for the icon + count decorations, but pass off-screen mouse coordinates
            // so we can replace the vanilla item tooltip with the complete requirement list.
            this.parentScreen.renderItemStack(guiGraphics, REQUIREMENT_ICON_X, REQUIREMENT_ICON_Y, -100, -100, icon);

            if (ready) {
                // Small green check pinned to the icon corner instead of a bulky white box.
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(REQUIREMENT_ICON_X + 8, REQUIREMENT_ICON_Y - 2, 0);
                guiGraphics.pose().scale(0.5f, 0.5f, 1.0f);
                guiGraphics.blit(TaskButton.TEXTURE, 0, 0, TaskButton.U_CHECK_GREEN, 0,
                        TaskButton.SIZE, TaskButton.SIZE, TaskButton.TEXTURE_WIDTH, TaskButton.TEXTURE_HEIGHT);
                guiGraphics.pose().popPose();
            }

            boolean hoveringRequirement = mouseX >= REQUIREMENT_ICON_X && mouseX < REQUIREMENT_ICON_X + 16
                    && mouseY >= REQUIREMENT_ICON_Y && mouseY < REQUIREMENT_ICON_Y + 16;
            if (hoveringRequirement) {
                this.parentScreen.setTooltip(this.requirementTooltip(task, requirement, submitted, remaining, have, taskIndex, taskCount));
            }
        } else if (task.isManualCompletion()) {
            // No requirements: the centered check button itself acts as the bottom task hint.
            if (hoveringBottomRow) {
                this.parentScreen.setTooltip(this.manualTooltip(task, taskIndex, taskCount));
            }
        } else if (task.hasAutoCompletion()) {
            // Native-style hourglass glyph for condition-completed tasks.
            this.drawGlyph(guiGraphics, REQUIREMENT_ICON_X, REQUIREMENT_ICON_Y, TaskButton.U_HOURGLASS);
            if (hoveringBottomRow) {
                this.parentScreen.setTooltip(this.autoTooltip(task, taskIndex, taskCount));
            }
        }
    }

    private void drawGlyph(GuiGraphics guiGraphics, int x, int y, int u) {
        guiGraphics.blit(TaskButton.TEXTURE, x, y, u, 0,
                TaskButton.SIZE, TaskButton.SIZE, TaskButton.TEXTURE_WIDTH, TaskButton.TEXTURE_HEIGHT);
    }

    private List<Component> requirementTooltip(TaskDefinition task, TaskItemRequirement requirement, int submitted,
                                               int remaining, int have, int taskIndex, int taskCount) {
        List<Component> lines = new ArrayList<>();
        lines.add(task.displayTitle().copy().withStyle(ChatFormatting.WHITE));
        this.appendDescription(lines, task);
        lines.add(Component.literal(requirement.describe()).withStyle(ChatFormatting.WHITE));
        lines.add(Component.translatable("tooltip.modonomicon_tasks.requirement.required", requirement.count())
                .withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("gui.modonomicon_tasks.progress", submitted, requirement.count())
                .withStyle(ChatFormatting.GRAY));
        if (remaining > 0) {
            ChatFormatting haveColor = have >= remaining ? ChatFormatting.GREEN : ChatFormatting.GRAY;
            lines.add(Component.translatable("gui.modonomicon_tasks.have", have).withStyle(haveColor));
            if (have >= remaining) {
                lines.add(Component.translatable("tooltip.modonomicon_tasks.requirement.ready")
                        .withStyle(ChatFormatting.GREEN));
            } else {
                lines.add(Component.translatable("tooltip.modonomicon_tasks.requirement.missing", remaining - have)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        lines.add(Component.translatable(requirement.consume()
                        ? "tooltip.modonomicon_tasks.requirement.consume"
                        : "tooltip.modonomicon_tasks.requirement.keep")
                .withStyle(ChatFormatting.DARK_GRAY));
        this.appendSwitchHint(lines, taskIndex, taskCount);
        return lines;
    }

    private List<Component> statusTooltip(TaskDefinition task, int taskIndex, int taskCount, boolean completed) {
        List<Component> lines = new ArrayList<>();
        lines.add(task.displayTitle().copy().withStyle(ChatFormatting.WHITE));
        lines.add(Component.translatable(completed
                        ? "gui.modonomicon_tasks.status.completed"
                        : "gui.modonomicon_tasks.status.auto")
                .withStyle(completed ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        this.appendDescription(lines, task);
        this.appendSwitchHint(lines, taskIndex, taskCount);
        return lines;
    }

    private List<Component> autoTooltip(TaskDefinition task, int taskIndex, int taskCount) {
        return this.statusTooltip(task, taskIndex, taskCount, false);
    }

    private List<Component> manualTooltip(TaskDefinition task, int taskIndex, int taskCount) {
        List<Component> lines = new ArrayList<>();
        lines.add(task.displayTitle().copy().withStyle(ChatFormatting.WHITE));
        lines.add(Component.translatable("gui.modonomicon_tasks.status.manual").withStyle(ChatFormatting.GREEN));
        this.appendDescription(lines, task);
        this.appendSwitchHint(lines, taskIndex, taskCount);
        return lines;
    }

    private List<Component> completeButtonTooltip() {
        TaskDefinition task = this.selectedTask();
        if (task != null && task.isManualCompletion()) {
            return List.of(Component.translatable("gui.modonomicon_tasks.tooltip.complete_manual"));
        }
        return List.of(Component.translatable("gui.modonomicon_tasks.tooltip.complete"));
    }

    private void appendDescription(List<Component> lines, TaskDefinition task) {
        String description = task.plainDescription();
        if (description != null && !description.isBlank()) {
            for (String line : description.split("\\R")) {
                if (!line.isBlank()) {
                    lines.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }

    private void appendSwitchHint(List<Component> lines, int taskIndex, int taskCount) {
        if (taskCount > 1) {
            lines.add(Component.translatable("tooltip.modonomicon_tasks.switch_task", taskIndex, taskCount)
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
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
        if (button == 0 && mouseX >= 0 && mouseX <= BookEntryScreen.PAGE_WIDTH
                && mouseY >= REQUIREMENT_ICON_Y && mouseY <= BookEntryScreen.PAGE_HEIGHT) {
            List<TaskDefinition> tasks = this.visibleTasks();
            if (tasks.size() > 1) {
                this.selectNext(tasks);
                return true;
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
                int textHeight = Math.max(8, REQUIREMENT_ICON_Y - 3 - this.textY);
                var bounds = this.getBookTextHolderBounds(0, this.textY, BookEntryScreen.PAGE_WIDTH, textHeight);
                Style textStyle = this.getClickedComponentStyleAtForTextHolder(
                        this.page.getText(), bounds.x, bounds.y, bounds.width, bounds.height, mouseX, mouseY);
                if (textStyle != null) {
                    return textStyle;
                }
            }
        }
        return super.getClickedComponentStyleAt(mouseX, mouseY);
    }

    // ---------------------------------------------------------------------
    // Task selection and actions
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

    @Nullable
    private TaskDefinition ensureSelection(List<TaskDefinition> tasks) {
        if (this.memory == null || tasks.isEmpty()) {
            return null;
        }
        TaskDefinition current = null;
        if (this.memory.selectedTaskId != null) {
            for (TaskDefinition task : tasks) {
                if (task.id().equals(this.memory.selectedTaskId)) {
                    current = task;
                    break;
                }
            }
        }

        if (current == null) {
            current = this.pickDefault(tasks);
            this.memory.selectedTaskId = current.id();
            this.memory.selectedWasCompleted = this.isCompleted(current);
            return current;
        }

        boolean completedNow = this.isCompleted(current);
        if (!this.memory.selectedWasCompleted && completedNow) {
            TaskDefinition next = this.pickAvailableIncomplete(tasks);
            if (next != null && next != current) {
                current = next;
                this.memory.selectedTaskId = next.id();
                this.memory.selectedWasCompleted = this.isCompleted(next);
                return current;
            }
        }
        this.memory.selectedWasCompleted = completedNow;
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

    private void selectNext(List<TaskDefinition> tasks) {
        if (this.memory == null || tasks.isEmpty()) {
            return;
        }
        int currentIndex = -1;
        if (this.memory.selectedTaskId != null) {
            for (int i = 0; i < tasks.size(); i++) {
                if (tasks.get(i).id().equals(this.memory.selectedTaskId)) {
                    currentIndex = i;
                    break;
                }
            }
        }
        TaskDefinition next = tasks.get((currentIndex + 1) % tasks.size());
        this.memory.selectedTaskId = next.id();
        this.memory.selectedWasCompleted = this.isCompleted(next);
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
     * The Complete button appears for an unlocked, incomplete task when either:
     * - it has no item submission and no automatic completion condition (click to complete directly), or
     * - the player's inventory currently holds enough matching items to finish the remaining requirement.
     */
    private boolean canCompleteSelected() {
        TaskDefinition task = this.selectedTask();
        if (task == null || this.mc.player == null) {
            return false;
        }
        if (!this.isAvailable(task) || this.isCompleted(task)) {
            return false;
        }
        if (task.isManualCompletion()) {
            return true;
        }
        if (task.submit() == null) {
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
        if (task == null || !this.canCompleteSelected()) {
            return;
        }
        if (task.isManualCompletion()) {
            ModNetworkClient.completeTask(task.id());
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
        lines.add(task.displayTitle().copy().withStyle(ChatFormatting.WHITE));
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

    private int bookTextColor() {
        int color = this.page.getBook().getDefaultTextColor();
        return color == 0 ? 0xFF000000 : color;
    }
}
