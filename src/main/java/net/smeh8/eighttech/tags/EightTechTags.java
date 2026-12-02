package net.smeh8.eighttech.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.smeh8.eighttech.tier.VoltageTier;
import net.smeh8.eighttech.tier.VoltageTiers;

import java.util.Locale;

public class EightTechTags {
    public static final TagKey<Block> CASING = TagKey.create(
            Registries.BLOCK,
            new ResourceLocation("eighttech", "casing")
    );
    public static final TagKey<Block> HULL = TagKey.create(
            Registries.BLOCK,
            new ResourceLocation("eighttech", "hull")
    );

    public static final TagKey<Item> CROWBAR = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("eighttech", "crowbar")
    );

    public static TagKey<Block> block_tier_material(VoltageTier tier) {
        String tierName = String.valueOf(VoltageTiers.VOLTAGE_TIER_INDEX.get(tier)).toLowerCase(Locale.ROOT);
        return TagKey.create(
                Registries.BLOCK,
                new ResourceLocation("eighttech", tierName + "_material")
        );
    }

    public static TagKey<Item> item_tier_material(VoltageTier tier) {
        String tierName = String.valueOf(VoltageTiers.VOLTAGE_TIER_INDEX.get(tier)).toLowerCase(Locale.ROOT);
        return TagKey.create(
                Registries.ITEM,
                new ResourceLocation("eighttech", tierName + "_material")
        );
    }
}
