package net.smeh8.eighttech.rendering;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.smeh8.eighttech.utils.MatrixUtils;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class BlockHighlightRenderer {
    private static float rColor;
    private static float gColor;
    private static float bColor;

    public static void renderBlockHighlightGrid(PoseStack poseStack, Camera camera, BlockHitResult target, MultiBufferSource multiBufferSource, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null) return;

        ItemStack heldItem = player.getMainHandItem();
        if (heldItem.isEmpty()) return;

        BlockPos blockPos = target.getBlockPos();
        BlockState blockState = level.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (!(block instanceof IGridHighlightable)) return;
        if (!((IGridHighlightable) block).shouldRenderGrid(player, blockPos, blockState, heldItem)) return;

        Vec3 cameraPos = camera.getPosition();

        drawGridOverlay(poseStack, cameraPos, multiBufferSource, target);
    }

    public static void drawGridOverlay(PoseStack poseStack, Vec3 cameraPos, MultiBufferSource multiBufferSource, BlockHitResult target) {
        //this makes sure the lighting of the sky doesn't fuck up the colors I'm guessing
        //rColor = gColor = 0.2F + (float) Math.sin(((float) System.currentTimeMillis() % 2513.2742F / 800.0F)) / 2.0F;
        rColor = gColor = bColor = 1.0F;

        BlockPos blockPos = target.getBlockPos();
        float minX = blockPos.getX();
        float maxX = (blockPos.getX() + 1);
        float minY = blockPos.getY();
        float maxY = (blockPos.getY() + 1);
        //I'll have to ask the gtceu devs why this is a 1.01f instead of a 1.0f
        float maxZ = blockPos.getZ() + 1.01F;

        Vector3f topRight = new Vector3f(maxX, maxY, maxZ);
        Vector3f bottomRight = new Vector3f(maxX, minY, maxZ);
        Vector3f bottomLeft = new Vector3f(minX, minY, maxZ);
        Vector3f topLeft = new Vector3f(minX, maxY, maxZ);

        Vector3f shiftX = new Vector3f(0.25F, 0.0F, 0.0F);
        Vector3f shiftY = new Vector3f(0.0F, 0.25F, 0.0F);

        Vector3f blockCenter = blockPos.getCenter().toVector3f();

        topRight.sub((Vector3fc)blockCenter);
        bottomRight.sub((Vector3fc)blockCenter);
        bottomLeft.sub((Vector3fc)blockCenter);
        topLeft.sub((Vector3fc)blockCenter);

        Direction front = target.getDirection();
        Quaternionf quaternionf = MatrixUtils.getRotation(Direction.SOUTH, front);

        topRight.rotate((Quaternionfc)quaternionf);
        bottomRight.rotate((Quaternionfc)quaternionf);
        bottomLeft.rotate((Quaternionfc)quaternionf);
        topLeft.rotate((Quaternionfc)quaternionf);
        shiftX.rotate((Quaternionfc)quaternionf);
        shiftY.rotate((Quaternionfc)quaternionf);

        topRight.add((Vector3fc)blockCenter);
        bottomRight.add((Vector3fc)blockCenter);
        bottomLeft.add((Vector3fc)blockCenter);
        topLeft.add((Vector3fc)blockCenter);

        poseStack.pushPose();
        poseStack.translate(-cameraPos.x(), -cameraPos.y(), -cameraPos.z());

        VertexConsumer buffer = multiBufferSource.getBuffer(RenderType.lines());
        RenderSystem.lineWidth(3.0f);

        PoseStack.Pose pose = poseStack.last();

        drawLine(pose, buffer, (Vector3fc)(new Vector3f(topRight)).sub(shiftX), (Vector3fc)(new Vector3f(bottomRight)).sub(shiftX));
        drawLine(pose, buffer, (Vector3fc)(new Vector3f(bottomLeft)).add(shiftX), (Vector3fc)(new Vector3f(topLeft)).add(shiftX));
        drawLine(pose, buffer, (Vector3fc)(new Vector3f(topLeft)).sub(shiftY), (Vector3fc)(new Vector3f(topRight)).sub(shiftY));
        drawLine(pose, buffer, (Vector3fc)(new Vector3f(bottomLeft)).add(shiftY), (Vector3fc)(new Vector3f(bottomRight)).add(shiftY));

        RenderSystem.lineWidth(1.0f);
        poseStack.popPose();
    }

    //I'm hoping these work, they make sense to me, I just stared at gtceu modern's bytecode for a while to get this
    public static void drawLine(PoseStack.Pose pose, VertexConsumer buffer, Vector3fc from, Vector3fc to) {
        Vector3f normal = from.sub(to, new Vector3f());

        buffer.vertex(pose.pose(), from.x(), from.y(), from.z())
                .color(rColor, gColor, bColor, 1.0f)
                .normal(pose.normal(), normal.x(), normal.y(), normal.z())
                .endVertex();
        buffer.vertex(pose.pose(), to.x(), to.y(), to.z())
                .color(rColor, gColor, bColor, 1.0f)
                .normal(pose.normal(), normal.x(), normal.y(), normal.z())
                .endVertex();
    }
}
