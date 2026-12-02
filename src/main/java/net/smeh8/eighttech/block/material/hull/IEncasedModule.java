package net.smeh8.eighttech.block.material.hull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import javax.annotation.Nullable;

public interface IEncasedModule {
    IEncasedModule EMPTY = () -> MaterialHull.HullProperties.EncasedState.NONE;

    MaterialHull.HullProperties.EncasedState getType();

    default void tickServer(Level level, BlockPos pos, BlockState state) {}
    default <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        return LazyOptional.empty();
    }
    default void write(CompoundTag tag, boolean clientPacket) {}
    default void read(CompoundTag tag, boolean clientPacket) {}
    default void invalidate() {}
}
