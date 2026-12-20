package net.silentchaos512.loginar.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.client.model.LoginarModel;
import net.silentchaos512.loginar.entity.Loginar;

public class LoginarRenderer<T extends Mob & Loginar> extends MobRenderer<T, LoginarModel<T>> {
    private static final ResourceLocation TEXTURE = LoginarMod.getId("textures/entity/loginar.png");

    public LoginarRenderer(EntityRendererProvider.Context context) {
        super(context, new LoginarModel<>(context.bakeLayer(LoginarModel.LAYER_LOCATION)), 0.5f);
        this.addLayer(new LoginarAntennaeLayer<>(this));
        this.addLayer(new LoginarArmorLayer<>(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }

    /**
     * The shape entities stand on when walking on fluids is only half a block high, so most of the tentacles would be
     * hidden. This moves the model up to the surface of the fluid.
     */
    @Override
    public Vec3 getRenderOffset(T entity, float partialTicks) {
        Vec3 offset = super.getRenderOffset(entity, partialTicks);
        BlockPos pos = entity.blockPosition();
        FluidState fluid = entity.level().getFluidState(pos);
        if (!fluid.isEmpty() && entity.canStandOnFluid(fluid) && entity.level().getFluidState(pos.above()).isEmpty()) {
            double depth = pos.getY() + fluid.getHeight(entity.level(), pos) - Mth.lerp(partialTicks, entity.yOld, entity.getY());
            if (depth > 0 && depth < 0.5) {
                return offset.add(0, depth, 0);
            }
        }
        return offset;
    }
}
