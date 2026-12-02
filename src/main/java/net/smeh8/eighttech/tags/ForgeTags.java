package net.smeh8.eighttech.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ForgeTags {
    public static final TagKey<Block> STORAGE_BLOCKS = TagKey.create(
            Registries.BLOCK,
            new ResourceLocation("forge", "storage_blocks")
    );

    public static final TagKey<Item> STORAGE_BLOCKS_ITEM = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "storage_blocks")
    );
    public static final TagKey<Item> INGOTS = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "ingots")
    );
    public static final TagKey<Item> PLATES = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "plates")
    );
    public static final TagKey<Item> DENSE_PLATES = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "dense_plates")
    );
    public static final TagKey<Item> SHEETS = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "sheets")
    );
    public static final TagKey<Item> RODS = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "rods")
    );
    public static final TagKey<Item> GEARS = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "gears")
    );
    public static final TagKey<Item> SMALL_GEARS = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "small_gears")
    );
    public static final TagKey<Item> DUSTS = TagKey.create(
            Registries.ITEM,
            new ResourceLocation("forge", "dusts")
    );
}
