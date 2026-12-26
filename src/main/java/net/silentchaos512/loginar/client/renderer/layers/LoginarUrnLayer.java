package net.silentchaos512.loginar.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.silentchaos512.loginar.client.model.LoginarModel;
import net.silentchaos512.loginar.client.renderer.state.LoginarRenderState;

/**
 * Draws one of the urns carried by a friendly loginar, balanced on top of its head.
 */
public class LoginarUrnLayer extends RenderLayer<LoginarRenderState, LoginarModel<LoginarRenderState>> {
    public static final float SCALE = 0.6f;
    /** Pixels toward the back of the head, which leaves room for the antennae. */
    private static final float BACK_OFFSET = 2f;
    /** Pixels the urn is raised while holding it up for the owner. */
    private static final float PRESENT_RISE = 2f;
    /** Degrees the urn tips forward while holding it up for the owner. */
    private static final float PRESENT_TILT = 25f;

    public LoginarUrnLayer(RenderLayerParent<LoginarRenderState, LoginarModel<LoginarRenderState>> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, LoginarRenderState state, float yRot, float xRot) {
        if (state.urn.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateToHeadTop(poseStack);
        float present = Mth.smoothstep(state.presentAmount);
        poseStack.translate(0f, -PRESENT_RISE / 16f * present, BACK_OFFSET / 16f);
        poseStack.rotateDegrees(Axis.XP, PRESENT_TILT * present);
        // Entity models are upside down, so turn the urn over
        poseStack.scale(-SCALE, -SCALE, SCALE);
        // Item models are centered, so raise it to stand on its base
        poseStack.translate(0f, 0.5f, 0f);
        state.urn.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
