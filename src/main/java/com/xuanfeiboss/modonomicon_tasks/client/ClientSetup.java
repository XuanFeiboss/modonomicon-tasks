package com.xuanfeiboss.modonomicon_tasks.client;

import com.klikli_dev.modonomicon.client.render.page.PageRendererRegistry;
import com.xuanfeiboss.modonomicon_tasks.TaskIds;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.task.TaskClientCache;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ClientSetup::onClientSetup);
        NeoForge.EVENT_BUS.addListener(ClientSetup::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(TaskSidebarController::onRenderPost);
        NeoForge.EVENT_BUS.addListener(TaskSidebarController::onMouseButtonPressed);
        NeoForge.EVENT_BUS.addListener(TaskSidebarController::onMouseScrolled);
        NeoForge.EVENT_BUS.addListener(TaskSidebarController::onKeyPressed);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PageRendererRegistry.registerPageRenderer(TaskIds.PAGE_TASK,
                page -> new BookTaskPageRenderer((BookTaskPage) page)));
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        TaskClientCache.clear();
        TaskUiMemory.clear();
        TaskSidebarController.clear();
        SidebarClientData.clear();
    }
}