package net.silentchaos512.loginar.event;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.silentchaos512.loginar.entity.FriendlyLoginar;
import net.silentchaos512.loginar.entity.WildLoginar;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsEntityTypes;
import net.silentchaos512.loginar.setup.LsItems;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public final class LsCommonModEvents {
    private LsCommonModEvents() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(LsBlocks.FIRE_FLOWER.getId(), LsBlocks.POTTED_FIRE_FLOWER);
            // Allows dye to be washed off
            LsItems.LOGINAR_BODY_ARMOR.values().forEach(item -> CauldronInteraction.WATER.map().put(item.get(), CauldronInteraction.DYED_ITEM));
        });
    }

    @SubscribeEvent
    public static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                LsEntityTypes.LOGINAR.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WildLoginar::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(LsEntityTypes.LOGINAR.get(), WildLoginar.createAttributes());
        event.put(LsEntityTypes.FRIENDLY_LOGINAR.get(), FriendlyLoginar.createAttributes());
    }
}
