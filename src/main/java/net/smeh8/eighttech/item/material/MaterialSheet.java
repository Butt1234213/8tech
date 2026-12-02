package net.smeh8.eighttech.item.material;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import net.smeh8.eighttech.block.material.hull.MaterialHull;

public class MaterialSheet extends Item {
    public MaterialSheet(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext pContext) {
        Level level = pContext.getLevel();
        BlockPos position = pContext.getClickedPos();
        Direction side = pContext.getClickedFace();
        Player player = pContext.getPlayer();

        if (player != null && !player.isCrouching()) return super.useOn(pContext);

        if (level.getBlockEntity(position) instanceof MaterialHull.Entity entity
                && entity.getMaterial().itemRegistries.get("sheet") != null) {

            ItemStack item = pContext.getItemInHand();
            Item sheet = entity.getMaterial().itemRegistries.get("sheet").get();

            if (entity.getOpenSide(side) && item.getItem() == sheet) {
                if (!level.isClientSide()) {
                    entity.setOpenSide(side, false);

                    if (player == null || !player.getAbilities().instabuild) {
                        item.shrink(1);
                    }

                    //resets back to a casing if all sides are closed
                    if (entity.allSidesClosed() && entity.getMaterial().blockRegistries.get("casing") != null) {
                        Block casing = entity.getMaterial().blockRegistries.get("casing").get();
                        BlockState casingState = casing.defaultBlockState();
                        level.setBlockAndUpdate(position, casingState);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }
        return super.useOn(pContext);
    }
}
