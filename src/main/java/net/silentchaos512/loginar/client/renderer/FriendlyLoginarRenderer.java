package net.silentchaos512.loginar.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.silentchaos512.loginar.client.renderer.state.LoginarRenderState;
import net.silentchaos512.loginar.entity.FriendlyLoginar;

public class FriendlyLoginarRenderer extends LoginarRenderer<FriendlyLoginar> {
    public FriendlyLoginarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void extractRenderState(FriendlyLoginar entity, LoginarRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.sitAmount = entity.getSitAmount(partialTicks);
        state.personality = entity.getPersonality();
    }
}
