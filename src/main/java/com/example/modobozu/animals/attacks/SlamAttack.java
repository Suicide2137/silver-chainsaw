package com.example.modobozu.animals.attacks;

import com.example.modobozu.animals.BossCowEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SlamAttack implements BossAttack {

    private static final int RAISE_TICKS   = 20;
    private static final int SLAM_TICKS    = 5;
    private static final int RECOVER_TICKS = 20;
    private static final int DURATION      = RAISE_TICKS + SLAM_TICKS + RECOVER_TICKS;
    private static final int COOLDOWN      = 50;   // was 120

    private static final float DAMAGE      = 26.0f; // big hit
    private static final double RADIUS     = 6.0;
    private static final double KNOCKBACK  = 1.4;
    private static final double KNOCK_UP   = 0.4;   // was 0.6 — less cliff launch

    private boolean hasSlammed = false;

    @Override public int getDurationTicks() { return DURATION; }
    @Override public int getCooldownTicks() { return COOLDOWN; }
    @Override public int getTypeId() { return 2; }

    @Override
    public void start(BossCowEntity boss) {
        boss.level().playSound(null, boss.blockPosition(),
                SoundEvents.RAVAGER_AMBIENT, SoundSource.HOSTILE, 2.0f, 0.6f);
        hasSlammed = false;
    }

    @Override
    public void tick(BossCowEntity boss, int tickInAttack) {
        boss.getNavigation().stop();

        if (boss.getTarget() != null) {
            Vec3 to = boss.getTarget().position().subtract(boss.position());
            float yaw = (float) (Math.atan2(to.z, to.x) * 180.0 / Math.PI) - 90f;
            boss.setYRot(yaw);
            boss.yBodyRot = yaw;
            boss.yHeadRot = yaw;
        }

        int slamMoment = RAISE_TICKS;
        if (!hasSlammed && tickInAttack >= slamMoment) {
            hasSlammed = true;
            doImpact(boss);
        }
    }

    private void doImpact(BossCowEntity boss) {
        if (!(boss.level() instanceof ServerLevel sl)) return;

        sl.playSound(null, boss.blockPosition(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0f, 0.7f);
        sl.playSound(null, boss.blockPosition(),
                SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 2.0f, 1.0f);

        // Ground dust ring
        for (int i = 0; i < 30; i++) {
            double angle = (i / 30.0) * Math.PI * 2;
            double px = boss.getX() + Math.cos(angle) * RADIUS;
            double pz = boss.getZ() + Math.sin(angle) * RADIUS;
            sl.sendParticles(ParticleTypes.CLOUD,
                    px, boss.getY() + 0.1, pz,
                    1, 0.0, 0.0, 0.0, 0.0);
        }

        sl.sendParticles(ParticleTypes.EXPLOSION,
                boss.getX(), boss.getY() + 0.5, boss.getZ(),
                1, 0.0, 0.0, 0.0, 0.0);

        // Wide AoE — reaches both horizontally and vertically.
        // Uses an explicit box centered on the boss so it hits players
        // on platforms above/below it too.
        AABB hitbox = new AABB(
                boss.getX() - RADIUS, boss.getY() - 4.0, boss.getZ() - RADIUS,
                boss.getX() + RADIUS, boss.getY() + 6.0, boss.getZ() + RADIUS
        );

        for (Player player : sl.getEntitiesOfClass(Player.class, hitbox)) {
            if (player.isBlocking()) {
                player.disableShield();
            }

            player.hurt(boss.damageSources().mobAttack(boss), DAMAGE);

            Vec3 knockDir = player.position().subtract(boss.position()).normalize();
            player.push(knockDir.x * KNOCKBACK, KNOCK_UP, knockDir.z * KNOCKBACK);
            player.hurtMarked = true;
        }
    }

    @Override
    public void end(BossCowEntity boss) {
        hasSlammed = false;
    }
}