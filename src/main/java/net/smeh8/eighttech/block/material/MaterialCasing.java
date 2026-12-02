package net.smeh8.eighttech.block.material;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import net.smeh8.eighttech.material.Material;

public class MaterialCasing extends Block implements IWrenchable {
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
}
