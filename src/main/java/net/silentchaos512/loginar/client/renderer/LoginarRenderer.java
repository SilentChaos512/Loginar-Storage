package net.silentchaos512.loginar.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.client.model.LoginarModel;
import net.silentchaos512.loginar.client.renderer.layers.LoginarArmorLayer;
import net.silentchaos512.loginar.client.renderer.state.LoginarRenderState;
import net.silentchaos512.loginar.entity.Loginar;
import net.silentchaos512.loginar.entity.LoginarAntennaLight;

public class LoginarRenderer<T extends Mob & Loginar> extends MobRenderer<T, LoginarRenderState, LoginarModel<LoginarRenderState>> {
    private static final Identifier TEXTURE = LoginarMod.getId("textures/entity/loginar.png");

    public LoginarRenderer(EntityRendererProvider.Context context) {
        super(context, new LoginarModel<>(context.bakeLayer(LoginarModel.LAYER_LOCATION)), 0.5f);
        this.addLayer(new LoginarAntennaeLayer<>(this));
        this.addLayer(new LoginarArmorLayer(this, context.getModelSet(), context.getEquipmentRenderer()));
    }

    @Override
    public LoginarRenderState createRenderState() {
        return new LoginarRenderState();
    }

    @Override
    public void extractRenderState(T entity, LoginarRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        LoginarAntennaLight light = entity.getAntennaLight();
        state.antennaColor = light.getColor(partialTicks);
        state.antennaPulse = light.getPulse(partialTicks);
        state.antennaPulseStyle = light.getPulseStyle();
        state.bodyArmorItem = entity.getBodyArmorItem().copy();
        state.bootsItem = entity.getItemBySlot(EquipmentSlot.FEET).copy();
    }

    @Override
    public Identifier getTextureLocation(LoginarRenderState state) {
        return TEXTURE;
    }
}
