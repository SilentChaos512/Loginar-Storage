package net.silentchaos512.loginar.entity.ai.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.silentchaos512.loginar.entity.FriendlyLoginar;

import java.util.EnumSet;

/**
 * Friendly loginars stop and look at their owner while holding up an urn for them, or while the owner is looking through
 * their urns. Does not use the move flag, because sitting holds it, and sitting loginars should look too.
 */
public class LoginarPresentUrnGoal extends Goal {
    private final FriendlyLoginar loginar;

    public LoginarPresentUrnGoal(FriendlyLoginar loginar) {
        this.loginar = loginar;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.loginar.isAttendingToOwner();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.loginar.getNavigation().stop();
        LivingEntity owner = this.loginar.getOwner();
        if (owner != null) {
            this.loginar.getLookControl().setLookAt(owner, 10.0F, this.loginar.getMaxHeadXRot());
        }
    }
}
