package net.smeh8.eighttech.block.material;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.smeh8.eighttech.item.material.tool.MaterialCrowbar;
import net.smeh8.eighttech.material.Material;
import net.smeh8.eighttech.rendering.IGridHighlightable;

public class MaterialCasing extends Block implements IWrenchable, IGridHighlightable {
    private final Material material;

    public MaterialCasing(Properties pProperties, Material material) {
        super(pProperties);
        this.material = material;
    }

    public static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 6.0F)
            .sound(SoundType.METAL);

    public Material getMaterial() {
        return this.material;
    }

    @Override
    public boolean shouldRenderGrid(Player player, BlockPos pos, BlockState state, ItemStack held) {
        //temp
        return held.getItem() instanceof MaterialCrowbar;
    }
}
