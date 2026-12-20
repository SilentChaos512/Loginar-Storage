package net.silentchaos512.loginar;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.silentchaos512.loginar.client.setup.LsClientRegistries;
import net.silentchaos512.loginar.compat.SgearCompat;

@Mod(value = LoginarMod.MOD_ID, dist = Dist.CLIENT)
public final class LoginarModClient {
    public LoginarModClient(IEventBus modEventBus) {
        LsClientRegistries.register(modEventBus);
        SgearCompat.initClient(modEventBus);
    }
}
