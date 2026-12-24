package com.xuanfeiboss.modonomicon_tasks.event;

import com.xuanfeiboss.modonomicon_tasks.bookscript.BookScriptService;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorService;
import com.xuanfeiboss.modonomicon_tasks.script.TaskScriptService;
import com.xuanfeiboss.modonomicon_tasks.sidebar.SidebarDataRegistry;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class TaskEvents {
    private TaskEvents() {
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        BookScriptService.onServerTick(event.getServer());
        TaskScriptService.onServerTick(event.getServer());
        TaskManager.onServerTick(event.getServer());
        SidebarDataRegistry.onServerTick(event.getServer());
    }

    public static void onAdvancement(AdvancementEvent.AdvancementProgressEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getServer() != null) {
            player.getServer().execute(() -> TaskManager.evaluatePlayer(player, false));
        }
    }

    public static void onDatapackSync(OnDatapackSyncEvent event) {
        TaskCatalog.invalidate();
        BookScriptService.onBooksReloaded();
        var server = event.getPlayerList().getServer();
        // Run on the next tick, after Modonomicon's own datapack sync listener has built and sent raw books.
        server.execute(() -> {
            TaskEditorService.handleDatapackSync(server);
            TaskScriptService.applyAndSync(server);
        });
        event.getRelevantPlayers().forEach(player -> {
            TaskManager.clearPlayerCache(player.getUUID());
            if (player.getServer() != null) {
                player.getServer().execute(() -> TaskManager.evaluatePlayer(player, true));
            }
        });
    }

    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TaskManager.clearPlayerCache(event.getEntity().getUUID());
        SidebarDataRegistry.clearPlayerCache(event.getEntity().getUUID());
    }
}