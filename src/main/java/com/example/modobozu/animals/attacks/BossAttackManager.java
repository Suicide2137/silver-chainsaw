package com.example.modobozu.animals.attacks;

import com.example.modobozu.animals.BossCowEntity;

import java.util.List;

public class BossAttackManager {

    // Debug: when > 1, the attack tick only advances every Nth server tick.
    // Set via /modobozu slowmo <n>. 1 = normal speed.
    public static int DEBUG_SLOW_FACTOR = 1;

    private final BossCowEntity boss;
    private final List<BossAttack> attacks;

    private BossAttack current;
    private int tickInAttack;
    private int cooldown;

    public BossAttackManager(BossCowEntity boss) {
        this.boss = boss;
        this.attacks = List.of(
                new SpinAttack(),
                new SlamAttack(),
                new ThrowHammerAttack()
        );
        // Grace period after spawning — boss won't attack for 5 seconds.
        this.cooldown = 40;
    }

    public void tick() {
        if (current != null) {
            // Slow-motion: only advance the attack tick every Nth server tick.
            if (DEBUG_SLOW_FACTOR <= 1 || boss.tickCount % DEBUG_SLOW_FACTOR == 0) {
                tickInAttack++;
            }
            current.tick(boss, tickInAttack);

            // Sync to client so setupAnim knows to play the pose.
            boss.setAttackType(current.getTypeId());
            boss.setAttackTick(tickInAttack);

            if (tickInAttack >= current.getDurationTicks()) {
                current.end(boss);
                cooldown = current.getCooldownTicks();
                current = null;
                tickInAttack = 0;

                boss.setAttackType(0);
                boss.setAttackTick(0);
            }
            return;
        }

        // Idle: count down cooldown.
        if (cooldown > 0) cooldown--;

        // Only start a new attack if we have a target that's still alive.
        if (cooldown <= 0
                && boss.getTarget() != null
                && boss.getTarget().isAlive()) {
            startRandomAttack();
        }
    }

    private void startRandomAttack() {
        if (attacks.isEmpty()) return;
        if (boss.getTarget() == null) return;

        double dist = Math.sqrt(boss.distanceToSqr(boss.getTarget()));

        // Reach reference: spin hits ~6.35, slam hits ~7.35, throw has no limit.
        BossAttack picked;
        if (dist > 7.0) {
            // Out of spin and slam range — only the throw can reach.
            picked = findAttack(ThrowHammerAttack.class);
        } else if (dist > 4.0) {
            // Spin and slam both reach — 50/50.
            picked = boss.getRandom().nextBoolean()
                    ? findAttack(SpinAttack.class)
                    : findAttack(SlamAttack.class);
        } else {
            // Close range — slam favored since it hits hardest.
            picked = boss.getRandom().nextInt(10) < 6
                    ? findAttack(SlamAttack.class)
                    : findAttack(SpinAttack.class);
        }

        if (picked == null) picked = attacks.get(boss.getRandom().nextInt(attacks.size()));

        current = picked;
        tickInAttack = 0;
        current.start(boss);
    }

    private BossAttack findAttack(Class<? extends BossAttack> cls) {
        for (BossAttack a : attacks) {
            if (cls.isInstance(a)) return a;
        }
        return null;
    }

    public boolean isAttacking() {
        return current != null;
    }

    /** Force-trigger a specific attack (used by the debug command). */
    public void forceStart(BossAttack attack) {
        if (current != null) current.end(boss);
        current = attack;
        tickInAttack = 0;
        current.start(boss);
    }

    /** Force-trigger a random attack (used by the debug command). */
    public void forceStartRandom() {
        startRandomAttack();
    }
}