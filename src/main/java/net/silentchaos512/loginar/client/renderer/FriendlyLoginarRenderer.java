package net.silentchaos512.loginar.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.silentchaos512.loginar.client.renderer.layers.LoginarUrnLayer;
import net.silentchaos512.loginar.client.renderer.state.LoginarRenderState;
import net.silentchaos512.loginar.entity.FriendlyLoginar;

public class FriendlyLoginarRenderer extends LoginarRenderer<FriendlyLoginar> {
    private final ItemModelResolver itemModelResolver;

    public FriendlyLoginarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.addLayer(new LoginarUrnLayer(this));
    }

    @Override
    public void extractRenderState(FriendlyLoginar entity, LoginarRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.walkingOnWater = entity.isWalkingOnWater();
        state.personality = entity.getPersonality();
        state.presentAmount = entity.getAnimationTracker().getPresentAmount(partialTicks);
        this.itemModelResolver.updateForLiving(state.urn, entity.getVisibleUrn(), ItemDisplayContext.NONE, entity);
        if (!state.urn.isEmpty() && state.nameTagAttachment != null) {
            // Keep the name above the urn
            state.nameTagAttachment = state.nameTagAttachment.add(0, LoginarUrnLayer.SCALE, 0);
        }
    }

    @Override
    protected AABB getBoundingBoxForCulling(FriendlyLoginar entity, float partialTicks) {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
        // The urn sticks out above the loginar
        return entity.getVisibleUrn().isEmpty() ? box : box.expandTowards(0, LoginarUrnLayer.SCALE, 0);
    }
}
