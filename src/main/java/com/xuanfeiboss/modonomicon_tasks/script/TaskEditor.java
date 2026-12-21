package com.xuanfeiboss.modonomicon_tasks.script;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookAdvancementCondition;
import com.klikli_dev.modonomicon.book.conditions.BookAndCondition;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.condition.ClickCompletionCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.KjsCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.ScriptConditionRegistry;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskCompletedCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskListCondition;
import com.xuanfeiboss.modonomicon_tasks.task.TaskItemRequirement;
import com.xuanfeiboss.modonomicon_tasks.task.TaskReward;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Fluent editor passed to {@code ModonomiconTasks.modifyTask(id, task => { ... })}.
 * Only fields explicitly changed are rebuilt; untouched fields keep their original
 * translation keys/components and reward stacks.
 */
public final class TaskEditor {
    private final TaskDefinition base;
    private BookTextHolder title;
    private BookTextHolder description;
    private ItemStack icon;
    private TaskItemRequirement submit;
    private final List<BookCondition> availability = new ArrayList<>();
    private boolean availabilityDirty;
    private BookCondition completionCondition;
    private TaskReward reward;
    private boolean hideWhenLocked;
    private boolean dirty;

    public TaskEditor(TaskDefinition base) {
        this.base = base;
        this.title = base.title();
        this.description = base.description();
        this.icon = base.icon();
        this.submit = base.submit();
        flattenCondition(base.availabilityCondition(), this.availability);
        this.completionCondition = base.completionCondition();
        this.reward = base.reward();
        this.hideWhenLocked = base.hideWhenLocked();
    }

    /** Creates a brand-new task definition (used by KJS-defined task pages). */
    public static TaskEditor create(ResourceLocation taskId) {
        TaskDefinition base = new TaskDefinition(taskId, new BookTextHolder(taskId.toString()), BookTextHolder.EMPTY,
                new ItemStack(Items.BOOK), null, null, null, TaskReward.EMPTY, false);
        TaskEditor editor = new TaskEditor(base);
        editor.dirty = true;
        return editor;
    }

    private static void flattenCondition(@Nullable BookCondition condition, List<BookCondition> out) {
        if (condition == null || condition instanceof BookNoneCondition) {
            return;
        }
        if (condition instanceof BookAndCondition and) {
            for (BookCondition child : and.children()) {
                flattenCondition(child, out);
            }
        } else {
            out.add(condition);
        }
    }

    // ---------------------------------------------------------------------
    // Read helpers
    // ---------------------------------------------------------------------

    public String getId() {
        return this.base.id().toString();
    }

    public String getTitle() {
        // BookTextHolder.getString() uses the client-only language manager; use the key/component on server.
        return this.title.hasComponent() ? this.title.getComponent().getString() : this.title.getKey();
    }

    public String getDescription() {
        return this.description.hasComponent() ? this.description.getComponent().getString() : this.description.getKey();
    }

    public boolean hasSubmit() {
        return this.submit != null;
    }

    public int getSubmitCount() {
        return this.submit == null ? 0 : this.submit.count();
    }

    public boolean isSubmitConsume() {
        return this.submit != null && this.submit.consume();
    }

    public List<String> getRequires() {
        List<String> ids = new ArrayList<>();
        for (BookCondition condition : this.availability) {
            if (condition instanceof TaskCompletedCondition completed) {
                ids.add(completed.taskId().toString());
            }
        }
        return ids;
    }

    public List<String> getUnlockConditions() {
        List<String> ids = new ArrayList<>();
        for (BookCondition condition : this.availability) {
            if (condition instanceof KjsCondition kjs) {
                ids.add(kjs.conditionId().toString());
            }
        }
        return ids;
    }

    public int getRewardXp() {
        return this.reward.xp();
    }

    public String getRewardCommand() {
        return this.reward.command();
    }

    public boolean isHideWhenLocked() {
        return this.hideWhenLocked;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    // ---------------------------------------------------------------------
    // Text & icon
    // ---------------------------------------------------------------------

    public TaskEditor setTitle(String text) {
        this.title = new BookTextHolder(text == null ? "" : text);
        this.dirty = true;
        return this;
    }

    public TaskEditor setTitleComponent(Component text) {
        if (text != null) {
            this.title = new BookTextHolder(text);
            this.dirty = true;
        }
        return this;
    }

    public TaskEditor setDescription(String text) {
        this.description = new BookTextHolder(text == null ? "" : text);
        this.dirty = true;
        return this;
    }

    public TaskEditor setDescriptionComponent(Component text) {
        if (text != null) {
            this.description = new BookTextHolder(text);
            this.dirty = true;
        }
        return this;
    }

    public TaskEditor setIcon(String itemId) {
        Item item = parseItem(itemId);
        this.icon = new ItemStack(item);
        this.dirty = true;
        return this;
    }

    public TaskEditor setIconStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException("Icon item stack must not be empty");
        }
        this.icon = stack.copyWithCount(1);
        this.dirty = true;
        return this;
    }

    // ---------------------------------------------------------------------
    // Submission requirement
    // ---------------------------------------------------------------------

    public TaskEditor clearSubmit() {
        this.submit = null;
        this.dirty = true;
        return this;
    }

    public TaskEditor setSubmitItem(String itemId, int count) {
        return this.setSubmitItem(itemId, count, true);
    }

    public TaskEditor setSubmitItem(String itemId, int count, boolean consume) {
        Item item = parseItem(itemId);
        this.submit = TaskItemRequirement.ofStack(new ItemStack(item), Math.max(1, count), consume);
        this.dirty = true;
        return this;
    }

    public TaskEditor setSubmitStack(ItemStack stack, int count) {
        return this.setSubmitStack(stack, count, true);
    }

    public TaskEditor setSubmitStack(ItemStack stack, int count, boolean consume) {
        if (stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException("Submit item stack must not be empty");
        }
        this.submit = TaskItemRequirement.ofStack(stack.copyWithCount(1), Math.max(1, count), consume);
        this.dirty = true;
        return this;
    }

    public TaskEditor setSubmitTag(String tagId, int count) {
        return this.setSubmitTag(tagId, count, true);
    }

    public TaskEditor setSubmitTag(String tagId, int count, boolean consume) {
        ResourceLocation tag = ResourceLocation.parse(tagId == null ? "" : tagId.trim());
        this.submit = TaskItemRequirement.ofTag(tag, Math.max(1, count), consume);
        this.dirty = true;
        return this;
    }

    public TaskEditor setSubmitItems(List<String> itemIds, int count, boolean consume) {
        if (itemIds == null || itemIds.isEmpty()) {
            throw new IllegalArgumentException("Submit item list must not be empty");
        }
        List<Item> items = new ArrayList<>();
        for (String raw : itemIds) {
            items.add(parseItem(raw));
        }
        this.submit = TaskItemRequirement.ofItems(items, Math.max(1, count), consume);
        this.dirty = true;
        return this;
    }

    // ---------------------------------------------------------------------
    // Unlock / availability conditions
    // ---------------------------------------------------------------------

    /** Replaces all task-completion prerequisites, keeping other unlock conditions intact. */
    public TaskEditor setRequires(List<String> taskIds) {
        this.availabilityDirty = true;
        this.availability.removeIf(condition -> condition instanceof TaskCompletedCondition);
        if (taskIds != null) {
            for (String raw : taskIds) {
                if (raw != null && !raw.isBlank()) {
                    this.availability.add(new TaskCompletedCondition(null, TaskIds.resolve(raw.trim(), this.base.id())));
                }
            }
        }
        this.dirty = true;
        return this;
    }

    public TaskEditor addRequires(List<String> taskIds) {
        if (taskIds == null) {
            return this;
        }
        this.availabilityDirty = true;
        for (String raw : taskIds) {
            if (raw != null && !raw.isBlank()) {
                ResourceLocation resolved = TaskIds.resolve(raw.trim(), this.base.id());
                boolean exists = this.availability.stream().anyMatch(c -> c instanceof TaskCompletedCondition t && t.taskId().equals(resolved));
                if (!exists) {
                    this.availability.add(new TaskCompletedCondition(null, resolved));
                }
            }
        }
        this.dirty = true;
        return this;
    }

    public TaskEditor clearRequires() {
        this.availabilityDirty = true;
        this.availability.removeIf(condition -> condition instanceof TaskCompletedCondition);
        this.dirty = true;
        return this;
    }

    /** Adds a KubeJS condition id (registered via ModonomiconTasks.registerCondition) as an unlock condition. */
    public TaskEditor addUnlockCondition(String conditionId) {
        ResourceLocation resolved = resolveConditionId(conditionId);
        Component tooltip = null;
        String registered = ScriptConditionRegistry.getTooltip(resolved);
        if (registered != null && !registered.isBlank()) {
            tooltip = Component.translatable(registered);
        }
        this.availabilityDirty = true;
        boolean exists = this.availability.stream().anyMatch(c -> c instanceof KjsCondition k && k.conditionId().equals(resolved));
        if (!exists) {
            this.availability.add(new KjsCondition(tooltip, resolved));
        }
        this.dirty = true;
        return this;
    }

    public TaskEditor clearUnlockConditions() {
        this.availabilityDirty = true;
        this.availability.removeIf(condition -> condition instanceof KjsCondition);
        this.dirty = true;
        return this;
    }

    public TaskEditor clearAvailability() {
        this.availabilityDirty = true;
        this.availability.clear();
        this.dirty = true;
        return this;
    }

    private ResourceLocation resolveConditionId(String raw) {
        String clean = raw == null ? "" : raw.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Condition id must not be empty");
        }
        if (clean.indexOf(':') >= 0) {
            return ResourceLocation.parse(clean);
        }
        return TaskIds.resolve(clean, this.base.id());
    }

    // ---------------------------------------------------------------------
    // Automatic completion condition
    // ---------------------------------------------------------------------

    public TaskEditor clearCompleteWhen() {
        this.completionCondition = null;
        this.dirty = true;
        return this;
    }

    /**
     * Uses the special click-to-complete completion condition: the task has no item submission
     * and shows a check button at the bottom; clicking it completes the task directly.
     */
    public TaskEditor setCompleteWhenClick() {
        this.completionCondition = new ClickCompletionCondition(null);
        this.submit = null;
        this.dirty = true;
        return this;
    }

    public TaskEditor setCompleteWhenAdvancement(String advancementId) {
        this.completionCondition = new BookAdvancementCondition(null, ResourceLocation.parse(advancementId == null ? "" : advancementId.trim()));
        this.dirty = true;
        return this;
    }

    public TaskEditor setCompleteWhenTask(String taskId) {
        this.completionCondition = new TaskCompletedCondition(null, TaskIds.resolve(taskId == null ? "" : taskId.trim(), this.base.id()));
        this.dirty = true;
        return this;
    }

    public TaskEditor setCompleteWhenTasks(List<String> taskIds, boolean requireAll) {
        if (taskIds == null || taskIds.isEmpty()) {
            throw new IllegalArgumentException("Task id list must not be empty");
        }
        List<ResourceLocation> ids = new ArrayList<>();
        for (String raw : taskIds) {
            if (raw != null && !raw.isBlank()) {
                ids.add(TaskIds.resolve(raw.trim(), this.base.id()));
            }
        }
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("Task id list must not be empty");
        }
        this.completionCondition = new TaskListCondition(null, ids, requireAll);
        this.dirty = true;
        return this;
    }

    public TaskEditor setCompleteWhenCondition(String conditionId) {
        ResourceLocation resolved = resolveConditionId(conditionId);
        Component tooltip = null;
        String registered = ScriptConditionRegistry.getTooltip(resolved);
        if (registered != null && !registered.isBlank()) {
            tooltip = Component.translatable(registered);
        }
        this.completionCondition = new KjsCondition(tooltip, resolved);
        this.dirty = true;
        return this;
    }

    // ---------------------------------------------------------------------
    // Rewards & visibility
    // ---------------------------------------------------------------------

    public TaskEditor setRewardItems(List<String> itemIds) {
        List<ItemStack> stacks = new ArrayList<>();
        if (itemIds != null) {
            for (String raw : itemIds) {
                if (raw == null || raw.isBlank()) {
                    continue;
                }
                stacks.add(new ItemStack(parseItem(raw)));
            }
        }
        this.reward = new TaskReward(stacks, this.reward.xp(), this.reward.command());
        this.dirty = true;
        return this;
    }

    public TaskEditor setRewardXp(int xp) {
        this.reward = new TaskReward(this.reward.items(), Math.max(0, xp), this.reward.command());
        this.dirty = true;
        return this;
    }

    public TaskEditor setRewardCommand(String command) {
        this.reward = new TaskReward(this.reward.items(), this.reward.xp(), command == null ? "" : command);
        this.dirty = true;
        return this;
    }

    public TaskEditor setHideWhenLocked(boolean hideWhenLocked) {
        this.hideWhenLocked = hideWhenLocked;
        this.dirty = true;
        return this;
    }

    public TaskDefinition build() {
        if (!this.dirty) {
            return this.base;
        }
        BookCondition availabilityCondition = this.base.availabilityCondition();
        if (this.availabilityDirty) {
            if (this.availability.isEmpty()) {
                availabilityCondition = null;
            } else if (this.availability.size() == 1) {
                availabilityCondition = this.availability.get(0);
            } else {
                availabilityCondition = new BookAndCondition(null, this.availability.toArray(BookCondition[]::new));
            }
        }
        return new TaskDefinition(this.base.id(), this.title, this.description, this.icon, this.submit,
                availabilityCondition, this.completionCondition, this.reward, this.hideWhenLocked);
    }

    private static Item parseItem(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Item id must not be empty");
        }
        ResourceLocation id = ResourceLocation.parse(raw.trim());
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == null || item == Items.AIR) {
            throw new IllegalArgumentException("Unknown item: " + raw);
        }
        return item;
    }
}
