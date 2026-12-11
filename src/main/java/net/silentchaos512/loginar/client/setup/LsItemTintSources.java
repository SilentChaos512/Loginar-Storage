package net.silentchaos512.loginar.client.setup;

import net.silentchaos512.loginar.block.urn.UrnHelper;
import net.silentchaos512.loginar.client.color.item.NextPotionInPouch;
import net.silentchaos512.loginar.client.color.item.UrnClayColor;
import net.silentchaos512.loginar.client.color.item.UrnGemColor;

/**
 * Default tint source instances for item model datagen. The tint source types are registered in
 * {@link LsClientRegistries}.
 */
public final class LsItemTintSources {
    private LsItemTintSources() {}

    public static UrnClayColor urnClayColor() {
        return new UrnClayColor(UrnHelper.DEFAULT_CLAY_COLOR);
    }

    public static UrnGemColor urnGemColor() {
        return new UrnGemColor(UrnHelper.DEFAULT_GEM_COLOR);
    }

    public static NextPotionInPouch nextPotionInPouch() {
        return new NextPotionInPouch();
    }
}
