package net.silentchaos512.loginar.data;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.silentchaos512.loginar.data.client.*;
import net.silentchaos512.loginar.data.tag.ModBlockTagsProvider;
import net.silentchaos512.loginar.data.tag.ModEnchantmentTagsProvider;
import net.silentchaos512.loginar.data.tag.ModItemTagsProvider;

@EventBusSubscriber
public final class DataGenerators {
    private DataGenerators() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(output -> new ModBlockTagsProvider(output, event.registries()));
        event.addProvider(output -> new ModItemTagsProvider(output, event.registries()));
        event.addProvider(output -> new ModEnchantmentTagsProvider(output, event.registries()));

        event.addProvider(ModLanguageProvider::new);
        event.addProvider(ModModelProvider::new);
        event.addProvider(ModSoundDefinitionsProvider::new);
        event.addProvider(ModEquipmentAssetProvider::new);
    }

    // Recipes, loot tables, advancements, and worldgen are datapack registries as of 26.3, so they are generated as
    // registry entries rather than standalone data providers.
    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.recipe(ModRecipeProvider::new);
        event.lootTable(ModLootTableProvider.BLOCKS, ModLootTableProvider.CHESTS, ModLootTableProvider.ENTITIES);
        event.advancement(ModAdvancementProvider::new);
        ModEnchantmentGenerator.gather(event);
        ModWorldGenGenerator.gather(event);
    }
}
