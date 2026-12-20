package net.silentchaos512.loginar.compat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.silentchaos512.lib.util.Color;

import java.util.Optional;

/**
 * Entry point for everything that uses Silent Gear, which is optional. Classes that refer to Silent Gear must only be
 * reached through here, after checking {@link #isLoaded()}.
 */
public final class SgearCompat {
    private static Boolean modLoaded = null;

    private SgearCompat() {}

    public static boolean isLoaded() {
        if (modLoaded == null) {
            modLoaded = ModList.get().isLoaded("silentgear");
        }
        return modLoaded;
    }

    public static void init(IEventBus modEventBus) {
        if (isLoaded()) {
            SgearLoginarArmor.register(modEventBus);
            if (FMLEnvironment.dist == Dist.CLIENT) {
                SgearCompatClient.register(modEventBus);
            }
        }
    }

    /**
     * Silent Gear items are not destroyed when they run out of durability. They stay equipped, but should not work
     * until they are repaired.
     *
     * @return True if the stack is a broken Silent Gear item
     */
    public static boolean isBrokenGear(ItemStack stack) {
        return isLoaded() && SgearCompatProxy.isBrokenGear(stack);
    }

    public static Optional<Color> getMainPartColor(ItemStack stack) {
        if (isLoaded()) {
            return SgearCompatProxy.getMainPartColor(stack);
        }
        return Optional.empty();
    }
}
