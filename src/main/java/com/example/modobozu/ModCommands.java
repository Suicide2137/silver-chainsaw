package com.example.modobozu;

import com.example.modobozu.animals.BossCowEntity;
import com.example.modobozu.animals.ModEntities;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Cow;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Comparator;
import java.util.List;

@EventBusSubscriber(modid = ModObozu.MODID)
public class ModCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("modobozu")
                        .requires(src -> src.hasPermission(2)) // requires cheats/op

                        // ---- /modobozu attack [spin|slam|random] ----
                        .then(Commands.literal("attack")
                                .then(Commands.literal("spin")
                                        .executes(ctx -> forceAttack(ctx.getSource(),
                                                com.example.modobozu.animals.attacks.SpinAttack.class))
                                )
                                .then(Commands.literal("slam")
                                        .executes(ctx -> forceAttack(ctx.getSource(),
                                                com.example.modobozu.animals.attacks.SlamAttack.class))
                                )
                                .then(Commands.literal("throw")
                                        .executes(ctx -> forceAttack(ctx.getSource(),
                                                com.example.modobozu.animals.attacks.ThrowHammerAttack.class))
                                )
                                .then(Commands.literal("random")
                                        .executes(ctx -> {
                                            var boss = findNearestBoss(ctx.getSource());
                                            if (boss == null) return 0;
                                            boss.getAttackManager().forceStartRandom();
                                            ctx.getSource().sendSuccess(() ->
                                                    Component.literal("Forced a random attack."), false);
                                            return 1;
                                        })
                                )
                        )

                        // ---- /modobozu slowmo <factor> ----
                        // Factor 1 = normal, 3 = 3x slower, etc. Set to 1 to reset.
                        .then(Commands.literal("slowmo")
                                .then(Commands.argument("factor", IntegerArgumentType.integer(1, 20))
                                        .executes(ctx -> {
                                            int f = IntegerArgumentType.getInteger(ctx, "factor");
                                            com.example.modobozu.animals.attacks.BossAttackManager.DEBUG_SLOW_FACTOR = f;
                                            ctx.getSource().sendSuccess(() ->
                                                    Component.literal("Slow-mo set to " + f + "x (1 = normal)."), false);
                                            return 1;
                                        })
                                )
                        )

                        // ---- /modobozu stage <n> ----
                        .then(Commands.literal("stage")
                                .then(Commands.argument("value", IntegerArgumentType.integer(0, 3))
                                        .executes(ctx -> {
                                            Cow cow = findNearestCow(ctx.getSource());
                                            if (cow == null) {
                                                ctx.getSource().sendFailure(Component.literal("Nie znaleziono krowy w promieniu 16 kratek."));
                                                return 0;
                                            }
                                            int value = IntegerArgumentType.getInteger(ctx, "value");
                                            cow.setData(ModAttachments.SKIN_STAGE, value);
                                            cow.setData(ModAttachments.REGROW_TIMER, value > 0 ? 1200 : 0);
                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    "Ustawiono SKIN_STAGE = " + value + " na krowie " + cow.getId()), false);
                                            return 1;
                                        }))
                        )

                        // ---- /modobozu grudge <n> ----
                        .then(Commands.literal("grudge")
                                .then(Commands.argument("value", IntegerArgumentType.integer(0, 100))
                                        .executes(ctx -> {
                                            Cow cow = findNearestCow(ctx.getSource());
                                            if (cow == null) {
                                                ctx.getSource().sendFailure(Component.literal("Nie znaleziono krowy w promieniu 16 kratek."));
                                                return 0;
                                            }
                                            int value = IntegerArgumentType.getInteger(ctx, "value");
                                            cow.setData(ModAttachments.GRUDGE_COUNT, value);

                                            // Also assign the player as skinner so revenge AI has a target.
                                            ServerPlayer player = ctx.getSource().getPlayer();
                                            if (player != null) {
                                                cow.setData(ModAttachments.SKINNER_UUID, player.getUUID().toString());
                                            }

                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    "Ustawiono GRUDGE_COUNT = " + value + " na krowie " + cow.getId()), false);
                                            return 1;
                                        }))
                        )

                        // ---- /modobozu heal ----
                        .then(Commands.literal("heal")
                                .executes(ctx -> {
                                    Cow cow = findNearestCow(ctx.getSource());
                                    if (cow == null) {
                                        ctx.getSource().sendFailure(Component.literal("Nie znaleziono krowy w promieniu 16 kratek."));
                                        return 0;
                                    }
                                    cow.setData(ModAttachments.SKIN_STAGE, 0);
                                    cow.setData(ModAttachments.REGROW_TIMER, 0);
                                    cow.setHealth(cow.getMaxHealth());
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "Krowa " + cow.getId() + " wyleczona do stage 0, pełne HP."), false);
                                    return 1;
                                })
                        )

                        // ---- /modobozu info ----
                        .then(Commands.literal("info")
                                .executes(ctx -> {
                                    Cow cow = findNearestCow(ctx.getSource());
                                    if (cow == null) {
                                        ctx.getSource().sendFailure(Component.literal("Nie znaleziono krowy w promieniu 16 kratek."));
                                        return 0;
                                    }
                                    int stage = cow.getData(ModAttachments.SKIN_STAGE);
                                    int timer = cow.getData(ModAttachments.REGROW_TIMER);
                                    int grudge = cow.getData(ModAttachments.GRUDGE_COUNT);
                                    String skinner = cow.getData(ModAttachments.SKINNER_UUID);
                                    float hp = cow.getHealth();
                                    float maxHp = cow.getMaxHealth();

                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "Krowa #" + cow.getId()
                                                    + " | stage=" + stage
                                                    + " | timer=" + timer
                                                    + " | grudge=" + grudge
                                                    + " | HP=" + hp + "/" + maxHp
                                                    + " | skinner=" + (skinner.isEmpty() ? "(brak)" : skinner)
                                    ), false);
                                    return 1;
                                })
                        )

                        // ---- /modobozu skins <n> ----
                        .then(Commands.literal("skins")
                                .then(Commands.argument("value", IntegerArgumentType.integer(0, 10000))
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayer();
                                            if (player == null) {
                                                ctx.getSource().sendFailure(Component.literal("Ta komenda wymaga gracza."));
                                                return 0;
                                            }
                                            int value = IntegerArgumentType.getInteger(ctx, "value");
                                            player.setData(ModAttachments.TOTAL_SKINS, value);
                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    "Ustawiono TOTAL_SKINS = " + value), false);
                                            return 1;
                                        }))
                        )

                        // ---- /modobozu summoned <true|false> ----
                        .then(Commands.literal("summoned")
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayer();
                                            if (player == null) {
                                                ctx.getSource().sendFailure(Component.literal("Ta komenda wymaga gracza."));
                                                return 0;
                                            }
                                            boolean value = BoolArgumentType.getBool(ctx, "value");
                                            player.setData(ModAttachments.BOSS_SUMMONED, value);
                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    "Ustawiono BOSS_SUMMONED = " + value), false);
                                            return 1;
                                        }))
                        )

                        // ---- /modobozu boss ----
                        .then(Commands.literal("boss")
                                .executes(ctx -> {
                                    CommandSourceStack source = ctx.getSource();
                                    ServerLevel level = source.getLevel();

                                    var boss = ModEntities.BOSS_COW.get().create(level);
                                    if (boss == null) {
                                        source.sendFailure(Component.literal("Nie udało się stworzyć bossa."));
                                        return 0;
                                    }

                                    var pos = source.getPosition();
                                    boss.moveTo(pos.x, pos.y, pos.z, source.getEntity().getYRot(), 0f);
                                    level.addFreshEntity(boss);

                                    source.sendSuccess(() -> Component.literal(
                                            "Przyzwano Krowę-Mistrza na " + (int)pos.x + ", " + (int)pos.y + ", " + (int)pos.z), true);
                                    return 1;
                                })
                        )

                        // ---- /modobozu maxgrudge ----
                        // Sets the nearest cow to full vengeful state: grudge = threshold, healed.
                        .then(Commands.literal("maxgrudge")
                                .executes(ctx -> {
                                    Cow cow = findNearestCow(ctx.getSource());
                                    if (cow == null) {
                                        ctx.getSource().sendFailure(Component.literal("Nie znaleziono krowy w promieniu 16 kratek."));
                                        return 0;
                                    }
                                    cow.setData(ModAttachments.GRUDGE_COUNT, 5);
                                    cow.setData(ModAttachments.SKIN_STAGE, 0);
                                    cow.setData(ModAttachments.REGROW_TIMER, 0);
                                    cow.setHealth(cow.getMaxHealth());

                                    ServerPlayer player = ctx.getSource().getPlayer();
                                    if (player != null) {
                                        cow.setData(ModAttachments.SKINNER_UUID, player.getUUID().toString());
                                    }

                                    // Also apply the +3 damage modifier now so it takes effect immediately.
                                    var attr = cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
                                    var modifierId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                            ModObozu.MODID, "vengeful_damage");
                                    if (attr != null && attr.getModifier(modifierId) == null) {
                                        attr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                                modifierId,
                                                3.0,
                                                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
                                        ));
                                    }

                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "Krowa " + cow.getId() + " jest teraz w pełni mściwa i wyleczona."), false);
                                    return 1;
                                })
                        )
        );
    }

    /**
     * Finds the closest non-boss Cow within 16 blocks of the command source.
     * Returns null if none found.
     */
    private static Cow findNearestCow(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return null;

        List<Cow> cows = player.level().getEntitiesOfClass(
                Cow.class,
                player.getBoundingBox().inflate(16.0),
                c -> !(c instanceof BossCowEntity)
        );
        if (cows.isEmpty()) return null;

        cows.sort(Comparator.comparingDouble(c -> c.distanceToSqr(player)));
        return cows.get(0);
    }

    private static int forceAttack(
            net.minecraft.commands.CommandSourceStack source,
            Class<? extends com.example.modobozu.animals.attacks.BossAttack> attackClass) {
        BossCowEntity boss = findNearestBoss(source);
        if (boss == null) return 0;
        try {
            var attack = attackClass.getDeclaredConstructor().newInstance();
            boss.getAttackManager().forceStart(attack);
            source.sendSuccess(() -> Component.literal(
                    "Forced attack: " + attackClass.getSimpleName()), false);
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("Failed to instantiate attack: " + e.getMessage()));
            return 0;
        }
    }

    private static BossCowEntity findNearestBoss(net.minecraft.commands.CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Ta komenda wymaga gracza."));
            return null;
        }
        List<BossCowEntity> bosses = player.level().getEntitiesOfClass(
                BossCowEntity.class, player.getBoundingBox().inflate(64.0));
        if (bosses.isEmpty()) {
            source.sendFailure(Component.literal("Nie znaleziono bossa w promieniu 64 kratek."));
            return null;
        }
        bosses.sort(java.util.Comparator.comparingDouble(b -> b.distanceToSqr(player)));
        return bosses.get(0);
    }
}