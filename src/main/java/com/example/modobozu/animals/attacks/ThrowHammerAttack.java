package com.example.modobozu.animals.attacks;

import com.example.modobozu.animals.BossCowEntity;
import com.example.modobozu.animals.HammerProjectile;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ThrowHammerAttack implements BossAttack {

    private static final int WINDUP = 20;
    private static final int RELEASE = 5;
    private static final int RECOVER = 25;
    private static final int DURATION = WINDUP + RELEASE + RECOVER;
    private static final int COOLDOWN = 80;   // was 160

    public static final int RELEASE_TICK = WINDUP + 1;

    private boolean thrown = false;

    @Override public int getDurationTicks() { return DURATION; }
    @Override public int getCooldownTicks() { return COOLDOWN; }
    @Override public int getTypeId() { return 3; }

    @Override
    public void start(BossCowEntity boss) {
        thrown = false;
        boss.level().playSound(null, boss.blockPosition(),
                SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5f, 1.2f);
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

        if (!thrown && tickInAttack == RELEASE_TICK) {
            thrown = true;
            doThrow(boss);
        }
    }

    private void doThrow(BossCowEntity boss) {
        LivingEntity target = boss.getTarget();
        if (target == null) return;

        Vec3 toTarget = target.position().subtract(boss.position()).normalize();
        Vec3 spawnPos = boss.position().add(toTarget.x * 3.0, 3.0, toTarget.z * 3.0);

        HammerProjectile hammer = new HammerProjectile(boss.level(), boss);
        hammer.setPos(spawnPos.x, spawnPos.y, spawnPos.z);

        Vec3 targetAim = target.position().add(0, 1.4, 0);
        Vec3 dir = targetAim.subtract(spawnPos);
        double dist = dir.length();
        double lift = 0.5 * 0.03 * dist * dist / (2.2 * 2.2);
        Vec3 aim = dir.add(0, lift, 0);

        hammer.shoot(aim, 2.2);
        boss.level().addFreshEntity(hammer);

        boss.level().playSound(null, boss.blockPosition(),
                SoundEvents.TRIDENT_THROW.value(), SoundSource.HOSTILE, 2.0f, 0.6f);
    }

    @Override
    public void end(BossCowEntity boss) {
        thrown = false;
    }
}