package net.silentchaos512.loginar.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.silentchaos512.loginar.entity.LoginarAntennaLight;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.client.model.LoginarModel;
import net.silentchaos512.loginar.entity.Loginar;
import net.silentchaos512.loginar.entity.LoginarAntennaState;

// The glowy ball portion on the end of the loginar entity model's antennae
public class LoginarAntennaeLayer<T extends LivingEntity & Loginar> extends EyesLayer<T, LoginarModel<T>> {
    private static final RenderType LOGINAR_ANTENNAE = GlowRenderType.create(LoginarMod.getId("textures/entity/loginar_antennae.png"));

    public LoginarAntennaeLayer(RenderLayerParent<T, LoginarModel<T>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return LOGINAR_ANTENNAE;
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource multiBufferSource, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        VertexConsumer vertexconsumer = multiBufferSource.getBuffer(this.renderType());
        LoginarAntennaLight light = entity.getAntennaLight();
        int eyeColor = light.getColor(partialTicks);
        float pulse = light.getPulse(partialTicks);
        if (pulse > 0f) {
            LoginarAntennaState.Pulse style = light.getPulseStyle();
            float wave = 0.5f + 0.5f * Mth.sin(ageInTicks * style.speed);
            float pulseBrightness = Mth.lerp(wave, style.minBrightness, 1f);
            // Fade the pulse in and out along with the color
            eyeColor = scaleRGB(eyeColor, Mth.lerp(pulse, 1f, pulseBrightness));
        }
        this.getParentModel().renderToBuffer(
                stack,
                vertexconsumer,
                15728640,
                OverlayTexture.NO_OVERLAY,
                eyeColor
        );
    }

    private static int scaleRGB(int color, float scale) {
        return FastColor.ARGB32.color(
                FastColor.ARGB32.alpha(color),
                Mth.clamp((int) (FastColor.ARGB32.red(color) * scale), 0, 255),
                Mth.clamp((int) (FastColor.ARGB32.green(color) * scale), 0, 255),
                Mth.clamp((int) (FastColor.ARGB32.blue(color) * scale), 0, 255)
        );
    }

    /**
     * Same as {@link RenderType#eyes}, but with translucent blending. The vanilla type adds its color to what is already
     * there, and the antenna tips are white underneath, so in any light the color would wash out to white.
     */
    private static final class GlowRenderType extends RenderStateShard {
        private GlowRenderType(String name, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
        }

        private static RenderType create(ResourceLocation texture) {
            return RenderType.create(
                    LoginarMod.MOD_ID + ":antennae_glow",
                    DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS,
                    1536,
                    false,
                    true,
                    RenderType.CompositeState.builder()
                            .setShaderState(RENDERTYPE_EYES_SHADER)
                            .setTextureState(new TextureStateShard(texture, false, false))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setWriteMaskState(COLOR_WRITE)
                            .createCompositeState(false)
            );
        }
    }
}
