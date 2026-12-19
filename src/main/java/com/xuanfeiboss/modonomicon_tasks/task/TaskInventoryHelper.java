package com.xuanfeiboss.modonomicon_tasks.task;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Collects the result of inspecting a single inventory requirement (pure helper, client and server safe).
 */
public final class TaskInventoryHelper {
    private TaskInventoryHelper() {
    }

    public static int countMatching(net.minecraft.world.entity.player.Player player, TaskItemRequirement requirement) {
        int total = 0;
        var inventory = player.getInventory();
        for (ItemStack stack : inventory.items) {
            if (requirement.matches(stack)) {
                total += stack.getCount();
            }
        }
        for (ItemStack stack : inventory.offhand) {
            if (requirement.matches(stack)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    /**
     * Removes up to {@code amount} matching items from the player's main inventory and offhand.
     *
     * @return the amount that was actually removed
     */
    public static int consumeMatching(net.minecraft.world.entity.player.Player player, TaskItemRequirement requirement, int amount) {
        if (amount <= 0) {
            return 0;
        }
        int remaining = amount;
        var inventory = player.getInventory();

        for (int i = 0; i < inventory.items.size() && remaining > 0; i++) {
            ItemStack stack = inventory.items.get(i);
            if (requirement.matches(stack)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }
        for (int i = 0; i < inventory.offhand.size() && remaining > 0; i++) {
            ItemStack stack = inventory.offhand.get(i);
            if (requirement.matches(stack)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }

        int removed = amount - remaining;
        if (removed > 0) {
            inventory.setChanged();
            player.inventoryMenu.broadcastChanges();
        }
        return removed;
    }

    public static ItemStack displayStack(ItemStack template, net.minecraft.tags.TagKey<Item> tag, java.util.List<Item> items) {
        if (template != null && !template.isEmpty()) {
            return template.copyWithCount(1);
        }
        if (tag != null) {
            var named = BuiltInRegistries.ITEM.getTag(tag);
            if (named.isPresent() && named.get().size() > 0) {
                Item item = named.get().get(0).value();
                return new ItemStack(item);
            }
        }
        if (items != null) {
            for (Item item : items) {
                if (item != null && item != Items.AIR) {
                    return new ItemStack(item);
                }
            }
        }
        return new ItemStack(Items.BARRIER);
    }
}