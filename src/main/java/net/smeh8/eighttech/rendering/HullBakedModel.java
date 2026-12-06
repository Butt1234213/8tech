package net.smeh8.eighttech.rendering;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.smeh8.eighttech.block.material.hull.EncasedHull;
import net.smeh8.eighttech.block.material.hull.MaterialHull;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class HullBakedModel extends BakedModelWrapper<BakedModel> {
    public HullBakedModel(BakedModel originalModel) {
        super(originalModel);
    }

    public static void init() {
        // does nothing, just registers the static fields :)
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData extraData, @Nullable RenderType renderType) {
        List<BakedQuad> baseQuads = super.getQuads(state, side, rand, extraData, renderType);
        if (renderType == null) return baseQuads;
        if (state == null || !(state.getBlock() instanceof MaterialHull)) return baseQuads;
        if (state.getValue(EncasedHull.ENCASED) == MaterialHull.HullProperties.EncasedState.NONE) return baseQuads;

        EnumSet<Direction> directions = extraData.get(MaterialHull.Entity.PIPE_CONNECTIONS_PROP);
        if (directions == null || directions.isEmpty()) return baseQuads;

        // baseQuads is immutable
        List<BakedQuad> newQuads = new ArrayList<>(baseQuads);

        for (Direction d : directions) {
            PartialModel connection = AllPartialModels.PIPE_ATTACHMENTS.get(FluidTransportBehaviour.AttachmentTypes.ComponentPartials.CONNECTION).get(d);
            if (connection != null) newQuads.addAll(connection.get().getQuads(state, side, rand, ModelData.EMPTY, renderType));

            PartialModel rim = AllPartialModels.PIPE_ATTACHMENTS.get(FluidTransportBehaviour.AttachmentTypes.ComponentPartials.RIM).get(d);
            if (rim != null) newQuads.addAll(rim.get().getQuads(state, side, rand, ModelData.EMPTY, renderType));
        }

        return newQuads;
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
        ChunkRenderTypeSet baseTypes = super.getRenderTypes(state, rand, data);

        if (state.getBlock() instanceof MaterialHull && state.getValue(EncasedHull.ENCASED) != MaterialHull.HullProperties.EncasedState.NONE) {
            return ChunkRenderTypeSet.union(baseTypes, ChunkRenderTypeSet.of(RenderType.cutoutMipped(), RenderType.solid()));
        }

        return baseTypes;
    }
}
