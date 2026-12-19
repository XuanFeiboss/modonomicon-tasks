package com.xuanfeiboss.modonomicon_tasks.task;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.klikli_dev.modonomicon.book.page.BookSpotlightPage;
import com.mojang.serialization.JsonOps;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A requirement for a task. Exactly one matcher is active:
 * <ul>
 *     <li>an exact item stack template (item + components), or</li>
 *     <li>an item tag, or</li>
 *     <li>a list of accepted items.</li>
 * </ul>
 */
public final class TaskItemRequirement {
    @Nullable
    private final ItemStack template;
    @Nullable
    private final ResourceLocation tagId;
    @Nullable
    private final TagKey<Item> tag;
    private final List<Item> items;
    private final int count;
    private final boolean consume;

    private TaskItemRequirement(@Nullable ItemStack template, @Nullable ResourceLocation tagId, List<Item> items, int count, boolean consume) {
        this.template = template == null || template.isEmpty() ? null : template.copyWithCount(1);
        this.tagId = tagId;
        this.tag = tagId == null ? null : TagKey.create(Registries.ITEM, tagId);
        this.items = List.copyOf(items);
        this.count = Math.max(1, count);
        this.consume = consume;
    }

    public static TaskItemRequirement ofStack(ItemStack template, int count, boolean consume) {
        if (template.isEmpty()) {
            throw new IllegalArgumentException("Task requirement stack must not be empty");
        }
        return new TaskItemRequirement(template, null, List.of(), count, consume);
    }

    public static TaskItemRequirement ofTag(ResourceLocation tagId, int count, boolean consume) {
        return new TaskItemRequirement(null, tagId, List.of(), count, consume);
    }

    public static TaskItemRequirement ofItems(List<Item> items, int count, boolean consume) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Task requirement item list must not be empty");
        }
        return new TaskItemRequirement(null, null, items, count, consume);
    }

    public int count() {
        return this.count;
    }

    public boolean consume() {
        return this.consume;
    }

    @Nullable
    public ItemStack template() {
        return this.template;
    }

    @Nullable
    public ResourceLocation tagId() {
        return this.tagId;
    }

    public List<Item> items() {
        return this.items;
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (this.template != null) {
            return ItemStack.isSameItemSameComponents(stack, this.template);
        }
        if (this.tag != null) {
            return stack.is(this.tag);
        }
        for (Item item : this.items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    public ItemStack displayStack() {
        return TaskInventoryHelper.displayStack(this.template, this.tag, this.items);
    }

    public String describe() {
        if (this.template != null) {
            return this.template.getHoverName().getString() + " x" + this.count;
        }
        if (this.tagId != null) {
            return "#" + this.tagId + " x" + this.count;
        }
        List<String> names = new ArrayList<>();
        for (Item item : this.items) {
            names.add(BuiltInRegistries.ITEM.getKey(item).toString());
        }
        return names + " x" + this.count;
    }

    // ---------------------------------------------------------------------
    // JSON
    // ---------------------------------------------------------------------

    public static TaskItemRequirement fromJson(JsonObject json, HolderLookup.Provider provider) {
        int count = GsonHelper.getAsInt(json, "count", -1);
        boolean consume = GsonHelper.getAsBoolean(json, "consume", true);

        if (json.has("item")) {
            ItemStack stack = parseStack(json.get("item"), provider);
            if (stack.isEmpty()) {
                throw new JsonSyntaxException("Task requirement 'item' must not be empty");
            }
            int finalCount = count > 0 ? count : Math.max(1, stack.getCount());
            return ofStack(stack.copyWithCount(1), finalCount, consume);
        }

        if (json.has("tag")) {
            ResourceLocation tagId = ResourceLocation.parse(GsonHelper.getAsString(json, "tag"));
            int finalCount = count > 0 ? count : 1;
            return ofTag(tagId, finalCount, consume);
        }

        if (json.has("items")) {
            var array = GsonHelper.getAsJsonArray(json, "items");
            if (array.isEmpty()) {
                throw new JsonSyntaxException("Task requirement 'items' must not be empty");
            }
            List<Item> items = new ArrayList<>();
            for (JsonElement element : array) {
                if (element.isJsonPrimitive()) {
                    ResourceLocation id = ResourceLocation.parse(element.getAsString());
                    Item item = BuiltInRegistries.ITEM.get(id);
                    if (item == Items.AIR) {
                        throw new JsonSyntaxException("Unknown item in task requirement: " + id);
                    }
                    items.add(item);
                } else {
                    ItemStack stack = parseStack(element, provider);
                    if (stack.isEmpty()) {
                        throw new JsonSyntaxException("Task requirement 'items' entries must not be empty");
                    }
                    items.add(stack.getItem());
                }
            }
            int finalCount = count > 0 ? count : 1;
            return ofItems(items, finalCount, consume);
        }

        throw new JsonSyntaxException("Task 'submit' needs one of 'item', 'tag' or 'items'");
    }

    public static ItemStack parseStack(JsonElement element, HolderLookup.Provider provider) {
        if (element == null || element.isJsonNull()) {
            return ItemStack.EMPTY;
        }
        if (element.isJsonPrimitive()) {
            ResourceLocation id = ResourceLocation.parse(element.getAsString());
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item == Items.AIR) {
                throw new JsonSyntaxException("Unknown item: " + id);
            }
            return new ItemStack(item);
        }
        if (!element.isJsonObject()) {
            throw new JsonSyntaxException("Expected an item id or an item stack object");
        }
        var result = BookSpotlightPage.ITEM_STACK_CODEC.parse(provider.createSerializationContext(JsonOps.INSTANCE), element);
        return result.result().orElseThrow(() -> new JsonParseException("Invalid item stack: " + result.error().map(Object::toString).orElse("unknown error")));
    }

    // ---------------------------------------------------------------------
    // Network
    // ---------------------------------------------------------------------

    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeBoolean(this.template != null);
        if (this.template != null) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.template);
        }
        buffer.writeBoolean(this.tagId != null);
        if (this.tagId != null) {
            buffer.writeResourceLocation(this.tagId);
        }
        buffer.writeVarInt(this.items.size());
        for (Item item : this.items) {
            buffer.writeResourceLocation(BuiltInRegistries.ITEM.getKey(item));
        }
        buffer.writeVarInt(this.count);
        buffer.writeBoolean(this.consume);
    }

    public static TaskItemRequirement fromNetwork(RegistryFriendlyByteBuf buffer) {
        ItemStack template = buffer.readBoolean() ? ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer) : ItemStack.EMPTY;
        ResourceLocation tagId = buffer.readBoolean() ? buffer.readResourceLocation() : null;
        int itemCount = buffer.readVarInt();
        List<Item> items = new ArrayList<>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            items.add(BuiltInRegistries.ITEM.get(buffer.readResourceLocation()));
        }
        int count = buffer.readVarInt();
        boolean consume = buffer.readBoolean();
        return new TaskItemRequirement(template.isEmpty() ? null : template, tagId, items, count, consume);
    }

    public static List<Item> emptyList() {
        return Collections.emptyList();
    }
}