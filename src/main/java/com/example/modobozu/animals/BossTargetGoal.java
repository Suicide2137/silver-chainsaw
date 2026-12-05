package com.example.modobozu.animals;

import com.example.modobozu.ModAttachments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class BossTargetGoal extends TargetGoal {

    private static final int SCAN_INTERVAL = 10;

    private final BossCowEntity boss;
    private int scanCooldown = 0;

    public BossTargetGoal(BossCowEntity boss) {
        super(boss, false);
        this.boss = boss;
        // Claim the TARGET flag so no other goal fights us for it.
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        // Only re-evaluate every SCAN_INTERVAL ticks so we don't thrash.
        if (this.scanCooldown > 0) {
            this.scanCooldown--;
            return false;
        }
        this.scanCooldown = SCAN_INTERVAL;

        Player picked = pickTarget();
        if (picked == null) return false;

        this.boss.setTarget(picked);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        // Keep fighting as long as the current target is valid.
        LivingEntity current = this.boss.getTarget();
        return current != null && current.isAlive() && current != this.boss;
    }

    private Player pickTarget() {
        double followRange = this.boss.getAttributeValue(Attributes.FOLLOW_RANGE);
        List<Player> candidates = this.boss.level().getEntitiesOfClass(
                Player.class,
                this.boss.getBoundingBox().inflate(followRange),
                p -> p.isAlive()
                        && !p.isCreative()
                        && !p.isSpectator()
                        && !p.isInvulnerable()
        );
        if (candidates.isEmpty()) return null;

        // Priority 1: the summoner, if present.
        String summonerUUID = this.boss.getData(ModAttachments.BOSS_SUMMONER);
        if (summonerUUID != null && !summonerUUID.isEmpty()) {
            for (Player p : candidates) {
                if (p.getUUID().toString().equals(summonerUUID)) {
                    return p;
                }
            }
        }

        // Priority 2: highest cumulative damage dealer.
        Map<String, Float> damageMap = this.boss.getData(ModAttachments.BOSS_DAMAGE_MAP);
        Player topDealer = null;
        float topDamage = 0f;
        for (Player p : candidates) {
            Float dealt = damageMap.get(p.getUUID().toString());
            if (dealt != null && dealt > topDamage) {
                topDamage = dealt;
                topDealer = p;
            }
        }
        if (topDealer != null) return topDealer;

        // Priority 3: nearest player as a fallback.
        return candidates.stream()
                .min(Comparator.comparingDouble(p -> p.distanceToSqr(this.boss)))
                .orElse(null);
    }
}