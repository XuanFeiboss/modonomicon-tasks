package com.xuanfeiboss.modonomicon_tasks.editor;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookAdvancementCondition;
import com.klikli_dev.modonomicon.book.conditions.BookAndCondition;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.condition.ClickCompletionCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.KjsCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskCompletedCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskListCondition;
import com.xuanfeiboss.modonomicon_tasks.task.TaskItemRequirement;
import com.xuanfeiboss.modonomicon_tasks.task.TaskReward;
import net.minecraft.core.HolderLookup;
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
 * Editable, serializable form of a single task. Used by the in-game editor for both
 * the client UI and the world-persisted overrides.
 */
public final class TaskData {
    public String id = "";
    public String title = "";
    public String description = "";
    public String iconItem = "";

    public boolean hasSubmit = true;
    /** "item", "tag" or "items". */
    public String submitMode = "item";
    /** Item id, tag id, or comma separated item ids depending on submitMode. */
    public String submitValue = "";
    public int submitCount = 1;
    public boolean submitConsume = true;

    public List<String> requires = new ArrayList<>();
    /** KubeJS condition ids attached as extra unlock conditions. */
    public List<String> kjsConditions = new ArrayList<>();

    /** "none", "advancement", "task_completed", "all_tasks", "any_tasks" or "kjs". */
    public String autoType = "none";
    /** Advancement id or task id(s), depending on autoType. */
    public String autoValue = "";

    public boolean hideWhenLocked = false;

    // Preserved reward data (shown read-only in the editor).
    public List<String> rewardItems = new ArrayList<>();
    public int rewardXp = 0;
    public String rewardCommand = "";

    public TaskData copy() {
        TaskData copy = new TaskData();
        copy.id = this.id;
        copy.title = this.title;
        copy.description = this.description;
        copy.iconItem = this.iconItem;
        copy.hasSubmit = this.hasSubmit;
        copy.submitMode = this.submitMode;
        copy.submitValue = this.submitValue;
        copy.submitCount = this.submitCount;
        copy.submitConsume = this.submitConsume;
        copy.requires = new ArrayList<>(this.requires);
        copy.kjsConditions = this.kjsConditions == null ? new ArrayList<>() : new ArrayList<>(this.kjsConditions);
        copy.autoType = this.autoType;
        copy.autoValue = this.autoValue;
        copy.hideWhenLocked = this.hideWhenLocked;
        copy.rewardItems = new ArrayList<>(this.rewardItems);
        copy.rewardXp = this.rewardXp;
        copy.rewardCommand = this.rewardCommand;
        return copy;
    }

    public static TaskData fromDefinition(ResourceLocation entryId, TaskDefinition def) {
        TaskData data = new TaskData();
        data.id = def.id().toString();
        data.title = def.displayTitle().getString();
        data.description = def.plainDescription();
        data.iconItem = itemId(def.icon());

        TaskItemRequirement requirement = def.submit();
        if (requirement == null) {
            data.hasSubmit = false;
        } else {
            data.hasSubmit = true;
            data.submitCount = requirement.count();
            data.submitConsume = requirement.consume();
            if (requirement.tagId() != null) {
                data.submitMode = "tag";
                data.submitValue = requirement.tagId().toString();
            } else if (!requirement.items().isEmpty()) {
                data.submitMode = "items";
                List<String> ids = new ArrayList<>();
                for (Item item : requirement.items()) {
                    ids.add(BuiltInRegistries.ITEM.getKey(item).toString());
                }
                data.submitValue = String.join(", ", ids);
            } else if (requirement.template() != null) {
                data.submitMode = "item";
                data.submitValue = itemId(requirement.template());
            }
        }

        collectRequiredTasks(def.availabilityCondition(), data.requires);
        collectKjsConditions(def.availabilityCondition(), data.kjsConditions);
        populateAuto(def.completionCondition(), data);

        data.hideWhenLocked = def.hideWhenLocked();
        for (ItemStack stack : def.reward().items()) {
            String itemId = itemId(stack);
            if (!itemId.isEmpty()) {
                data.rewardItems.add(itemId);
            }
        }
        data.rewardXp = def.reward().xp();
        data.rewardCommand = def.reward().command();
        return data;
    }

    private static void collectRequiredTasks(@Nullable BookCondition condition, List<String> out) {
        if (condition instanceof TaskCompletedCondition completed) {
            out.add(completed.taskId().toString());
        } else if (condition instanceof BookAndCondition and) {
            for (BookCondition child : and.children()) {
                collectRequiredTasks(child, out);
            }
        }
    }

    private static void collectKjsConditions(@Nullable BookCondition condition, List<String> out) {
        if (condition instanceof KjsCondition kjs) {
            out.add(kjs.conditionId().toString());
        } else if (condition instanceof BookAndCondition and) {
            for (BookCondition child : and.children()) {
                collectKjsConditions(child, out);
            }
        }
    }

    private static void populateAuto(@Nullable BookCondition completion, TaskData data) {
        if (completion instanceof ClickCompletionCondition) {
            data.autoType = "click";
            data.autoValue = "";
        } else if (completion instanceof TaskCompletedCondition completed) {
            data.autoType = "task_completed";
            data.autoValue = completed.taskId().toString();
        } else if (completion instanceof TaskListCondition list) {
            data.autoType = list.requireAll() ? "all_tasks" : "any_tasks";
            List<String> ids = new ArrayList<>();
            for (ResourceLocation taskId : list.taskIds()) {
                ids.add(taskId.toString());
            }
            data.autoValue = String.join(", ", ids);
        } else if (completion instanceof BookAdvancementCondition advancement) {
            data.autoType = "advancement";
            data.autoValue = extractAdvancementId(advancement);
        } else if (completion instanceof KjsCondition kjs) {
            data.autoType = "kjs";
            data.autoValue = kjs.conditionId().toString();
        } else {
            data.autoType = "none";
            data.autoValue = "";
        }
    }

    @Nullable
    public static String extractAdvancementId(BookAdvancementCondition condition) {
        try {
            var field = BookAdvancementCondition.class.getDeclaredField("advancementId");
            field.setAccessible(true);
            Object value = field.get(condition);
            return value instanceof ResourceLocation id ? id.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    // ---------------------------------------------------------------------
    // Building live objects
    // ---------------------------------------------------------------------

    public TaskDefinition build(ResourceLocation entryId, HolderLookup.Provider provider) {
        String trimmedId = this.id == null ? "" : this.id.trim();
        ResourceLocation resolvedId = TaskIds.resolve(trimmedId, entryId);

        String titleText = this.title == null ? "" : this.title.trim();
        BookTextHolder titleHolder = titleText.isEmpty() ? new BookTextHolder(resolvedId.toString()) : new BookTextHolder(titleText);
        String descText = this.description == null ? "" : this.description;
        BookTextHolder descriptionHolder = new BookTextHolder(descText);

        TaskItemRequirement submit = null;
        if (this.hasSubmit) {
            submit = this.buildRequirement();
        }

        ItemStack icon = parseItem(this.iconItem);
        if (icon.isEmpty() && submit != null) {
            icon = submit.displayStack();
        }
        if (icon.isEmpty()) {
            icon = new ItemStack(Items.BOOK);
        }

        List<BookCondition> availability = new ArrayList<>();
        for (String required : this.requires) {
            if (required == null || required.isBlank()) {
                continue;
            }
            availability.add(new TaskCompletedCondition(null, TaskIds.resolve(required.trim(), entryId)));
        }
        for (String conditionId : this.kjsConditions == null ? List.<String>of() : this.kjsConditions) {
            if (conditionId == null || conditionId.isBlank()) {
                continue;
            }
            availability.add(new KjsCondition(null, TaskIds.resolve(conditionId.trim(), entryId)));
        }
        BookCondition availabilityCondition = null;
        if (availability.size() == 1) {
            availabilityCondition = availability.get(0);
        } else if (availability.size() > 1) {
            availabilityCondition = new BookAndCondition(null, availability.toArray(BookCondition[]::new));
        }

        BookCondition completionCondition = buildCompletionCondition(entryId);

        List<ItemStack> rewardStacks = new ArrayList<>();
        if (this.rewardItems != null) {
            for (String rewardId : this.rewardItems) {
                ItemStack stack = parseItem(rewardId);
                if (!stack.isEmpty()) {
                    rewardStacks.add(stack);
                }
            }
        }
        TaskReward reward = new TaskReward(rewardStacks, Math.max(0, this.rewardXp), this.rewardCommand == null ? "" : this.rewardCommand);

        return new TaskDefinition(resolvedId, titleHolder, descriptionHolder, icon, submit, availabilityCondition,
                completionCondition, reward, this.hideWhenLocked);
    }

    private TaskItemRequirement buildRequirement() {
        int count = Math.max(1, this.submitCount);
        String mode = this.submitMode == null ? "item" : this.submitMode;
        if ("tag".equals(mode)) {
            return TaskItemRequirement.ofTag(ResourceLocation.parse(this.submitValue.trim()), count, this.submitConsume);
        }
        if ("items".equals(mode)) {
            List<Item> items = new ArrayList<>();
            for (String part : splitList(this.submitValue)) {
                Item item = itemFromId(part);
                if (item != Items.AIR) {
                    items.add(item);
                }
            }
            if (items.isEmpty()) {
                throw new IllegalArgumentException("No valid items for submit requirement");
            }
            return TaskItemRequirement.ofItems(items, count, this.submitConsume);
        }
        Item item = itemFromId(this.submitValue);
        if (item == Items.AIR) {
            throw new IllegalArgumentException("Invalid submit item: " + this.submitValue);
        }
        return TaskItemRequirement.ofStack(new ItemStack(item), count, this.submitConsume);
    }

    private BookCondition buildCompletionCondition(ResourceLocation entryId) {
        if ("click".equals(this.autoType)) {
            return new ClickCompletionCondition(null);
        }
        return buildCondition(entryId, this.autoType, this.autoValue);
    }

    // ---------------------------------------------------------------------
    // Conditions shared with page-level unlock conditions
    // ---------------------------------------------------------------------

    public static BookCondition buildCondition(ResourceLocation parentId, String type, String value) {
        String mode = type == null ? "none" : type;
        String raw = value == null ? "" : value.trim();
        return switch (mode) {
            case "task_completed" -> new TaskCompletedCondition(null, TaskIds.resolve(raw, parentId));
            case "all_tasks" -> new TaskListCondition(null, parseTaskIdList(raw, parentId), true);
            case "any_tasks" -> new TaskListCondition(null, parseTaskIdList(raw, parentId), false);
            case "advancement" -> new BookAdvancementCondition(null, ResourceLocation.parse(raw));
            case "kjs" -> new KjsCondition(null, TaskIds.resolve(raw, parentId));
            default -> new BookNoneCondition();
        };
    }

    public static List<ResourceLocation> parseTaskIdList(String raw, ResourceLocation parentId) {
        List<String> parts = splitList(raw);
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("Task id list is empty");
        }
        List<ResourceLocation> ids = new ArrayList<>();
        for (String part : parts) {
            ids.add(TaskIds.resolve(part, parentId));
        }
        return ids;
    }

    public static List<String> splitList(String value) {
        List<String> result = new ArrayList<>();
        if (value == null) {
            return result;
        }
        for (String part : value.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    public static String itemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static Item itemFromId(String raw) {
        if (raw == null || raw.isBlank()) {
            return Items.AIR;
        }
        ResourceLocation id = ResourceLocation.tryParse(raw.trim());
        if (id == null) {
            return Items.AIR;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == null ? Items.AIR : item;
    }

    public static ItemStack parseItem(String raw) {
        Item item = itemFromId(raw);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    // ---------------------------------------------------------------------
    // Validation
    // ---------------------------------------------------------------------

    /**
     * @return a translated error component, or null if this task data is valid.
     */
    @Nullable
    public Component validate(ResourceLocation entryId) {
        String trimmedId = this.id == null ? "" : this.id.trim();
        if (trimmedId.isEmpty()) {
            return Component.translatable("editor.modonomicon_tasks.error.task_id_empty");
        }
        try {
            TaskIds.resolve(trimmedId, entryId);
        } catch (Exception e) {
            return Component.translatable("editor.modonomicon_tasks.error.task_id_invalid", trimmedId);
        }

        if (this.iconItem != null && !this.iconItem.isBlank() && itemFromId(this.iconItem) == Items.AIR) {
            return Component.translatable("editor.modonomicon_tasks.error.invalid_item", this.iconItem);
        }

        if (this.hasSubmit) {
            String mode = this.submitMode == null ? "item" : this.submitMode;
            if (this.submitCount < 1) {
                return Component.translatable("editor.modonomicon_tasks.error.submit_count");
            }
            if ("tag".equals(mode)) {
                if (this.submitValue == null || ResourceLocation.tryParse(this.submitValue.trim()) == null) {
                    return Component.translatable("editor.modonomicon_tasks.error.invalid_tag", this.submitValue == null ? "" : this.submitValue);
                }
            } else if ("items".equals(mode)) {
                List<String> parts = splitList(this.submitValue);
                if (parts.isEmpty()) {
                    return Component.translatable("editor.modonomicon_tasks.error.invalid_items");
                }
                for (String part : parts) {
                    if (itemFromId(part) == Items.AIR) {
                        return Component.translatable("editor.modonomicon_tasks.error.invalid_item", part);
                    }
                }
            } else if (itemFromId(this.submitValue) == Items.AIR) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_item", this.submitValue == null ? "" : this.submitValue);
            }
        }

        if (this.requires != null) {
            for (String required : this.requires) {
                if (required == null || required.isBlank()) {
                    continue;
                }
                try {
                    TaskIds.resolve(required.trim(), entryId);
                } catch (Exception e) {
                    return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", required);
                }
            }
        }

        if (this.kjsConditions != null) {
            for (String conditionId : this.kjsConditions) {
                if (conditionId == null || conditionId.isBlank()) {
                    continue;
                }
                try {
                    TaskIds.resolve(conditionId.trim(), entryId);
                } catch (Exception e) {
                    return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", conditionId);
                }
            }
        }

        String auto = this.autoType == null ? "none" : this.autoType;
        String value = this.autoValue == null ? "" : this.autoValue.trim();
        if ("click".equals(auto)) {
            if (this.hasSubmit) {
                return Component.translatable("editor.modonomicon_tasks.error.click_with_submit");
            }
        } else if ("kjs".equals(auto)) {
            if (value.isEmpty()) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", "");
            }
            try {
                TaskIds.resolve(value, entryId);
            } catch (Exception e) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", value);
            }
        } else if ("advancement".equals(auto)) {
            if (ResourceLocation.tryParse(value) == null) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_advancement", value);
            }
        } else if ("task_completed".equals(auto)) {
            if (value.isEmpty()) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_list");
            }
            try {
                TaskIds.resolve(value, entryId);
            } catch (Exception e) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_ref", value);
            }
        } else if ("all_tasks".equals(auto) || "any_tasks".equals(auto)) {
            try {
                parseTaskIdList(value, entryId);
            } catch (Exception e) {
                return Component.translatable("editor.modonomicon_tasks.error.invalid_task_list");
            }
        }
        return null;
    }
}