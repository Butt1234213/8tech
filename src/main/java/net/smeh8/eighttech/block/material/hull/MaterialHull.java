package net.smeh8.eighttech.block.material.hull;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import net.smeh8.eighttech.item.material.tool.MaterialCrowbar;
import net.smeh8.eighttech.rendering.IGridHighlightable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.smeh8.eighttech.material.Material;
import net.smeh8.eighttech.screen.material.hull.MaterialHullMenu;
import net.smeh8.eighttech.item.AllItems;
import net.smeh8.eighttech.screen.material.hull.ScreenMenu;
import net.smeh8.eighttech.tier.Tier;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class MaterialHull extends BaseEntityBlock implements IWrenchable, IBE<MaterialHull.Entity>, IGridHighlightable {
    private final Material material;

    public static class HullProperties {
        public enum FaceState implements StringRepresentable {
            CLOSED("closed"),
            OPEN("open"),

            PANE("pane"),
            SCREEN("screen")
            ;

            private final String name;
            FaceState(String name) {
                this.name = name;
            }

            @Override
            public @NotNull String getSerializedName() {
                return this.name;
            }
        }

        public static final EnumProperty<FaceState> NORTH = EnumProperty.create("north", FaceState.class);
        public static final EnumProperty<FaceState> SOUTH = EnumProperty.create("south", FaceState.class);
        public static final EnumProperty<FaceState> EAST = EnumProperty.create("east", FaceState.class);
        public static final EnumProperty<FaceState> WEST = EnumProperty.create("west", FaceState.class);
        public static final EnumProperty<FaceState> UP = EnumProperty.create("up", FaceState.class);
        public static final EnumProperty<FaceState> DOWN = EnumProperty.create("down", FaceState.class);

        public static final Map<Direction, EnumProperty<FaceState>> FACE_PROPERTIES = Map.of(
                Direction.NORTH, NORTH,
                Direction.SOUTH, SOUTH,
                Direction.EAST, EAST,
                Direction.WEST, WEST,
                Direction.UP, UP,
                Direction.DOWN, DOWN
        );

        public enum EncasedState implements StringRepresentable {
            NONE("none", new ResourceLocation("minecraft", "air")),

            ULV_FLUID_PIPE("ulv_fluid_pipe", new ResourceLocation("create", "fluid_pipe"));

            private final String name;
            private final ResourceLocation registryId;

            EncasedState(String name, ResourceLocation registryId) {
                this.name = name;
                this.registryId = registryId;
            }

            @Override
            public @NotNull String getSerializedName() {
                return this.name;
            }

            public ResourceLocation getRegistryId() {
                return this.registryId;
            }
        }

        public static final EnumProperty<EncasedState> ENCASED = EnumProperty.create("encased", EncasedState.class);
    }

    public MaterialHull(Properties pProperties, Material material) {
        super(pProperties);
        this.material = material;

        BlockState defaultState = stateDefinition.any()
                .setValue(HullProperties.NORTH, HullProperties.FaceState.CLOSED)
                .setValue(HullProperties.SOUTH, HullProperties.FaceState.CLOSED)
                .setValue(HullProperties.EAST, HullProperties.FaceState.CLOSED)
                .setValue(HullProperties.WEST, HullProperties.FaceState.CLOSED)
                .setValue(HullProperties.UP, HullProperties.FaceState.CLOSED)
                .setValue(HullProperties.DOWN, HullProperties.FaceState.CLOSED)
                ;

        this.registerDefaultState(EncasedHull.applyDefaultState(defaultState));
    }

    public static final Properties PROPERTIES = Properties.of()
            .mapColor(MapColor.METAL)
            .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 6.0F)
            .sound(SoundType.METAL)
            .noOcclusion();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(
                HullProperties.NORTH,
                HullProperties.SOUTH,
                HullProperties.EAST,
                HullProperties.WEST,
                HullProperties.UP,
                HullProperties.DOWN
        );
        EncasedHull.appendProperties(pBuilder);
    }

    public static void setSideOpen(Level level, BlockPos pos, BlockState state, Direction side, boolean open) {
        EnumProperty<MaterialHull.HullProperties.FaceState> prop = HullProperties.FACE_PROPERTIES.get(side);
        if (prop == null) return;

        MaterialHull.HullProperties.FaceState targetState;
        if (!open) targetState = MaterialHull.HullProperties.FaceState.CLOSED;
        else targetState = MaterialHull.HullProperties.FaceState.OPEN;

        if (state.getValue(prop) != targetState) {
            level.setBlockAndUpdate(pos, state.setValue(prop, targetState));
        }
    }

    @SuppressWarnings("deprecation") @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState pState) {
        return RenderShape.MODEL;
    }

    @SuppressWarnings("deprecation") @Override
    public @NotNull BlockState updateShape(@NotNull BlockState pState, @NotNull Direction pDirection, @NotNull BlockState pNeighborState, @NotNull LevelAccessor pLevel, @NotNull BlockPos pPos, @NotNull BlockPos pNeighborPos) {
        pState = EncasedHull.updateConnections(pState, pDirection, pNeighborState, pLevel, pPos, pNeighborPos);

        return super.updateShape(pState, pDirection, pNeighborState, pLevel, pPos, pNeighborPos);
    }

    @SuppressWarnings("deprecation") @Override
    public void onRemove(BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos, BlockState pNewState, boolean pMovedByPiston) {
        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
            if (blockEntity instanceof MaterialHull.Entity hullEntity) {
                hullEntity.drops();
            }
        }

        super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
    }

    @SuppressWarnings("deprecation") @Override
    public @NotNull InteractionResult use(@NotNull BlockState pState, Level pLevel, @NotNull BlockPos pPos, @NotNull Player pPlayer, @NotNull InteractionHand pHand, @NotNull BlockHitResult pHit) {
        if (!pLevel.isClientSide()) {
            BlockEntity entity = pLevel.getBlockEntity(pPos);
            if(entity instanceof MaterialHull.Entity hullEntity) {
                Direction side = pHit.getDirection();

                if (!hullEntity.getOpenSide(side)) return InteractionResult.sidedSuccess(pLevel.isClientSide());

                hullEntity.setLastInteractedSide(side);

                InteractionResult encaseResult = EncasedHull.encase(pState, pLevel, pPos, pPlayer, pHand);
                if (encaseResult.consumesAction()) {
                    return encaseResult;
                }

                MenuProvider tieredScreenProvider = hullEntity.createTieredScreenMenuProvider(Tier.ULV);

                if (pPlayer.isCrouching()) {
                    NetworkHooks.openScreen((ServerPlayer)pPlayer, hullEntity, buf -> {
                        buf.writeBlockPos(pPos);
                        buf.writeEnum(side);
                    });
                } else {
                    if (hullEntity.hasScreenOnSide(side)) {
                        NetworkHooks.openScreen((ServerPlayer)pPlayer, tieredScreenProvider, buf -> {
                            buf.writeBlockPos(pPos);
                            buf.writeEnum(side);
                        });
                    } else {
                        pPlayer.displayClientMessage(Component.literal("No openable upgrade inserted!"), true);
                    }
                }
            } else {
                throw new IllegalStateException("No container provider");
            }
        }

        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        InteractionResult result = EncasedHull.wrenchUnencase(state, context);
        if (result.consumesAction()) {
            return result;
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    public boolean shouldRenderGrid(Player player, BlockPos pos, BlockState state, ItemStack held) {
        //temp
        return held.getItem() instanceof MaterialCrowbar;
    }

    @Override
    public Class<Entity> getBlockEntityClass() {
        return MaterialHull.Entity.class;
    }
    @Override
    public BlockEntityType<? extends Entity> getBlockEntityType() {
        return this.material.hullBlockEntity.get();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pPos, @NotNull BlockState pState) {
        return this.material.hullBlockEntity != null ? this.material.hullBlockEntity.get().create(pPos, pState) : null;
    }

    public static class Entity extends SmartBlockEntity implements MenuProvider {
        private Direction lastInteractedSide = Direction.NORTH;
        protected final ContainerData data;
        private final Material material;

        private final Map<Direction, ItemStackHandler> sideItemHandlers = new EnumMap<>(Direction.class);
        private final Map<Direction, LazyOptional<IItemHandler>> sideLazyItemHandlers = new EnumMap<>(Direction.class);

        // if I don't add this, each hull takes like 20+ seconds to register due to minecraft computing all 90m+ blockstate possibilities
        private final EnumSet<Direction> pipeConnections = EnumSet.noneOf(Direction.class);
        public static final ModelProperty<EnumSet<Direction>> PIPE_CONNECTIONS_PROP = new ModelProperty<>();

        private IEncasedModule encasedModule = IEncasedModule.EMPTY;

        public Entity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState, Material mat) {
            super(pType, pPos, pBlockState);

            this.data = new ContainerData() {
                @Override
                public int get(int pIndex) { return 0; }
                @Override
                public void set(int pIndex, int pValue) {}
                @Override
                public int getCount() { return 1; }
            };

            this.material = mat;

            for (Direction d : Direction.values()) {
                this.sideItemHandlers.put(d, new ItemStackHandler(1) {
                    @Override
                    public int getSlotLimit(int slot) {
                        return 1;
                    }

                    @Override
                    protected void onContentsChanged(int slot) {
                        setChanged();
                        if (level != null && !level.isClientSide()) {
                            updateBlockState();
                        }
                    }
                });
                this.sideLazyItemHandlers.put(d, LazyOptional.empty());
            }

            updateEncasedModule(pBlockState);
        }

        @Override
        public @NotNull ModelData getModelData() {
            return ModelData.builder()
                    .with(PIPE_CONNECTIONS_PROP, EnumSet.copyOf(this.pipeConnections))
                    .build();
        }

        public EnumSet<Direction> getPipeConnectionsCopy() {
            return this.pipeConnections;
        }
        public void setPipeConnections(EnumSet<Direction> newConnections) {
            if (!this.pipeConnections.equals(newConnections)) {
                this.pipeConnections.clear();
                this.pipeConnections.addAll(newConnections);
                this.setChanged();
                if (this.level != null) {
                    if (!this.level.isClientSide) {
                        this.notifyUpdate();
                    } else {
                        this.requestModelDataUpdate();
                    }
                }
            }
        }
        public boolean isPipeConnected(Direction side) {
            return this.pipeConnections.contains(side);
        }

        @Override
        public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
            EncasedHull.registerCreateBehaviours(this, behaviours);
        }

        public MaterialHull.HullProperties.FaceState computeFaceState(Direction side) {
            if (!getOpenSide(side)) return MaterialHull.HullProperties.FaceState.CLOSED;
            else if (hasGlassPaneOnSide(side)) return MaterialHull.HullProperties.FaceState.PANE;
            else if (hasScreenOnSide(side)) return MaterialHull.HullProperties.FaceState.SCREEN;
            return MaterialHull.HullProperties.FaceState.OPEN;
        }

        @SuppressWarnings("deprecation") @Override
        public void setBlockState(@NotNull BlockState pBlockState) {
            super.setBlockState(pBlockState);

            updateEncasedModule(pBlockState);
        }

        public void updateBlockState() {
            if (level == null || level.isClientSide()) return;

            BlockState currentState = getBlockState();
            BlockState newState = currentState;

            for (Direction side : Direction.values()) {
                EnumProperty<MaterialHull.HullProperties.FaceState> prop = MaterialHull.HullProperties.FACE_PROPERTIES.get(side);
                newState = newState.setValue(prop, computeFaceState(side));
            }

            if (!newState.equals(currentState)) {
                level.setBlockAndUpdate(worldPosition, newState);
            }
        }
        private void updateEncasedModule(BlockState state) {
            MaterialHull.HullProperties.EncasedState target = state.getValue(MaterialHull.HullProperties.ENCASED);
            if (this.encasedModule.getType() != target) {
                this.encasedModule.invalidate();
                this.encasedModule = EncasedHull.createModule(target, this);
            }
        }

        @Override
        public void tick() {
            super.tick();
            if (this.level != null && !this.level.isClientSide) {
                this.encasedModule.tickServer(this.level, this.worldPosition, this.getBlockState());
            }
        }

        public void drops() {
            for (Direction d : Direction.values()) {
                SimpleContainer inventory = new SimpleContainer(getInventoryForSide(d).getSlots());
                for (int i = 0; i < getInventoryForSide(d).getSlots(); i++) {
                    inventory.setItem(i, getInventoryForSide(d).getStackInSlot(i));
                }
                if (this.level != null) Containers.dropContents(this.level, this.worldPosition, inventory);
            }
        }
        public void dropSheet(Player pPlayer, Level pLevel, BlockPos pPos) {
            if (this.material.itemRegistries.get("sheet") == null) return;
            ItemStack sheet = new ItemStack((this.material.existingItemRegistries != null && this.material.existingItemRegistries.get("sheet") != null) ?
                    this.material.existingItemRegistries.get("sheet").get() :
                    this.material.itemRegistries.get("sheet")
            );

            if (pPlayer != null) pPlayer.getInventory().placeItemBackInInventory(sheet);
            else Block.popResource(pLevel, pPos, sheet);
        }

        public void setLastInteractedSide(Direction side) {
            this.lastInteractedSide = side;
        }

        public ItemStackHandler getInventoryForSide(Direction side) {
            return this.sideItemHandlers.get(side);
        }

        public void setOpenSide(Direction side, boolean open) {
            if (this.level != null && !this.level.isClientSide()) {
                MaterialHull.setSideOpen(this.level, this.worldPosition, this.getBlockState(), side, open);
            }
        }
        public boolean getOpenSide(Direction side) {
            EnumProperty<MaterialHull.HullProperties.FaceState> prop = MaterialHull.HullProperties.FACE_PROPERTIES.get(side);
            if (prop == null) return false;
            return this.getBlockState().getValue(prop) != MaterialHull.HullProperties.FaceState.CLOSED;
        }
        public boolean allSidesClosed() {
            int closed = 1;
            for (Direction d : Direction.values()) {
                int open = getOpenSide(d) ? 0 : 1;
                closed *= open;
            }
            return closed > 0;
        }

        public boolean hasGlassPaneOnSide(Direction side) {
            if (!this.getOpenSide(side)) return false;

            ItemStack stack = getInventoryForSide(side).getStackInSlot(0);
            return !stack.isEmpty() && stack.is(Items.GLASS_PANE);
        }
        public boolean hasScreenOnSide(Direction side) {
            if (!this.getOpenSide(side)) return false;

            ItemStack stack = getInventoryForSide(side).getStackInSlot(0);
            return !stack.isEmpty() && stack.is(AllItems.ULV_SCREEN.get());
        }

        public boolean getFullyOpenSide(Direction side) {
            if (!this.getOpenSide(side)) return false;

            ItemStack stack = getInventoryForSide(side).getStackInSlot(0);
            return stack.isEmpty();
        }

        public Material getMaterial() {
            return this.material;
        }

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            if (cap == ForgeCapabilities.ITEM_HANDLER && side != null) {
                return this.sideLazyItemHandlers.get(side).cast();
            }
            LazyOptional<T> moduleCap = this.encasedModule.getCapability(cap, side);
            if (moduleCap.isPresent()) {
                return moduleCap;
            }
            return super.getCapability(cap, side);
        }

        @Override
        public void onLoad() {
            super.onLoad();

            for (Direction d : Direction.values()) {
                this.sideLazyItemHandlers.put(d, LazyOptional.of(() -> this.sideItemHandlers.get(d)));
            }
        }

        @Override
        public void invalidateCaps() {
            super.invalidateCaps();

            for (LazyOptional<IItemHandler> handler : this.sideLazyItemHandlers.values()) {
                handler.invalidate();
            }

            this.encasedModule.invalidate();
        }

        @Override
        public @NotNull Component getDisplayName() {
            return Component.translatable(
                    "gui.eighttech.material_hull_side",
                    Component.translatable(getBlockState().getBlock().getDescriptionId()),
                    Component.translatable("direction.eighttech." + this.lastInteractedSide.getName())
            );
        }

        @Override
        public @Nullable AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer) {
            return this.material.hullMenuRegistry != null ? new MaterialHullMenu(
                    this.material.hullMenuRegistry.get(),
                    pContainerId,
                    pPlayerInventory,
                    this,
                    this.data,
                    this.material,
                    this.lastInteractedSide
            ) : null;
        }

        public @Nullable AbstractContainerMenu createTieredScreenMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer, Tier tier) {
            return this.material.screenMenuRegistry != null ? new ScreenMenu(
                    this.material.screenMenuRegistry.get(tier).get(),
                    pContainerId,
                    pPlayerInventory,
                    this,
                    this.data,
                    this.material,
                    this.lastInteractedSide
            ) : null;
        }
        public MenuProvider createTieredScreenMenuProvider(Tier tier) {
            return new SimpleMenuProvider(
                    (pContainerId, pPlayerInventory, pPlayer) -> createTieredScreenMenu(
                            pContainerId, pPlayerInventory, pPlayer, tier
                    ),
                    Component.translatable(
                            "gui.eighttech.material_hull_side",
                            Component.translatable(getBlockState().getBlock().getDescriptionId()),
                            Component.translatable("direction.eighttech." + this.lastInteractedSide.getName()),
                            Component.literal(tier.name())
                    )
            );
        }

        @Override
        protected void write(CompoundTag tag, boolean clientPacket) {
            super.write(tag, clientPacket);

            if (!clientPacket) {
                CompoundTag inventoriesTag = new CompoundTag();
                for (Direction d : Direction.values()) {
                    inventoriesTag.put(d.getName(), this.sideItemHandlers.get(d).serializeNBT());
                }
                tag.put("side_inventories", inventoriesTag);
            }

            byte mask = 0;
            for (Direction d : this.pipeConnections) mask = (byte)(mask | (1 << d.get3DDataValue()));
            tag.putByte("pipe_connections", mask);

            this.encasedModule.write(tag, clientPacket);
        }

        @Override
        protected void read(@NotNull CompoundTag pTag, boolean clientPacket) {
            super.read(pTag, clientPacket);

            this.pipeConnections.clear();
            if (pTag.contains("pipe_connections")) {
                byte mask = pTag.getByte("pipe_connections");
                for (Direction dir : Direction.values()) {
                    if ((mask & (1 << dir.get3DDataValue())) != 0) {
                        this.pipeConnections.add(dir);
                    }
                }
            }

            if (clientPacket) {
                requestModelDataUpdate();
                if (this.level != null) {
                    this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
                }
            }

            if (pTag.contains("side_inventories")) {
                CompoundTag inventoriesTag = pTag.getCompound("side_inventories");
                for (Direction d : Direction.values()) {
                    if (inventoriesTag.contains(d.getName())) this.sideItemHandlers.get(d).deserializeNBT(inventoriesTag.getCompound(d.getName()));
                }
            }

            this.encasedModule.read(pTag, clientPacket);
        }
    }
}
