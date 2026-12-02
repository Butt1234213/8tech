package net.smeh8.eighttech;

import com.google.common.base.Suppliers;
import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.smeh8.eighttech.block.material.hull.HullBakedModel;
import net.smeh8.eighttech.compat.RegistratePlugin;
import org.slf4j.Logger;

import net.smeh8.eighttech.block.AllBlocks;
import net.smeh8.eighttech.item.AllItems;
import net.smeh8.eighttech.item.CreativeModeTabs;
import net.smeh8.eighttech.material.AllMaterials;

import java.util.function.Supplier;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(EightTech.MOD_ID)
public class EightTech  {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "eighttech";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Hook into the Create Registrate library
    public static final Supplier<CreateRegistrate> REGISTRATE = Suppliers.memoize(() -> CreateRegistrate.create(MOD_ID));

    public EightTech(FMLJavaModLoadingContext context)  {
        IEventBus eventBus = context.getModEventBus();

        RegistratePlugin.init(REGISTRATE.get(), eventBus);

        // These exist because you have to get java to realize the static fields exist for some fuckin reason
        String bootItems = AllItems.TEST_ITEM.getId().toString();
        String bootBlocks = AllBlocks.TEST_BLOCK.getId().toString();
        // Client only
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> HullBakedModel::init);

        // Make ITEM_TAB and BLOCK_TAB not null
        CreativeModeTabs.register(eventBus);
        // The compiler whines at me if I define a Material before defining ITEM_TAB and BLOCK_TAB
        AllMaterials.register(eventBus);
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            LOGGER.info("8Tech initializing :)");
        }
    }
}
