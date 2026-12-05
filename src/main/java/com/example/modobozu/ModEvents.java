package com.example.modobozu;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal; // NEW IMPORT
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.example.modobozu.animals.BossCowEntity;
import com.example.modobozu.animals.CowSkinSyncPayload;
import com.example.modobozu.animals.ModEntities;
import com.example.modobozu.particle.HoofprintParticleOptions;
import com.example.modobozu.item.ModItems;

import java.util.Map; // NEW IMPORT

@EventBusSubscriber(modid = "modobozu")
public class ModEvents {

    private static final int STAGE_DURATION = 1200;
    private static final int HOOFPRINT_SPAWN_INTERVAL = 5;

    private static final int GRUDGE_THRESHOLD = 5;
    private static final int BOSS_SUMMON_THRESHOLD = 691;

    private static final ResourceLocation VENGEFUL_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "vengeful_damage");

    // NEW: Map linking entity types to their texture index in hoofprint.json
    private static final Map<EntityType<?>, Integer> FOOTPRINT_INDEX = Map.ofEntries(
            Map.entry(EntityType.COW, 0),
            Map.entry(EntityType.MOOSHROOM, 0),
            Map.entry(EntityType.GOAT, 0),
            Map.entry(EntityType.PIG, 1),
            Map.entry(EntityType.SHEEP, 2),
            Map.entry(EntityType.CHICKEN, 3),
            Map.entry(EntityType.RABBIT, 5),
            Map.entry(EntityType.HORSE, 0),      // Re-using hoof
            Map.entry(EntityType.DONKEY, 0),     // Re-using hoof
            Map.entry(EntityType.MULE, 0),       // Re-using hoof
            Map.entry(EntityType.LLAMA, 0),      // Re-using hoof
            Map.entry(EntityType.WOLF, 4),       // Re-using paw
            Map.entry(EntityType.CAT, 4),        // Re-using paw
            Map.entry(EntityType.OCELOT, 4),     // Re-using paw
            Map.entry(EntityType.FOX, 4),        // Re-using paw
            Map.entry(EntityType.POLAR_BEAR, 4), // Re-using paw
            Map.entry(EntityType.PANDA, 4),      // Re-using paw
            Map.entry(EntityType.CAMEL, 0),      // Re-using hoof
            Map.entry(EntityType.FROG, 4),       // Re-using paw
            Map.entry(EntityType.AXOLOTL, 4),    // Re-using paw
            Map.entry(EntityType.TURTLE, 4)      // Re-using paw
    );

    // --- 1. JEDZENIE WĘGLA ---
    public static void modifyComponents(ModifyDefaultComponentsEvent event) {
        FoodProperties coalFood = new FoodProperties.Builder()
                .nutrition(8)
                .saturationModifier(1.2f)
                .alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 300, 0), 1.0f)
                .build();

        event.modify(Items.COAL, builder -> builder.set(DataComponents.FOOD, coalFood));
        event.modify(Items.CHARCOAL, builder -> builder.set(DataComponents.FOOD, coalFood));
    }

    // 1. Inject flee + revenge AI goals
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof BossCowEntity) return;

        if (event.getEntity() instanceof Cow cow && !event.getLevel().isClientSide()) {
            cow.goalSelector.addGoal(0, new AvoidEntityGoal<>(
                    cow,
                    Player.class,
                    16.0f,
                    1.4d,
                    1.8d,
                    player -> {
                        int stage = cow.getData(ModAttachments.SKIN_STAGE);
                        return stage == 1 || stage == 2;
                    }
            ));

            cow.goalSelector.addGoal(1, new MeleeAttackGoal(cow, 1.3d, true));

            cow.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                    cow,
                    Player.class,
                    10,
                    true,
                    false,
                    player -> {
                        int grudge = cow.getData(ModAttachments.GRUDGE_COUNT);
                        if (grudge < GRUDGE_THRESHOLD) return false;

                        int stage = cow.getData(ModAttachments.SKIN_STAGE);
                        if (stage > 0) return false;

                        String skinner = cow.getData(ModAttachments.SKINNER_UUID);
                        return !skinner.isEmpty() && player.getUUID().toString().equals(skinner);
                    }
            ));
        }
    }

    // 2. Shearing Cows
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof BossCowEntity) return;
        if (!(event.getTarget() instanceof Cow cow)) return;

        ItemStack heldItem = event.getItemStack();

        // --- Mushroom cow: vanilla behavior only on first shear ---
        if (cow instanceof MushroomCow mooshroom && heldItem.is(Items.SHEARS) && !cow.isBaby()) {
            var level = event.getLevel();
            if (!level.isClientSide()) {
                ServerLevel serverLevel = (ServerLevel) level;

                EquipmentSlot slot = event.getHand() == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                heldItem.hurtAndBreak(1, event.getEntity(), slot);

                level.playSound(null, cow.blockPosition(),
                        SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0f, 1.0f);

                mooshroom.spawnAtLocation(new ItemStack(Items.RED_MUSHROOM, 5));

                Cow converted = EntityType.COW.create(serverLevel);
                if (converted != null) {
                    converted.moveTo(
                            mooshroom.getX(), mooshroom.getY(), mooshroom.getZ(),
                            mooshroom.getYRot(), mooshroom.getXRot()
                    );
                    converted.setHealth(mooshroom.getHealth());
                    converted.yBodyRot = mooshroom.yBodyRot;
                    converted.yHeadRot = mooshroom.yHeadRot;
                    converted.setDeltaMovement(mooshroom.getDeltaMovement());
                    if (mooshroom.hasCustomName()) {
                        converted.setCustomName(mooshroom.getCustomName());
                    }
                    converted.setCustomNameVisible(mooshroom.isCustomNameVisible());

                    if (serverLevel.addFreshEntity(converted)) {
                        mooshroom.discard();
                    }
                }
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        // --- Regular cow: skinning logic ---
        int currentStage = cow.getData(ModAttachments.SKIN_STAGE);

        if (currentStage > 0 && (heldItem.is(Items.BUCKET) || heldItem.is(Items.BOWL))) {
            if (!event.getLevel().isClientSide()) {
                event.getEntity().sendSystemMessage(
                        Component.literal("Odebrałeś jej wszystko. Nie ma już nic.")
                                .withStyle(ChatFormatting.DARK_RED)
                );
            }
            event.setCanceled(true);
            return;
        }

        if (heldItem.is(Items.SHEARS) && !cow.isBaby()) {
            if (currentStage > 0) {
                if (!event.getLevel().isClientSide()) {
                    String msg = (currentStage == 1)
                            ? "Ta Krowa już nie ma skóry..."
                            : "Ta Krowa jeszcze nie ma skóry...";
                    event.getEntity().sendSystemMessage(Component.literal(msg));
                }
                event.setCanceled(true);
                return;
            }

            var level = event.getLevel();
            if (!level.isClientSide()) {
                ServerLevel serverLevel = (ServerLevel) level;

                int count = level.random.nextInt(3) + 1;

                EquipmentSlot slot = event.getHand() == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                heldItem.hurtAndBreak(1, event.getEntity(), slot);

                level.playSound(null, cow.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0f, 1.0f);

                float damageAmount = cow.getMaxHealth() / 2.0f;
                cow.hurt(level.damageSources().playerAttack(event.getEntity()), damageAmount);

                if (!cow.isAlive()) {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                    return;
                }

                final Cow target = cow;
                final Player skinner = event.getEntity();

                int newSkinTotal = skinner.getData(ModAttachments.TOTAL_SKINS) + 1;
                skinner.setData(ModAttachments.TOTAL_SKINS, newSkinTotal);

                if (newSkinTotal >= BOSS_SUMMON_THRESHOLD
                        && !skinner.getData(ModAttachments.BOSS_SUMMONED)) {

                    skinner.setData(ModAttachments.BOSS_SUMMONED, true);

                    var boss = ModEntities.BOSS_COW.get().create(serverLevel);
                    if (boss != null) {
                        boss.moveTo(
                                target.getX(), target.getY(), target.getZ(),
                                target.getYRot(), target.getXRot()
                        );
                        serverLevel.addFreshEntity(boss);

                        if (boss instanceof BossCowEntity bossCow) {
                            bossCow.setData(ModAttachments.BOSS_SUMMONER, skinner.getUUID().toString());
                        }
                    }

                    target.discard();

                    serverLevel.getServer().getPlayerList().broadcastSystemMessage(
                            Component.literal("Strażnik Stada powrócił, ktoś zapłaci za swoje grzechy.")
                                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                            false
                    );

                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                    return;
                }

                target.spawnAtLocation(new ItemStack(ModItems.RAWHIDE.get(), count));
                target.setData(ModAttachments.SKIN_STAGE, 1);
                target.setData(ModAttachments.REGROW_TIMER, STAGE_DURATION);

                int newGrudge = target.getData(ModAttachments.GRUDGE_COUNT) + 1;
                target.setData(ModAttachments.GRUDGE_COUNT, newGrudge);
                target.setData(ModAttachments.SKINNER_UUID, skinner.getUUID().toString());

                if (newGrudge == 2) {
                    skinner.sendSystemMessage(Component.literal(
                            "Krowa patrzy na ciebie podejrzliwie."
                    ).withStyle(ChatFormatting.YELLOW));
                } else if (newGrudge == 3) {
                    skinner.sendSystemMessage(Component.literal(
                            "Krowa zapamiętała twoją twarz."
                    ).withStyle(ChatFormatting.GOLD));
                } else if (newGrudge == 4) {
                    skinner.sendSystemMessage(Component.literal(
                            "Krowa szepcze coś do innych krów..."
                    ).withStyle(ChatFormatting.RED));
                } else if (newGrudge == GRUDGE_THRESHOLD) {
                    var damageAttr = target.getAttribute(Attributes.ATTACK_DAMAGE);
                    if (damageAttr != null && damageAttr.getModifier(VENGEFUL_DAMAGE_ID) == null) {
                        damageAttr.addPermanentModifier(new AttributeModifier(
                                VENGEFUL_DAMAGE_ID,
                                3.0,
                                AttributeModifier.Operation.ADD_VALUE
                        ));
                    }
                    skinner.sendSystemMessage(Component.literal(
                            "Krowa zapamiętała. Zemsta nadchodzi."
                    ).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
                }

                serverLevel.sendParticles(
                        ParticleTypes.DAMAGE_INDICATOR,
                        target.getX(), target.getY() + 1.0, target.getZ(),
                        30, 0.5, 0.5, 0.5, 0.1
                );

                var advHolder = serverLevel.getServer().getAdvancements()
                        .get(ResourceLocation.fromNamespaceAndPath("modobozu", "witnessed"));
                if (advHolder != null) {
                    serverLevel.getEntitiesOfClass(ServerPlayer.class, target.getBoundingBox().inflate(8.0))
                            .forEach(witness -> {
                                if (witness == skinner) return;
                                witness.getAdvancements().award(advHolder, "witnessed_criterion");
                            });
                }

                target.getNavigation().stop();
                Vec3 awayPos = DefaultRandomPos.getPosAway(target, 16, 7, skinner.position());
                if (awayPos != null) {
                    target.getNavigation().moveTo(awayPos.x, awayPos.y, awayPos.z, 1.8d);
                }

                serverLevel.getEntitiesOfClass(Cow.class, target.getBoundingBox().inflate(16.0))
                        .forEach(other -> {
                            if (other == target) return;
                            if (other instanceof BossCowEntity) return;
                            if (other.isBaby()) return;
                            other.getNavigation().stop();
                            Vec3 otherAway = DefaultRandomPos.getPosAway(other, 16, 7, skinner.position());
                            if (otherAway != null) {
                                other.getNavigation().moveTo(otherAway.x, otherAway.y, otherAway.z, 1.6d);
                            }
                        });

                PacketDistributor.sendToPlayersTrackingEntity(target, new CowSkinSyncPayload(target.getId(), 1));
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    // 3. Regrowth Timer, HP Regen, & All Animal Footprints
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        // Boss doesn't heal or produce hoofprints.
        if (event.getEntity() instanceof BossCowEntity) return;

        // --- NEW: All Animal Footprints ---
        if (event.getEntity() instanceof Animal animal && !animal.level().isClientSide()) {
            Integer index = FOOTPRINT_INDEX.get(animal.getType());

            // If the animal is in our map, and it's moving on the ground
            if (index != null && animal.onGround()
                    && animal.getDeltaMovement().horizontalDistanceSqr() > 0.01
                    && animal.tickCount % HOOFPRINT_SPAWN_INTERVAL == 0) {

                ServerLevel serverLevel = (ServerLevel) animal.level();
                boolean leftFoot = (animal.tickCount / HOOFPRINT_SPAWN_INTERVAL) % 2 == 0;

                float yawRad = (float) Math.toRadians(animal.getYRot());
                double rightX = -Math.cos(yawRad);
                double rightZ = -Math.sin(yawRad);
                double sideOffset = leftFoot ? 0.22 : -0.22;

                serverLevel.sendParticles(
                        new HoofprintParticleOptions(animal.getYRot(), index),
                        animal.getX() + rightX * sideOffset,
                        animal.getY() + 0.02,
                        animal.getZ() + rightZ * sideOffset,
                        1, 0.0, 0.0, 0.0, 0.0
                );
            }
        }

        // --- Cow-specific Skin Regrowth ---
        if (event.getEntity() instanceof Cow cow && !cow.level().isClientSide()) {
            int stage = cow.getData(ModAttachments.SKIN_STAGE);

            if (stage > 0) {
                if (cow.getHealth() < cow.getMaxHealth()) {
                    float totalRegenTime = STAGE_DURATION * 3.0f;
                    float healPerTick = (cow.getMaxHealth() / 2.0f) / totalRegenTime;
                    cow.heal(healPerTick);
                }

                int timer = cow.getData(ModAttachments.REGROW_TIMER) - 1;

                if (timer <= 0) {
                    int nextStage = (stage >= 3) ? 0 : stage + 1;
                    cow.setData(ModAttachments.SKIN_STAGE, nextStage);
                    cow.setData(ModAttachments.REGROW_TIMER, nextStage > 0 ? STAGE_DURATION : 0);

                    PacketDistributor.sendToPlayersTrackingEntity(cow, new CowSkinSyncPayload(cow.getId(), nextStage));
                } else {
                    cow.setData(ModAttachments.REGROW_TIMER, timer);
                }
            }
        }
    }

    // 4. Sync on Tracking
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof BossCowEntity) return;

        if (event.getTarget() instanceof Cow cow && event.getEntity() instanceof ServerPlayer player) {
            int stage = cow.getData(ModAttachments.SKIN_STAGE);
            if (stage > 0) {
                PacketDistributor.sendToPlayer(player, new CowSkinSyncPayload(cow.getId(), stage));
            }
        }
    }

    // 5. Modify drops
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof BossCowEntity) return;
        if (!(event.getEntity() instanceof Cow cow)) return;

        int stage = cow.getData(ModAttachments.SKIN_STAGE);

        if (stage > 0) {
            event.getDrops().removeIf(itemEntity ->
                    itemEntity.getItem().is(Items.LEATHER));

            if (event.getSource().getEntity() instanceof ServerPlayer player) {
                player.sendSystemMessage(Component.literal(
                        "Nie mogła się nawet zagoić... zero skóry."
                ).withStyle(ChatFormatting.DARK_RED));
            }
            return;
        }

        int rawhideCount = 0;
        for (var drop : event.getDrops()) {
            if (drop.getItem().is(Items.LEATHER)) {
                rawhideCount += drop.getItem().getCount();
            }
        }
        if (rawhideCount == 0) return;

        event.getDrops().removeIf(itemEntity -> itemEntity.getItem().is(Items.LEATHER));

        ServerLevel level = (ServerLevel) cow.level();
        var rawhideDrop = new net.minecraft.world.entity.item.ItemEntity(
                level,
                cow.getX(), cow.getY(), cow.getZ(),
                new ItemStack(ModItems.RAWHIDE.get(), rawhideCount)
        );
        event.getDrops().add(rawhideDrop);
    }

    // 6. Custom death message
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        boolean hasRawhide = false;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(ModItems.RAWHIDE.get())) {
                hasRawhide = true;
                break;
            }
        }

        if (!hasRawhide) return;

        String playerName = player.getName().getString();
        ServerLevel level = (ServerLevel) player.level();

        level.getServer().execute(() -> {
            Component msg = Component.literal(
                    playerName + " zginął z surową skórą w plecaku. Karma."
            ).withStyle(ChatFormatting.DARK_RED);
            level.getServer().getPlayerList().broadcastSystemMessage(msg, false);
        });
    }

    // 7. Boss death message
    @SubscribeEvent
    public static void onPlayerKilledByBoss(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getSource().getEntity() instanceof BossCowEntity boss)) return;

        String playerName = player.getName().getString();
        ServerLevel level = (ServerLevel) player.level();

        level.getServer().execute(() -> {
            Component msg = Component.literal(
                    "Strażnik Stada wymierzył sprawiedliwość. " + playerName + " dołącza do stada."
            ).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC);

            level.getServer().getPlayerList().broadcastSystemMessage(msg, false);
        });
    }

    // 8. Track per-player damage
    @SubscribeEvent
    public static void onBossDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof BossCowEntity boss)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        var current = boss.getData(ModAttachments.BOSS_DAMAGE_MAP);
        var updated = new java.util.HashMap<String, Float>(current);
        String uuid = player.getUUID().toString();
        updated.merge(uuid, event.getNewDamage(), Float::sum);

        boss.setData(ModAttachments.BOSS_DAMAGE_MAP, updated);
    }
}