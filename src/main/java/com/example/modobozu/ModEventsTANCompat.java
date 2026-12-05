package com.example.modobozu;

import com.example.modobozu.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import toughasnails.api.potion.TANEffects;
import toughasnails.api.temperature.IPlayerTemperatureModifier;
import toughasnails.api.temperature.TemperatureHelper;
import toughasnails.api.temperature.TemperatureLevel;
import toughasnails.api.thirst.ThirstHelper;
import toughasnails.api.thirst.WaterType;
import toughasnails.init.ModTags;

public class ModEventsTANCompat {

    private static final String LINER_TAG = "modobozu:has_liner";

    public static void registerTANModifiers() {
        if (!ModList.get().isLoaded("toughasnails")) return;

        TemperatureHelper.registerPlayerTemperatureModifier(new IPlayerTemperatureModifier() {
            @Override
            public TemperatureLevel modify(Player player, TemperatureLevel current) {
                boolean hasLiner = false;
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    if (hasLiner(player.getItemBySlot(slot))) {
                        hasLiner = true;
                        break;
                    }
                }

                if (!hasLiner) return current;

                int cooldown = player.getData(ModAttachments.THERMOREGULATOR_COOLDOWN);
                if (cooldown > 0) return current;

                TemperatureLevel next = switch (current) {
                    case ICY -> TemperatureLevel.COLD;
                    case COLD -> TemperatureLevel.NEUTRAL;
                    case NEUTRAL -> TemperatureLevel.NEUTRAL;
                    case WARM -> TemperatureLevel.NEUTRAL;
                    case HOT -> TemperatureLevel.WARM;
                };

                if (next != current) {
                    player.setData(ModAttachments.THERMOREGULATOR_COOLDOWN, 40);
                }
                return next;
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;
        int cooldown = event.getEntity().getData(ModAttachments.THERMOREGULATOR_COOLDOWN);
        if (cooldown > 0) {
            event.getEntity().setData(ModAttachments.THERMOREGULATOR_COOLDOWN, cooldown - 1);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!ModList.get().isLoaded("toughasnails")) return;

        Player player = event.getEntity();
        Level level = event.getLevel();

        // 1. Must be crouching (Shift) and holding an empty hand
        if (!player.isShiftKeyDown()) return;
        if (!event.getItemStack().isEmpty()) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        // 2. Check thirst FIRST so we don't play animations when full
        if (!ThirstHelper.canDrink(player, false)) return;

        BlockPos pos = event.getPos();
        var fluidState = level.getFluidState(pos);

        // 3. Check for water source (and the block we clicked)
        if (!fluidState.is(FluidTags.WATER) || !fluidState.isSource()) {
            BlockPos adjacentPos = pos.relative(event.getFace());
            fluidState = level.getFluidState(adjacentPos);
            if (!fluidState.is(FluidTags.WATER) || !fluidState.isSource()) {
                return;
            }
            pos = adjacentPos;
        }

        // 4. FEEDBACK: Swing arm and play sound on both client and server
        player.swing(event.getHand());
        level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0f, 1.0f, false);

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (level.isClientSide()) return;

        // 5. Drink the water
        var thirst = ThirstHelper.getThirst(player);
        thirst.drink(4, 1.0f);

        // 6. THE REAL PURITY CHECK: Use TAN's built-in biome tags
        Holder<Biome> biome = level.getBiome(pos);
        WaterType waterType = ModTags.Biomes.getBiomeWaterType(biome);

        if (waterType == WaterType.DIRTY) {
            // Apply the actual Thirst effect for 60 seconds (1200 ticks)
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    TANEffects.THIRST, 1200, 2
            ));

            // Play a sickly burp sound to indicate bad water
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.0f, 0.5f);
        }

        // 7. Spawn splashy water particles
        if (level instanceof ServerLevel serverLevel) {
            Vec3 look = player.getLookAngle();
            serverLevel.sendParticles(ParticleTypes.SPLASH,
                    player.getX() + look.x * 0.5,
                    player.getY() + 1.4,
                    player.getZ() + look.z * 0.5,
                    10, 0.2, 0.2, 0.2, 0.1);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!ModList.get().isLoaded("toughasnails")) return;
        if (event.getLevel().isClientSide()) return;

        Player player = event.getEntity();
        ItemStack held = event.getItemStack();

        EquipmentSlot targetSlot = null;
        Item linerItem = held.getItem();

        if (linerItem == ModItems.LINER_HELMET.get()) targetSlot = EquipmentSlot.HEAD;
        else if (linerItem == ModItems.LINER_CHEST.get()) targetSlot = EquipmentSlot.CHEST;
        else if (linerItem == ModItems.LINER_LEGS.get()) targetSlot = EquipmentSlot.LEGS;
        else if (linerItem == ModItems.LINER_BOOTS.get()) targetSlot = EquipmentSlot.FEET;
        else return;

        ItemStack armorPiece = player.getItemBySlot(targetSlot);
        if (armorPiece.isEmpty() || hasLiner(armorPiece)) return;

        CustomData.update(DataComponents.CUSTOM_DATA, armorPiece, tag -> tag.putBoolean(LINER_TAG, true));
        held.shrink(1);

        player.level().playSound(null, player.blockPosition(),
                SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0f, 1.0f);

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static boolean hasLiner(ItemStack armor) {
        if (armor.isEmpty()) return false;
        CompoundTag tag = armor.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getBoolean(LINER_TAG);
    }
}