package net.smeh8.eighttech.item.material.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.smeh8.eighttech.rendering.IGridHighlightable;
import org.jetbrains.annotations.NotNull;

import net.smeh8.eighttech.block.material.MaterialCasing;
import net.smeh8.eighttech.block.material.hull.MaterialHull;

public class MaterialCrowbar extends Item {
    public MaterialCrowbar(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext pContext) {
        Level level = pContext.getLevel();
        BlockPos position = pContext.getClickedPos();
        BlockState clickedState = level.getBlockState(position);
        Player player = pContext.getPlayer();

        if (player != null && !player.isCrouching()) return super.useOn(pContext);

        BlockHitResult hitResult = new BlockHitResult(
                pContext.getClickLocation(),
                pContext.getClickedFace(),
                position,
                pContext.isInside()
        );
        Direction side = IGridHighlightable.getGridDirection(hitResult, player);


        if (level.getBlockEntity(position) instanceof MaterialHull.Entity entity) {
            if (!level.isClientSide() && !entity.getOpenSide(side)) {
                entity.setOpenSide(side, true);
                entity.dropSheet(player, level, position);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (clickedState.getBlock() instanceof MaterialCasing casing) {
            if (clickedState.getBlock() == casing.getMaterial().blockRegistries.get("casing").get()) {
                if (!level.isClientSide()) {
                    Block hullBlock = casing.getMaterial().blockRegistries.get("hull").get();
                    BlockState hullState = hullBlock.defaultBlockState();
                    level.setBlockAndUpdate(position, hullState);

                    if (level.getBlockEntity(position) instanceof MaterialHull.Entity newEntity) {
                        newEntity.setOpenSide(side, true);
                        newEntity.dropSheet(player, level, position);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }
        return super.useOn(pContext);
    }
}
