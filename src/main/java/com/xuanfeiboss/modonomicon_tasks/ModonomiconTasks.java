package com.xuanfeiboss.modonomicon_tasks;

import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.data.BookConditionJsonLoader;
import com.klikli_dev.modonomicon.data.BookPageJsonLoader;
import com.klikli_dev.modonomicon.data.LoaderRegistry;
import com.xuanfeiboss.modonomicon_tasks.book.BookTaskPage;
import com.xuanfeiboss.modonomicon_tasks.client.ClientSetup;
import com.xuanfeiboss.modonomicon_tasks.command.TaskCommands;
import com.xuanfeiboss.modonomicon_tasks.condition.ClickCompletionCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.KjsCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.ScriptConditionRegistry;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskCompletedCondition;
import com.xuanfeiboss.modonomicon_tasks.condition.TaskListCondition;
import com.xuanfeiboss.modonomicon_tasks.event.TaskEvents;
import com.xuanfeiboss.modonomicon_tasks.network.ModNetwork;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ModonomiconTasks.MOD_ID)
public class ModonomiconTasks {
    public static final String MOD_ID = "modonomicon_tasks";
    public static final Logger LOG = LoggerFactory.getLogger("Modonomicon Tasks");

    public ModonomiconTasks(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistries.ITEMS.register(modEventBus);
        ModRegistries.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(ModonomiconTasks::onCommonSetup);
        modEventBus.addListener(ModNetwork::register);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(modEventBus);
        }

        NeoForge.EVENT_BUS.addListener(TaskCommands::register);
        NeoForge.EVENT_BUS.addListener(TaskEvents::onServerTick);
        NeoForge.EVENT_BUS.addListener(TaskEvents::onAdvancement);
        NeoForge.EVENT_BUS.addListener(TaskEvents::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(TaskEvents::onLoggedOut);
    }

    @SuppressWarnings("unchecked")
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Register the custom Modonomicon page type that hosts original book text plus a bottom task hint.
            LoaderRegistry.registerPageLoader(
                    TaskIds.PAGE_TASK,
                    (BookPageJsonLoader<? extends BookPage>) BookTaskPage::fromJson,
                    BookTaskPage::fromNetwork);

            // Register the extended unlock conditions usable on pages, entries, categories and tasks.
            LoaderRegistry.registerConditionLoader(
                    TaskIds.CONDITION_TASK_COMPLETED,
                    (BookConditionJsonLoader<? extends BookCondition>) TaskCompletedCondition::fromJson,
                    TaskCompletedCondition::fromNetwork);
            LoaderRegistry.registerConditionLoader(
                    TaskIds.CONDITION_ALL_TASKS_COMPLETED,
                    (BookConditionJsonLoader<? extends BookCondition>) (parentId, json, provider) ->
                            TaskListCondition.fromJson(parentId, json, provider, true),
                    buffer -> TaskListCondition.fromNetwork(buffer, true));
            LoaderRegistry.registerConditionLoader(
                    TaskIds.CONDITION_ANY_TASKS_COMPLETED,
                    (BookConditionJsonLoader<? extends BookCondition>) (parentId, json, provider) ->
                            TaskListCondition.fromJson(parentId, json, provider, false),
                    buffer -> TaskListCondition.fromNetwork(buffer, false));
            LoaderRegistry.registerConditionLoader(
                    TaskIds.CONDITION_KJS,
                    (BookConditionJsonLoader<? extends BookCondition>) KjsCondition::fromJson,
                    KjsCondition::fromNetwork);
            LoaderRegistry.registerConditionLoader(
                    TaskIds.CONDITION_CLICK,
                    (BookConditionJsonLoader<? extends BookCondition>) ClickCompletionCondition::fromJson,
                    ClickCompletionCondition::fromNetwork);

            ScriptConditionRegistry.clear();
            TaskCatalog.invalidate();
            LOG.info("Modonomicon Tasks initialized: page type + 5 conditions registered.");
        });
    }
}