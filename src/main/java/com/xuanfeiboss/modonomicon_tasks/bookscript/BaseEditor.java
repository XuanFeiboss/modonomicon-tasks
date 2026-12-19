package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.klikli_dev.modonomicon.book.conditions.BookAdvancementCondition;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookEntryReadCondition;
import com.klikli_dev.modonomicon.book.conditions.BookEntryUnlockedCondition;
import com.klikli_dev.modonomicon.book.conditions.BookModLoadedCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.klikli_dev.modonomicon.book.conditions.BookTrueCondition;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.condition.KjsCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.ScriptConditionRegistry;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskCompletedCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskListCondition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Common condition editing methods shared by category, entry and page editors.
 */
public abstract class BaseEditor {
    protected final ResourceLocation contextId;

    protected BaseEditor(ResourceLocation contextId) {
        this.contextId = contextId;
    }

    public abstract BookCondition getCondition();

    protected abstract void storeCondition(BookCondition condition);

    public String getContextId() {
        return this.contextId.toString();
    }

    protected static ResourceLocation parseLocation(String raw, String what) {
        String clean = raw == null ? "" : raw.trim();
        ResourceLocation location = ResourceLocation.tryParse(clean);
        if (location == null) {
            throw new IllegalArgumentException("Invalid " + what + " resource location: '" + raw + "'");
        }
        return location;
    }

    protected static Item parseItem(String raw) {
        ResourceLocation id = parseLocation(raw, "item");
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) {
            throw new IllegalArgumentException("Unknown item id: '" + raw + "'");
        }
        return item;
    }

    /** Resolves an id against {namespace:path} or the namespace of this editor's context. */
    protected ResourceLocation resolve(String raw) {
        String clean = raw == null ? "" : raw.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Resource id must not be empty");
        }
        return TaskIds.resolve(clean, this.contextId);
    }

    public BaseEditor clearCondition() {
        this.storeCondition(new BookNoneCondition());
        return this;
    }

    public BaseEditor setConditionTrue() {
        this.storeCondition(new BookTrueCondition());
        return this;
    }

    public BaseEditor setConditionKjs(String conditionId) {
        ResourceLocation id = this.resolve(conditionId);
        String registeredTooltip = ScriptConditionRegistry.getTooltip(id);
        Component tooltip = registeredTooltip == null || registeredTooltip.isBlank()
                ? null : Component.translatable(registeredTooltip);
        this.storeCondition(new KjsCondition(tooltip, id));
        return this;
    }

    public BaseEditor setConditionTaskCompleted(String taskId) {
        this.storeCondition(new TaskCompletedCondition(null, this.resolve(taskId)));
        return this;
    }

    public BaseEditor setConditionAllTasksCompleted(List<String> taskIds) {
        this.storeCondition(this.taskListCondition(taskIds, true));
        return this;
    }

    public BaseEditor setConditionAnyTasksCompleted(List<String> taskIds) {
        this.storeCondition(this.taskListCondition(taskIds, false));
        return this;
    }

    private TaskListCondition taskListCondition(List<String> taskIds, boolean requireAll) {
        if (taskIds == null || taskIds.isEmpty()) {
            throw new IllegalArgumentException("Task condition needs at least one task id");
        }
        List<ResourceLocation> ids = new ArrayList<>();
        for (String raw : taskIds) {
            if (raw != null && !raw.isBlank()) {
                ids.add(this.resolve(raw));
            }
        }
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("Task condition needs at least one task id");
        }
        return new TaskListCondition(null, ids, requireAll);
    }

    public BaseEditor setConditionAdvancement(String advancementId) {
        this.storeCondition(new BookAdvancementCondition(null, this.resolve(advancementId)));
        return this;
    }

    public BaseEditor setConditionEntryUnlocked(String entryId) {
        this.storeCondition(new BookEntryUnlockedCondition(null, this.resolve(entryId)));
        return this;
    }

    public BaseEditor setConditionEntryRead(String entryId) {
        this.storeCondition(new BookEntryReadCondition(null, this.resolve(entryId)));
        return this;
    }

    public BaseEditor setConditionModLoaded(String modId) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("Mod id must not be empty");
        }
        this.storeCondition(new BookModLoadedCondition(null, modId.trim()));
        return this;
    }

    /** Advanced escape hatch: parses any Modonomicon condition JSON using the current registry provider. */
    public BaseEditor setConditionJson(String conditionJson) {
        JsonObject json = JsonParser.parseString(conditionJson).getAsJsonObject();
        this.storeCondition(BookCondition.fromJson(this.contextId, json, BookScriptService.provider()));
        return this;
    }
}
