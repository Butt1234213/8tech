package net.smeh8.eighttech.rendering;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.smeh8.eighttech.utils.RelativeDirection;

public interface IGridHighlightable {
    default boolean shouldRenderGrid(Player player, BlockPos pos, BlockState state, ItemStack held) {
        return true;
    }

    static Direction getGridDirection(BlockHitResult hitResult, @Nullable Player player) {
        Direction face = hitResult.getDirection();
        BlockPos pos = hitResult.getBlockPos();
        Vec3 hit = hitResult.getLocation();

        double localX = hit.x - pos.getX();
        double localY = hit.y - pos.getY();
        double localZ = hit.z - pos.getZ();

        Direction playerFacing = player != null ? player.getDirection() : Direction.NORTH;

        double u;
        double v;

        switch (face) {
            case NORTH -> { u = 1.0 - localX; v = localY; }
            case SOUTH -> { u = localX; v = localY; }
            case WEST  -> { u = localZ; v = localY; }
            case EAST  -> { u = 1.0 - localZ; v = localY; }
            case UP, DOWN -> {
                switch (playerFacing) {
                    case NORTH -> { u = localX; v = 1.0 - localZ; }
                    case SOUTH -> { u = 1.0 - localX; v = localZ; }
                    case EAST  -> { u = localZ; v = localX; }
                    case WEST  -> { u = 1.0 - localZ; v = 1.0 - localX; }
                    default    -> { u = localX; v = 1.0 - localZ; }
                }
            }
            default -> {
                return face;
            }
        }

        return RelativeDirection.getRelative(face, getRelative(u, v), playerFacing);
    }

    private static RelativeDirection.@NotNull Relative getRelative(double u, double v) {
        boolean left = u < 0.25;
        boolean right = u > 0.75;
        boolean bottom = v < 0.25;
        boolean top = v > 0.75;

        RelativeDirection.Relative relative;

        if ((left || right) && (top || bottom)) relative = RelativeDirection.Relative.BACK;
        else if (top) relative = RelativeDirection.Relative.UP;
        else if (bottom) relative = RelativeDirection.Relative.DOWN;
        else if (left) relative = RelativeDirection.Relative.LEFT;
        else if (right) relative = RelativeDirection.Relative.RIGHT;
        else relative = RelativeDirection.Relative.FRONT;

        return relative;
    }
}
