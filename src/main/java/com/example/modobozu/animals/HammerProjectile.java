package com.example.modobozu.animals;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class HammerProjectile extends Projectile {

    private static final float DAMAGE = 22.0f;
    private static final int MAX_LIFE = 100;
    private static final double GRAVITY = 0.03;

    private int life = 0;

    public HammerProjectile(EntityType<? extends HammerProjectile> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public HammerProjectile(Level level, LivingEntity owner) {
        this(ModEntities.HAMMER_PROJECTILE.get(), level);
        this.setOwner(owner);
    }

    public void shoot(Vec3 direction, double speed) {
        this.setDeltaMovement(direction.normalize().scale(speed));
    }

    @Override
    public void tick() {
        super.tick();

        Vec3 vel = this.getDeltaMovement();
        vel = vel.add(0, -GRAVITY, 0);

        Vec3 next = this.position().add(vel);
        this.setPos(next.x, next.y, next.z);
        this.setDeltaMovement(vel);

        // ----- Orient the hammer along its flight direction (vanilla arrow math) -----
        if (vel.lengthSqr() > 0.0001) {
            double horizMag = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
            float yaw = (float) (Math.atan2(-vel.x, vel.z) * (180.0 / Math.PI));
            float pitch = (float) (-Math.atan2(vel.y, horizMag) * (180.0 / Math.PI));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
            this.setYRot(yaw);
            this.setXRot(pitch);
        }

        if (!this.level().isClientSide()) {
            if (this.level().getBlockState(this.blockPosition()).blocksMotion()) {
                this.discard();
                return;
            }

            List<Entity> hits = this.level().getEntities(this,
                    this.getBoundingBox().inflate(0.5),
                    e -> e instanceof LivingEntity && e != this.getOwner());

            for (Entity e : hits) {
                e.hurt(this.damageSources().thrown(this, this.getOwner()), DAMAGE);
                if (e instanceof LivingEntity le) {
                    Vec3 push = vel.normalize().scale(0.5);
                    le.push(push.x, 0.3, push.z);
                    le.hurtMarked = true;
                }
                this.discard();
                return;
            }
        }

        life++;
        if (life > MAX_LIFE) this.discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) { }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) { }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) { }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        // The projectile can't be shot down by arrows or hit by swords.
        // It only despawns on block/entity contact or when its life runs out.
        return false;
    }
}