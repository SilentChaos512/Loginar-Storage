package net.silentchaos512.loginar.data.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import net.silentchaos512.loginar.setup.LsEnchantments;

import java.util.concurrent.CompletableFuture;

public class ModEnchantmentTagsProvider extends EnchantmentTagsProvider {
    public ModEnchantmentTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        // Makes the enchantment available from enchanting tables, librarians, and random loot
        tag(EnchantmentTags.NON_TREASURE).add(LsEnchantments.WATER_WALKING);
    }
}
