package net.silentchaos512.loginar.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface Loginar {
    /** Just above the surface of a fluid source block, so a loginar standing on the fluid is not considered to be in it. */
    VoxelShape FLUID_SURFACE_SHAPE = Block.column(16.0, 0.0, 15.0);

    /**
     * @return The current state, as synced from the server
     */
    LoginarAntennaState getAntennaState();

    /**
     * @return The client-side tracker that fades the antenna lights between colors
     */
    LoginarAntennaLight getAntennaLight();

    /**
     * @return The client-side timers and smoothed values for animations
     */
    LoginarAnimationTracker getAnimationTracker();

    /**
     * Same as the private method in Entity. Works on both sides.
     */
    static boolean isInRain(Entity entity) {
        BlockPos pos = entity.blockPosition();
        return entity.level().isRainingAt(pos) || entity.level().isRainingAt(BlockPos.containing(pos.getX(), entity.getBoundingBox().maxY, pos.getZ()));
    }
}
