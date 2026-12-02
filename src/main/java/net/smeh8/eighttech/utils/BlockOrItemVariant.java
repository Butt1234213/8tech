package net.smeh8.eighttech.utils;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public class BlockOrItemVariant {
    public sealed interface BlockOrItem permits BlockVal, ItemVal {}
    public record BlockVal(Supplier<? extends Block> value) implements BlockOrItem {}
    public record ItemVal(Supplier<? extends Item> value) implements BlockOrItem {}
}