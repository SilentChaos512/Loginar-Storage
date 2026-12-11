package net.silentchaos512.loginar.event;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.silentchaos512.loginar.client.KeyTracker;

// Menu screens and entity renderers are registered in LsClientRegistries
@EventBusSubscriber(value = Dist.CLIENT)
public final class LsClientModEvents {
    private LsClientModEvents() {}

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KeyTracker.OPEN_BACKPACK);
        event.register(KeyTracker.SWAP_URN_ITEMS);
    }
}
