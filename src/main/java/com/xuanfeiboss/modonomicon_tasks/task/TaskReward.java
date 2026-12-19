package com.xuanfeiboss.modonomicon_tasks.task;

import com.google.gson.JsonObject;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Optional reward granted the first time a task is completed.
 */
public final class TaskReward {
    public static final TaskReward EMPTY = new TaskReward(List.of(), 0, "");

    private final List<ItemStack> items;
    private final int xp;
    private final String command;

    public TaskReward(List<ItemStack> items, int xp, String command) {
        this.items = items.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
        this.xp = Math.max(0, xp);
        this.command = command == null ? "" : command;
    }

    public static TaskReward fromJson(JsonObject json, HolderLookup.Provider provider) {
        List<ItemStack> items = new ArrayList<>();
        if (json.has("items")) {
            for (var element : GsonHelper.getAsJsonArray(json, "items")) {
                ItemStack stack = TaskItemRequirement.parseStack(element, provider);
                if (!stack.isEmpty()) {
                    items.add(stack);
                }
            }
        }
        int xp = GsonHelper.getAsInt(json, "xp", 0);
        String command = GsonHelper.getAsString(json, "command", "");
        return new TaskReward(items, xp, command);
    }

    public List<ItemStack> items() {
        return this.items;
    }

    public int xp() {
        return this.xp;
    }

    public String command() {
        return this.command;
    }

    public boolean isEmpty() {
        return this.items.isEmpty() && this.xp <= 0 && this.command.isBlank();
    }

    public void grant(ServerPlayer player) {
        if (this.isEmpty()) {
            return;
        }
        for (ItemStack stack : this.items) {
            ItemStack copy = stack.copy();
            if (!player.getInventory().add(copy)) {
                player.drop(copy, false);
            }
        }
        if (!this.items.isEmpty()) {
            player.inventoryMenu.broadcastChanges();
        }
        if (this.xp > 0) {
            player.giveExperiencePoints(this.xp);
        }
        if (!this.command.isBlank()) {
            var server = player.getServer();
            if (server != null) {
                String resolved = this.command.replace("{player}", player.getGameProfile().getName());
                var source = player.createCommandSourceStack().withPermission(2).withSuppressedOutput();
                server.getCommands().performPrefixedCommand(source, resolved);
            } else {
                ModonomiconTasks.LOG.warn("Cannot run reward command for task: server is null");
            }
        }
    }

    public void toNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.items.size());
        for (ItemStack stack : this.items) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack);
        }
        buffer.writeVarInt(this.xp);
        buffer.writeUtf(this.command);
    }

    public static TaskReward fromNetwork(RegistryFriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        List<ItemStack> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            items.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer));
        }
        int xp = buffer.readVarInt();
        String command = buffer.readUtf();
        return new TaskReward(items, xp, command);
    }
}