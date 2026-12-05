package com.example.modobozu.animals.attacks;

import com.example.modobozu.animals.BossCowEntity;

public interface BossAttack {
    /** Total ticks the attack lasts from start to end. */
    int getDurationTicks();

    /** Ticks to wait after this attack ends before another can start. */
    int getCooldownTicks();

    /** ID sent to the client so the model knows which animation to play. */
    int getTypeId();

    /** Called once when the attack begins. */
    void start(BossCowEntity boss);

    /** Called every tick while the attack is running. tickInAttack starts at 1. */
    void tick(BossCowEntity boss, int tickInAttack);

    /** Called once when the attack ends. */
    void end(BossCowEntity boss);
}