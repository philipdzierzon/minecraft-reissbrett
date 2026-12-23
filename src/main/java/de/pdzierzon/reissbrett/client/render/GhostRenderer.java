package de.pdzierzon.reissbrett.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.client.ClientConfig;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Draws the ghost blocks. Which blocks to draw is decided by {@link GhostScene}. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID, value = Dist.CLIENT)
final class GhostRenderer {
    /**
     * How far each visible side is moved inwards, so that it does not flicker where it touches a real block. A free-standing
     * ghost block has 0.998 times the size of a block.
     */
    private static final float INSET = 0.001F;

    private GhostRenderer() {
    }

    /** The tripwire layer directly follows the translucent blocks. NeoForge recommends it for custom translucency. */
    @SubscribeEvent
    static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) {
            return;
        }
        Collection<GhostScene> scenes = GhostScenes.all();
        ClientLevel level = Minecraft.getInstance().level;
        if (scenes.isEmpty() || level == null) {
            return;
        }

        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderType renderType = RenderType.translucent();
        VertexConsumer buffer = buffers.getBuffer(renderType);
        PoseStack poseStack = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        int alpha = FastColor.as8BitChannel(ClientConfig.GHOST_ALPHA.get().floatValue());

        poseStack.pushPose();
        for (GhostScene scene : scenes) {
            for (GhostBlock block : scene.blocks()) {
                VertexConsumer tinted =
                        new TintingVertexConsumer(buffer, FastColor.ARGB32.color(alpha, block.color()));
                draw(block, level, camera, poseStack, tinted);
            }
        }
        poseStack.popPose();
        // Sorts the faces of all scenes together from back to front, because the render type asks for it.
        buffers.endBatch(renderType);
    }

    private static void draw(
            GhostBlock block, ClientLevel level, Vec3 camera, PoseStack poseStack, VertexConsumer buffer) {
        BlockPos pos = block.pos();
        Vec3 modelOffset = block.state().getOffset(level, pos);
        poseStack.pushPose();
        poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
        float x = inset(block, Direction.WEST);
        float y = inset(block, Direction.DOWN);
        float z = inset(block, Direction.NORTH);
        poseStack.translate(x, y, z);
        poseStack.scale(
                1 - x - inset(block, Direction.EAST),
                1 - y - inset(block, Direction.UP),
                1 - z - inset(block, Direction.SOUTH));
        poseStack.translate(modelOffset.x, modelOffset.y, modelOffset.z);

        for (Direction face : block.visibleFaces()) {
            drawQuads(block, face, level, poseStack.last(), buffer);
        }
        drawQuads(block, null, level, poseStack.last(), buffer);
        poseStack.popPose();
    }

    /** No inset at covered sides, because the background would sparkle through the gap between the ghost blocks. */
    private static float inset(GhostBlock block, Direction side) {
        return block.visibleFaces().contains(side) ? INSET : 0;
    }

    /** @param face the side of the block, or null for the parts of the model that do not lie on a side */
    private static void drawQuads(
            GhostBlock block, @Nullable Direction face, ClientLevel level, PoseStack.Pose pose, VertexConsumer buffer) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getBlockRenderer().getBlockModel(block.state());
        // The same seed as for the real block, so that both use the same variant of the model.
        RandomSource random = RandomSource.create(block.state().getSeed(block.pos()));
        // Without a render type the model returns the quads of all its layers.
        List<BakedQuad> quads = model.getQuads(block.state(), face, random, ModelData.EMPTY, null);
        for (BakedQuad quad : quads) {
            int color = quad.isTinted()
                    ? minecraft.getBlockColors().getColor(block.state(), level, block.pos(), quad.getTintIndex())
                    : -1;
            float shade = level.getShade(quad.getDirection(), quad.isShade());
            buffer.putBulkData(
                    pose,
                    quad,
                    new float[] {shade, shade, shade, shade},
                    FastColor.ARGB32.red(color) / 255F,
                    FastColor.ARGB32.green(color) / 255F,
                    FastColor.ARGB32.blue(color) / 255F,
                    1,
                    new int[] {
                            LightTexture.FULL_BRIGHT,
                            LightTexture.FULL_BRIGHT,
                            LightTexture.FULL_BRIGHT,
                            LightTexture.FULL_BRIGHT},
                    OverlayTexture.NO_OVERLAY,
                    true);
        }
    }
}
