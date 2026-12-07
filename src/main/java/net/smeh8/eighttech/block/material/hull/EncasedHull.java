package net.smeh8.eighttech.block.material.hull;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class EncasedHull {
    public static final EnumProperty<MaterialHull.HullProperties.EncasedState> ENCASED = MaterialHull.HullProperties.ENCASED;

    public static final EnumProperty<MaterialHull.HullProperties.FaceState> NORTH = MaterialHull.HullProperties.NORTH;
    public static final EnumProperty<MaterialHull.HullProperties.FaceState> SOUTH = MaterialHull.HullProperties.SOUTH;
    public static final EnumProperty<MaterialHull.HullProperties.FaceState> EAST = MaterialHull.HullProperties.EAST;
    public static final EnumProperty<MaterialHull.HullProperties.FaceState> WEST = MaterialHull.HullProperties.WEST;
    public static final EnumProperty<MaterialHull.HullProperties.FaceState> UP = MaterialHull.HullProperties.UP;
    public static final EnumProperty<MaterialHull.HullProperties.FaceState> DOWN = MaterialHull.HullProperties.DOWN;

    public static final Map<Direction, EnumProperty<MaterialHull.HullProperties.FaceState>> FACE_PROPERTIES = Map.of(
            Direction.NORTH, NORTH,
            Direction.SOUTH, SOUTH,
            Direction.EAST, EAST,
            Direction.WEST, WEST,
            Direction.UP, UP,
            Direction.DOWN, DOWN
    );

    public static final Map<Direction, BooleanProperty> PIPE_CONNECTIONS = Map.of(
            Direction.NORTH, BooleanProperty.create("pipe_north"),
            Direction.SOUTH, BooleanProperty.create("pipe_south"),
            Direction.EAST, BooleanProperty.create("pipe_east"),
            Direction.WEST, BooleanProperty.create("pipe_west"),
            Direction.UP, BooleanProperty.create("pipe_up"),
            Direction.DOWN, BooleanProperty.create("pipe_down")
    );

    public static void appendProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ENCASED);
    }

    public static BlockState applyDefaultState(BlockState state) {
        return state.setValue(ENCASED, MaterialHull.HullProperties.EncasedState.NONE);
    }

    public static InteractionResult encase(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (state.getValue(ENCASED) != MaterialHull.HullProperties.EncasedState.NONE) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return InteractionResult.PASS;
        }

        MaterialHull.HullProperties.EncasedState matchedState = getEncasedStateForItem(held);
        if (matchedState == MaterialHull.HullProperties.EncasedState.NONE) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            BlockState newState = state.setValue(ENCASED, matchedState);
            level.setBlock(pos, newState, Block.UPDATE_ALL);

            refreshAllConnections(newState, level, pos);

            if (matchedState == MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE) {
                FluidPropagator.propagateChangedPipe(level, pos, newState);
            }

            if (!player.isCreative()) {
                held.shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static InteractionResult wrenchUnencase(BlockState state, UseOnContext context) {
        MaterialHull.HullProperties.EncasedState current = state.getValue(ENCASED);
        if (current == MaterialHull.HullProperties.EncasedState.NONE) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (!level.isClientSide) {
            BlockState newState = applyDefaultState(state);
            level.setBlock(pos, newState, Block.UPDATE_ALL);

            if (level.getBlockEntity(pos) instanceof MaterialHull.Entity hullBe) {
                hullBe.setPipeConnections(EnumSet.noneOf(Direction.class));
            }

            if (current == MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE) {
                FluidPropagator.propagateChangedPipe(level, pos, newState);
            }

            // Return the pipe item to the player or drop it in world
            Item pipeItem = ForgeRegistries.ITEMS.getValue(current.getRegistryId());
            if (pipeItem != null && (player == null || !player.isCreative())) {
                ItemStack drop = new ItemStack(pipeItem);
                if (player != null) {
                    player.getInventory().placeItemBackInInventory(drop);
                } else {
                    Block.popResource(level, pos, drop);
                }
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static BlockState updateConnections(BlockState state, Direction side, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof MaterialHull.Entity hullBe)) {
            return state;
        }

        MaterialHull.HullProperties.EncasedState encased = state.getValue(ENCASED);
        if (encased == MaterialHull.HullProperties.EncasedState.NONE) {
            hullBe.setPipeConnections(EnumSet.noneOf(Direction.class));
            return state;
        }

        EnumSet<Direction> updatedConnections = hullBe.getPipeConnectionsCopy();
        boolean connected = canConnectTo(encased, level, pos, side, neighborState, neighborPos);

        boolean changed = (connected ? updatedConnections.add(side) : updatedConnections.remove(side)) && hullBe.getFullyOpenSide(side);
        if (changed) {
            hullBe.setPipeConnections(updatedConnections);
            if (level instanceof Level realLevel && encased == MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE) {
                FluidPropagator.propagateChangedPipe(realLevel, pos, state);
            }
        }

        return state;
    }

    private static void refreshAllConnections(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof MaterialHull.Entity hullBe)) {
            return;
        }

        MaterialHull.HullProperties.EncasedState encased = state.getValue(ENCASED);
        if (encased == MaterialHull.HullProperties.EncasedState.NONE) {
            hullBe.setPipeConnections(EnumSet.noneOf(Direction.class));
            return;
        }

        EnumSet<Direction> newConnections = EnumSet.noneOf(Direction.class);
        for (Direction d : Direction.values()) {
            BlockPos neighborPos = pos.relative(d);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (canConnectTo(encased, level, pos, d, neighborState, neighborPos)) {
                newConnections.add(d);
            }
        }
        hullBe.setPipeConnections(newConnections);
    }

    private static boolean canConnectTo(MaterialHull.HullProperties.EncasedState encased, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState neighborState, BlockPos neighborPos) {
        if (encased == MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE) {
            if (FluidPipeBlock.isPipe(neighborState) || AllBlocks.MECHANICAL_PUMP.has(neighborState)) {
                return true;
            } else if (neighborState.getBlock() instanceof MaterialHull && neighborState.getValue(ENCASED) == MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE) {
                return true;
            }

            var be = level.getBlockEntity(neighborPos);
            return be != null && be.getCapability(ForgeCapabilities.FLUID_HANDLER, side.getOpposite()).isPresent();
        }
        return false;
    }

    private static MaterialHull.HullProperties.EncasedState getEncasedStateForItem(ItemStack stack) {
        ResourceLocation itemKey = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemKey == null) return MaterialHull.HullProperties.EncasedState.NONE;

        for (MaterialHull.HullProperties.EncasedState state : MaterialHull.HullProperties.EncasedState.values()) {
            if (state != MaterialHull.HullProperties.EncasedState.NONE && state.getRegistryId().equals(itemKey)) return state;
        }
        return MaterialHull.HullProperties.EncasedState.NONE;
    }

    public static void registerCreateBehaviours(SmartBlockEntity be, List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new HullFluidTransportBehaviour(be));
    }

    public static IEncasedModule createModule(MaterialHull.HullProperties.EncasedState state, MaterialHull.Entity be) {
        return switch (state) {
            case ULV_FLUID_PIPE -> new ULVFluidPipeModule();
            default -> IEncasedModule.EMPTY;
        };
    }

    private static class HullFluidTransportBehaviour extends FluidTransportBehaviour {
        public HullFluidTransportBehaviour(SmartBlockEntity be) {
            super(be);
        }

        @Override
        public boolean canHaveFlowToward(BlockState state, Direction direction) {
            if (state.getValue(ENCASED) != MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE) return false;
            else if (state.getValue(FACE_PROPERTIES.get(direction)) != MaterialHull.HullProperties.FaceState.OPEN) return false;

            Level level = getWorld();
            BlockPos position = getPos();
            if (level == null || position == null) return false;

            BlockPos neighborPos = position.relative(direction);

            return canConnectTo(state.getValue(ENCASED), level, position, direction, level.getBlockState(neighborPos), neighborPos);
        }
    }

    private static class ULVFluidPipeModule implements IEncasedModule {
        @Override
        public MaterialHull.HullProperties.EncasedState getType() {
            return MaterialHull.HullProperties.EncasedState.ULV_FLUID_PIPE;
        }
    }
}
