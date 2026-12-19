package com.xuanfeiboss.modonomicon_tasks;

import com.klikli_dev.modonomicon.item.ModonomiconItem;
import com.klikli_dev.modonomicon.registry.DataComponentRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistries {
    private ModRegistries() {
    }

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, ModonomiconTasks.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModonomiconTasks.MOD_ID);

    public static final DeferredHolder<Item, Item> GUIDE_BOOK = ITEMS.register("guide_book", () ->
            new ModonomiconItem(new Item.Properties()
                    .stacksTo(1)
                    .component(DataComponentRegistry.BOOK_ID.get(), TaskIds.GUIDE_BOOK)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.modonomicon_tasks"))
                    .icon(() -> new ItemStack(GUIDE_BOOK.get()))
                    .displayItems((parameters, output) -> output.accept(new ItemStack(GUIDE_BOOK.get())))
                    .build());
}