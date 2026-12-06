package net.smeh8.eighttech.utils;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Contract;
import org.joml.Quaternionf;
import org.joml.Vector3fc;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MatrixUtils {
    private static final Map<Direction, Vector3fc> DIRECTIONAXISES = new HashMap<>();

    static {
        for (Direction d : Direction.values()) DIRECTIONAXISES.put(d, d.step());
    }

    @Contract(pure = true)
    public static Quaternionf getRotation(Vector3fc from, Vector3fc to) {
        return from.rotationTo(to, new Quaternionf());
    }

    @Contract(pure = true)
    public static Quaternionf getRotation(Direction from, Direction to) {
        return getRotation(getDirectionAxis(from), getDirectionAxis(to));
    }

    public static Vector3fc getDirectionAxis(Direction dir) {
        return Objects.requireNonNull(DIRECTIONAXISES.get(dir));
    }
}
