package net.silentchaos512.loginar.entity.ai.goal;

import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.level.pathfinder.PathType;
import net.silentchaos512.loginar.entity.FriendlyLoginar;

public class LoginarFollowOwnerGoal extends FollowOwnerGoal {
    private final FriendlyLoginar tamable;

    public LoginarFollowOwnerGoal(FriendlyLoginar pTamable, double pSpeedModifier, float pStartDistance, float pStopDistance) {
        super(pTamable, pSpeedModifier, pStartDistance, pStopDistance);
        this.tamable = pTamable;
    }

    @Override
    public boolean canUse() {
        return !this.tamable.isAttendingToOwner() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !this.tamable.isAttendingToOwner() && super.canContinueToUse();
    }

    @Override
    public void start() {
        super.start();
        // Prevent loginars from going into water
        this.tamable.setPathfindingMalus(PathType.WATER, -Float.MAX_VALUE);
    }

    @Override
    public void stop() {
        super.stop();
        // The superclass restores the value it saw in start(), which would be wrong if boots that allow walking on water
        // were removed in the meantime
        this.tamable.setPathfindingMalus(PathType.WATER, FriendlyLoginar.WATER_PATHFINDING_MALUS);
    }
}
