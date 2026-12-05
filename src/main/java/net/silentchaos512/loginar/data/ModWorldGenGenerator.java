package net.silentchaos512.loginar.data;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.*;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.data.event.DatapackRegistryGatherer;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.level.placement.LoginarChunkFilter;
import net.silentchaos512.loginar.setup.LsBlocks;

import java.util.List;

public final class ModWorldGenGenerator {
    private ModWorldGenGenerator() {}

    public static DatapackRegistryGatherer gather(DatapackRegistryGatherer gatherer) {
        return gatherer
                .add(Registries.FEATURE, ctx -> {
                    ctx.register(featureKey("fire_flower"), fireFlower());
                })
                .add(Registries.PLACED_FEATURE, ctx -> {
                    placedFireFlower(ctx);
                })
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ctx -> {
                    ctx.register(
                            biomeModifierKey("overworld"),
                            new BiomeModifiers.AddFeaturesBiomeModifier(
                                    ctx.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_OVERWORLD),
                                    HolderSet.direct(ctx.lookup(Registries.PLACED_FEATURE).getOrThrow(placedKey("fire_flower"))),
                                    GenerationStep.Decoration.VEGETAL_DECORATION
                            )
                    );
                });
    }

    private static ResourceKey<Feature> featureKey(String path) {
        return ResourceKey.create(Registries.FEATURE, LoginarMod.getId(path));
    }

    private static ResourceKey<PlacedFeature> placedKey(String path) {
        return ResourceKey.create(Registries.PLACED_FEATURE, LoginarMod.getId(path));
    }

    protected static ResourceKey<BiomeModifier> biomeModifierKey(String path) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, LoginarMod.getId(path));
    }

    private static Feature fireFlower() {
        return new SimpleBlockFeature(BlockStateProvider.of(LsBlocks.FIRE_FLOWER.get()));
    }

    private static void placedFireFlower(BootstrapContext<PlacedFeature> ctx) {
        ResourceKey<Feature> key = featureKey("fire_flower");
        // The intention is to only spawn flowers in loginar chunks, but they seem to spawn in other chunks too
        PlacedFeature placed = new PlacedFeature(
                ctx.lookup(Registries.FEATURE).getOrThrow(key),
                List.of(
                        LoginarChunkFilter.INSTANCE,
                        RarityFilter.onAverageOnceEvery(4),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING),
                        BiomeFilter.biome(),
                        CountPlacement.of(4),
                        OffsetPlacement.ofTriangle(7, 3),
                        BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
                )
        );
        ctx.register(placedKey("fire_flower"), placed);
    }
}
