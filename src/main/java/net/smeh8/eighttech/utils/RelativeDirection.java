package net.smeh8.eighttech.utils;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public class RelativeDirection {
    public static Direction getRelative(Direction front, Relative relative) {
        return getRelative(front, relative, Direction.NORTH);
    }

    public static Direction getRelative(Direction front, Relative relative, @Nullable Direction playerFacing) {
        if (front.getAxis() == Direction.Axis.Y) {
            Direction facing = (playerFacing != null && playerFacing.getAxis().isHorizontal())
                    ? playerFacing
                    : Direction.NORTH;

            return switch (relative) {
                case FRONT -> front;
                case BACK -> front.getOpposite();
                case UP -> facing;
                case DOWN -> facing.getOpposite();
                case LEFT -> facing.getCounterClockWise();
                case RIGHT -> facing.getClockWise();
            };
        }

        return switch (relative) {
            case FRONT -> front;
            case BACK -> front.getOpposite();
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> front.getClockWise();
            case RIGHT -> front.getCounterClockWise();
        };
    }

    public enum Relative {
        FRONT,
        BACK,
        LEFT,
        RIGHT,
        UP,
        DOWN
    }
}
