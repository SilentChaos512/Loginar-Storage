package net.silentchaos512.loginar.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.client.model.LoginarModel;
import net.silentchaos512.loginar.client.renderer.state.LoginarRenderState;
import net.silentchaos512.loginar.entity.Loginar;
import net.silentchaos512.loginar.entity.LoginarAntennaState;

// The glowy ball portion on the end of the loginar entity model's antennae
public class LoginarAntennaeLayer<T extends LivingEntity & Loginar, S extends LoginarRenderState> extends EyesLayer<S, LoginarModel<S>> {
    private static final RenderType LOGINAR_ANTENNAE = RenderTypes.eyes(LoginarMod.getId("textures/entity/loginar_antennae.png"));

    public LoginarAntennaeLayer(RenderLayerParent<S, LoginarModel<S>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return LOGINAR_ANTENNAE;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight, S state, float p_433542_, float p_435619_) {
        int eyeColor = state.antennaColor;
        if (state.antennaPulse > 0f) {
            LoginarAntennaState.Pulse pulse = state.antennaPulseStyle;
            float wave = 0.5f + 0.5f * Mth.sin(state.ageInTicks * pulse.speed);
            float pulseBrightness = Mth.lerp(wave, pulse.minBrightness, 1f);
            // Fade the pulse in and out along with the color
            eyeColor = ARGB.scaleRGB(eyeColor, Mth.lerp(state.antennaPulse, 1f, pulseBrightness));
        }
        nodeCollector.order(1)
                .submitModel(
                        this.getParentModel(), state, poseStack, this.renderType(), packedLight, OverlayTexture.NO_OVERLAY, eyeColor, null, state.outlineColor
                );
    }
}
