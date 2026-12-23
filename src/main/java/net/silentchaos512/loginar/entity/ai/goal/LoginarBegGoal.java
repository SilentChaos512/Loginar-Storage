package net.silentchaos512.loginar.entity.ai.goal;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.silentchaos512.loginar.entity.FriendlyLoginar;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Friendly loginars watch a nearby player holding loginar food, and beg for it. Works like the wolf's begging, but
 * keeps begging for as long as the food is held, and only while the loginar has a use for it (see
 * {@link FriendlyLoginar#wantsFood()}).
 */
public class LoginarBegGoal extends Goal {
    private final FriendlyLoginar loginar;
    private final double range;
    @Nullable private Player player;

    public LoginarBegGoal(FriendlyLoginar loginar, double range) {
        this.loginar = loginar;
        this.range = range;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        this.player = this.loginar.level().getNearestPlayer(this.loginar, this.range);
        return this.player != null && this.loginar.wantsFood() && isHoldingFood(this.player);
    }

    @Override
    public boolean canContinueToUse() {
        return this.player != null
                && this.player.isAlive()
                && !this.player.isSpectator()
                && this.loginar.distanceToSqr(this.player) <= this.range * this.range
                && this.loginar.wantsFood()
                && isHoldingFood(this.player);
    }

    private boolean isHoldingFood(Player player) {
        return this.loginar.isFood(player.getMainHandItem()) || this.loginar.isFood(player.getOffhandItem());
    }

    @Override
    public void start() {
        this.loginar.setBegging(true);
    }

    @Override
    public void stop() {
        this.loginar.setBegging(false);
        this.player = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.player != null) {
            this.loginar.getLookControl().setLookAt(this.player.getX(), this.player.getEyeY(), this.player.getZ(), 10.0F, this.loginar.getMaxHeadXRot());
        }
    }
}
