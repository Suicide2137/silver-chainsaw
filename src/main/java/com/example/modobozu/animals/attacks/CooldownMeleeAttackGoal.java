package com.example.modobozu.animals.attacks;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class CooldownMeleeAttackGoal extends Goal {

    private final PathfinderMob mob;
    private final double speedModifier;
    private final int cooldownTicks;

    private int attackCooldown = 0;
    private int pathRecalcCooldown = 0;

    public CooldownMeleeAttackGoal(PathfinderMob mob, double speedModifier, int cooldownTicks) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.cooldownTicks = cooldownTicks;
        // Claim both MOVE and LOOK flags so this goal has full control.
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) return;

        // Face the target.
        this.mob.getLookControl().setLookAt(target, 30.0f, 30.0f);

        // Repath toward the target every few ticks.
        this.pathRecalcCooldown = Math.max(this.pathRecalcCooldown - 1, 0);
        if (this.pathRecalcCooldown <= 0) {
            this.pathRecalcCooldown = 4 + this.mob.getRandom().nextInt(7);
            this.mob.getNavigation().moveTo(target, this.speedModifier);
        }

        // Tick our own attack cooldown.
        this.attackCooldown = Math.max(this.attackCooldown - 1, 0);

        // Attack if in reach and off cooldown.
        double distSqr = this.mob.distanceToSqr(target);
        // Fixed short reach — same ballpark as Iron Golem's effective melee.
        // We deliberately do NOT scale with the boss's huge hitbox.
        double reach = 3.5;
        double reachSqr = reach * reach;

        if (distSqr <= reachSqr && this.attackCooldown <= 0) {
            this.attackCooldown = this.cooldownTicks;
            this.mob.doHurtTarget(target);
        }
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.attackCooldown = 0;
        this.pathRecalcCooldown = 0;
    }
}