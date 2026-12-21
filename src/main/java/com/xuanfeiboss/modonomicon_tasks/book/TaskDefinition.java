package com.xuanfeiboss.modonomicon_tasks.book;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookAndCondition;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.util.BookGsonHelper;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.condition.ClickCompletionCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskCompletedCondition;
import com.xuanfeiboss.modonomicon_tasks.task.TaskItemRequirement;
import com.xuanfeiboss.modonomicon_tasks.task.TaskReward;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A single data-driven task shown inside a {@link BookTaskPage}.
 * Instances are immutable content definitions; per-player progress lives in TaskSavedData.
 */
public final class TaskDefinition {
    private final ResourceLocation id;
    private BookTextHolder title;
    private BookTextHolder description;
    private final ItemStack icon;
    @Nullable
    private final TaskItemRequirement submit;
    @Nullable
    private final BookCondition availabilityCondition;
    @Nullable
    private final BookCondition completionCondition;
    private final TaskReward reward;
    private final boolean hideWhenLocked;

    @Nullable
    private BookTaskPage ownerPage;

    public TaskDefinition(ResourceLocation id,
                          BookTextHolder title,
                          BookTextHolder description,
                          ItemStack icon,
                          @Nullable TaskItemRequirement submit,
                          @Nullable BookCondition availabilityCondition,
                          @Nullable BookCondition completionCondition,
                          TaskReward reward,
                          boolean hideWhenLocked) {
        this.id = id;
        this.title = isNullHolder(title) ? new BookTextHolder(id.toString()) : title;
        this.description = isNullHolder(description) ? new BookTextHolder("") : description;
        this.icon = icon.isEmpty() ? new ItemStack(net.minecraft.world.item.Items.BOOK) : icon.copyWithCount(1);
        this.submit = submit;
        this.availabilityCondition = availabilityCondition;
        this.completionCondition = completionCondition;
        this.reward = reward == null ? TaskReward.EMPTY : reward;
        this.hideWhenLocked = hideWhenLocked;
    }

    // ---------------------------------------------------------------------
    // JSON
    // ---------------------------------------------------------------------

    public static TaskDefinition fromJson(ResourceLocation entryId, JsonObject json, HolderLookup.Provider provider) {
        if (!json.has("id")) {
            throw new com.google.gson.JsonSyntaxException("Task definition is missing required field 'id'");
        }
        ResourceLocation id = TaskIds.resolve(GsonHelper.getAsString(json, "id"), entryId);
        BookTextHolder title = BookGsonHelper.getAsBookTextHolder(json, "title", new BookTextHolder(id.toString()), provider);
        BookTextHolder description = BookGsonHelper.getAsBookTextHolder(json, "description", BookTextHolder.EMPTY, provider);

        TaskItemRequirement submit = null;
        if (json.has("submit")) {
            submit = TaskItemRequirement.fromJson(GsonHelper.getAsJsonObject(json, "submit"), provider);
        }

        List<BookCondition> availability = new ArrayList<>();
        if (json.has("condition")) {
            JsonElement conditionJson = json.get("condition");
            if (conditionJson.isJsonArray()) {
                for (JsonElement element : conditionJson.getAsJsonArray()) {
                    if (element.isJsonObject()) {
                        availability.add(BookCondition.fromJson(entryId, element.getAsJsonObject(), provider));
                    }
                }
            } else if (conditionJson.isJsonObject()) {
                availability.add(BookCondition.fromJson(entryId, conditionJson.getAsJsonObject(), provider));
            }
        }
        if (json.has("requires")) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "requires")) {
                ResourceLocation requiredId = TaskIds.resolve(element.getAsString(), entryId);
                availability.add(new TaskCompletedCondition(null, requiredId));
            }
        }

        BookCondition availabilityCondition = null;
        if (availability.size() == 1) {
            availabilityCondition = availability.get(0);
        } else if (availability.size() > 1) {
            availabilityCondition = new BookAndCondition(null, availability.toArray(BookCondition[]::new));
        }

        BookCondition completionCondition = null;
        if (json.has("complete_when")) {
            completionCondition = parseConditionOrArray(entryId, json.get("complete_when"), provider);
        }

        TaskReward reward = json.has("reward")
                ? TaskReward.fromJson(GsonHelper.getAsJsonObject(json, "reward"), provider)
                : TaskReward.EMPTY;

        ItemStack icon = ItemStack.EMPTY;
        if (json.has("icon")) {
            icon = TaskItemRequirement.parseStack(json.get("icon"), provider);
        }
        if (icon.isEmpty() && submit != null) {
            icon = submit.displayStack();
        }

        boolean hideWhenLocked = GsonHelper.getAsBoolean(json, "hide_when_locked", false);
        return new TaskDefinition(id, title, description, icon, submit, availabilityCondition, completionCondition, reward, hideWhenLocked);
    }

    private static BookCondition parseConditionOrArray(ResourceLocation entryId, JsonElement element, HolderLookup.Provider provider) {
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            List<BookCondition> conditions = new ArrayList<>();
            for (JsonElement child : array) {
                if (child.isJsonObject()) {
                    conditions.add(BookCondition.fromJson(entryId, child.getAsJsonObject(), provider));
                }
            }
            if (conditions.isEmpty()) {
                return null;
            }
            return conditions.size() == 1 ? conditions.get(0) : new BookAndCondition(null, conditions.toArray(BookCondition[]::new));
        }
        if (element.isJsonObject()) {
            return BookCondition.fromJson(entryId, element.getAsJsonObject(), provider);
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Network
    // ---------------------------------------------------------------------

    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeResourceLocation(this.id);
        this.title.toNetwork(buffer);
        this.description.toNetwork(buffer);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.icon);
        buffer.writeBoolean(this.submit != null);
        if (this.submit != null) {
            this.submit.toNetwork(buffer);
        }
        buffer.writeBoolean(this.availabilityCondition != null);
        if (this.availabilityCondition != null) {
            BookCondition.toNetwork(this.availabilityCondition, buffer);
        }
        buffer.writeBoolean(this.completionCondition != null);
        if (this.completionCondition != null) {
            BookCondition.toNetwork(this.completionCondition, buffer);
        }
        this.reward.toNetwork(buffer);
        buffer.writeBoolean(this.hideWhenLocked);
    }

    public static TaskDefinition fromNetwork(RegistryFriendlyByteBuf buffer) {
        ResourceLocation id = buffer.readResourceLocation();
        BookTextHolder title = BookTextHolder.fromNetwork(buffer);
        BookTextHolder description = BookTextHolder.fromNetwork(buffer);
        ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
        TaskItemRequirement submit = buffer.readBoolean() ? TaskItemRequirement.fromNetwork(buffer) : null;
        BookCondition availability = buffer.readBoolean() ? BookCondition.fromNetwork(buffer) : null;
        BookCondition completion = buffer.readBoolean() ? BookCondition.fromNetwork(buffer) : null;
        TaskReward reward = TaskReward.fromNetwork(buffer);
        boolean hideWhenLocked = buffer.readBoolean();
        return new TaskDefinition(id, title, description, icon, submit, availability, completion, reward, hideWhenLocked);
    }

    // ---------------------------------------------------------------------
    // Markdown preprocessing
    // ---------------------------------------------------------------------

    public void prerenderMarkdown(com.klikli_dev.modonomicon.client.gui.book.markdown.BookTextRenderer textRenderer, int titleColor) {
        if (!this.title.hasComponent()) {
            this.title = new BookTextHolder(Component.translatable(this.title.getKey())
                    .withStyle(style -> style.withBold(true).withColor(titleColor)));
        }
        if (!this.description.hasComponent()) {
            this.description = new com.klikli_dev.modonomicon.book.RenderedBookTextHolder(
                    this.description, textRenderer.render(this.description.getString()));
        }
    }

    // ---------------------------------------------------------------------
    // Accessors
    // ---------------------------------------------------------------------

    public ResourceLocation id() {
        return this.id;
    }

    public BookTextHolder title() {
        return this.title;
    }

    public BookTextHolder description() {
        return this.description;
    }

    public ItemStack icon() {
        return this.icon;
    }

    @Nullable
    public TaskItemRequirement submit() {
        return this.submit;
    }

    @Nullable
    public BookCondition availabilityCondition() {
        return this.availabilityCondition;
    }

    @Nullable
    public BookCondition completionCondition() {
        return this.completionCondition;
    }

    public TaskReward reward() {
        return this.reward;
    }

    public boolean hideWhenLocked() {
        return this.hideWhenLocked;
    }

    @Nullable
    public BookTaskPage ownerPage() {
        return this.ownerPage;
    }

    void bind(BookTaskPage page) {
        this.ownerPage = page;
    }

    public Component displayTitle() {
        if (this.title.hasComponent()) {
            return this.title.getComponent();
        }
        return Component.translatable(this.title.getKey());
    }

    private static boolean isNullHolder(@Nullable BookTextHolder holder) {
        if (holder == null) {
            return true;
        }
        if (holder.hasComponent()) {
            return holder.getComponent() == null;
        }
        return holder.getKey() == null;
    }

    public String plainDescription() {
        // Do not call BookTextHolder.getString() here: it touches the client-only language manager.
        if (this.description == null) {
            return "";
        }
        if (this.description.hasComponent()) {
            Component component = this.description.getComponent();
            return component == null ? "" : component.getString();
        }
        String key = this.description.getKey();
        return key == null ? "" : key;
    }

    /** True when the task has an automatic completion condition (excludes the click-to-complete marker). */
    public boolean hasAutoCompletion() {
        return this.completionCondition != null && !(this.completionCondition instanceof ClickCompletionCondition);
    }

    /**
     * A task with no item submission and the special {@code modonomicon_tasks:click} completion
     * condition is finished by clicking the bottom check button directly.
     */
    public boolean isManualCompletion() {
        return this.submit == null && this.completionCondition instanceof ClickCompletionCondition;
    }
}