package net.smeh8.eighttech.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.block.AllBlocks;

public class CreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EightTech.MOD_ID);

    public static final RegistryObject<CreativeModeTab> ITEM_TAB = CREATIVE_TABS.register("eighttech_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(AllItems.TEST_ITEM.get()))
                    .title(Component.translatable("creativetab.eighttech_items_tab"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(AllItems.TEST_ITEM.get());
                        output.accept(AllItems.POOP_FART.get());
                        output.accept(AllItems.CROWBAR.get());
                        output.accept(AllItems.ULV_SCREEN.get());
                    })
                    .build()
    );
    public static final RegistryObject<CreativeModeTab> BLOCK_TAB = CREATIVE_TABS.register("eighttech_blocks_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(AllBlocks.TEST_BLOCK.get()))
                    .title(Component.translatable("creativetab.eighttech_blocks_tab"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(AllBlocks.TEST_BLOCK.get());
                    })
                    .build()
    );

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}
