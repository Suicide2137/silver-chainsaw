package com.example.modobozu.animals.attacks;

import com.example.modobozu.animals.BossCowEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class SpinAttack implements BossAttack {

    private static final int WINDUP_TICKS = 20;
    private static final int SPIN_TICKS   = 40;
    private static final int DURATION     = WINDUP_TICKS + SPIN_TICKS;
    private static final int COOLDOWN     = 60;   // was 140 — much shorter gap

    private static final int HIT_INTERVAL = 8;     // 5 hits per spin
    private static final float DAMAGE     = 14.0f; // ~4 HP per hit vs netherite
    private static final double RADIUS    = 5.0;
    private static final double KNOCKBACK = 0.4;   // small — doesn't eject, just nudges

    @Override public int getDurationTicks() { return DURATION; }
    @Override public int getCooldownTicks() { return COOLDOWN; }

    @Override
    public int getTypeId() { return 1; }

    @Override
    public void start(BossCowEntity boss) {
        boss.level().playSound(null, boss.blockPosition(),
                SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0f, 0.5f);
    }

    @Override
    public void tick(BossCowEntity boss, int tickInAttack) {
        boss.getNavigation().stop();

        if (tickInAttack <= WINDUP_TICKS) return;

        int spinTick = tickInAttack - WINDUP_TICKS;

        boss.setYRot(boss.getYRot() + 45f);
        boss.yBodyRot = boss.getYRot();
        boss.yHeadRot = boss.getYRot();

        // Particles under the hammer head
        float yawRad = (float) Math.toRadians(boss.getYRot());
        double sideAngle = yawRad + Math.PI / 2;
        double reach = 3.0;
        double hammerX = boss.getX() - Math.sin(sideAngle) * reach;
        double hammerZ = boss.getZ() + Math.cos(sideAngle) * reach;

        if (boss.level() instanceof ServerLevel sl && spinTick % 2 == 0) {
            sl.sendParticles(ParticleTypes.CLOUD,
                    hammerX, boss.getY() + 0.1, hammerZ,
                    2, 0.15, 0.05, 0.15, 0.0);
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK,
                    hammerX, boss.getY() + 0.4, hammerZ,
                    1, 0.0, 0.0, 0.0, 0.0);
        }

        if (spinTick % HIT_INTERVAL != 0) return;

        for (Player player : boss.level().getEntitiesOfClass(
                Player.class, boss.getBoundingBox().inflate(RADIUS))) {

            if (player.isBlocking()) {
                player.disableShield();
            }

            player.hurt(boss.damageSources().mobAttack(boss), DAMAGE);

            // Small push — enough to feel it, not enough to escape the AoE.
            Vec3 knockDir = player.position().subtract(boss.position()).normalize();
            player.push(knockDir.x * KNOCKBACK, 0.1, knockDir.z * KNOCKBACK);
            player.hurtMarked = true;
        }
    }

    @Override
    public void end(BossCowEntity boss) { }
}