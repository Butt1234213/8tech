package net.smeh8.eighttech.compat;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.ponder.CreatePonderPlugin;
import com.tterrag.registrate.providers.ProviderType;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.IEventBus;

import net.smeh8.eighttech.EightTech;
import net.smeh8.eighttech.tags.ForgeTags;

import java.util.function.BiConsumer;

public class RegistratePlugin {
    public static void init(CreateRegistrate registrate, IEventBus eventBus) {
        EightTech.LOGGER.info("Initializing 8tech's Registrate instance");
        registrate.registerEventListeners(eventBus);

        addExistingLang(registrate);
        addExistingTags(registrate);
    }

    public static void addExistingLang(CreateRegistrate registrate) {
        registrate.addRawLang("creativetab.eighttech_blocks_tab", "8Tech Blocks");
        registrate.addRawLang("creativetab.eighttech_items_tab", "8Tech Items");

        registrate.addRawLang("gui.eighttech.material_hull_side", "%s (%s)");
        registrate.addRawLang("direction.eighttech.north", "North");
        registrate.addRawLang("direction.eighttech.south", "South");
        registrate.addRawLang("direction.eighttech.east", "East");
        registrate.addRawLang("direction.eighttech.west", "West");
        registrate.addRawLang("direction.eighttech.up", "Up");
        registrate.addRawLang("direction.eighttech.down", "Down");
    }

    public static void addExistingTags(CreateRegistrate registrate) {
        //for some reason glowstone blocks aren't given tags sooo
        registrate.addDataGenerator(ProviderType.ITEM_TAGS, provider -> {
            provider.addTag(ForgeTags.STORAGE_BLOCKS_ITEM)
                    .add(Items.GLOWSTONE);
            provider.addTag(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "storage_blocks/glowstone")))
                    .add(Items.GLOWSTONE);
        });

        registrate.addDataGenerator(ProviderType.BLOCK_TAGS, provider -> {
            provider.addTag(ForgeTags.STORAGE_BLOCKS)
                    .add(Blocks.GLOWSTONE);
            provider.addTag(TagKey.create(Registries.BLOCK, new ResourceLocation("forge", "storage_blocks/glowstone")))
                    .add(Blocks.GLOWSTONE);
        });
    }
}
