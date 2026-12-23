package net.val.gloriousmasks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.val.gloriousmasks.block.ModBlocks;
import net.val.gloriousmasks.effect.ModEffects;
import net.val.gloriousmasks.enchantments.ModEnchantments;
import net.val.gloriousmasks.entity.ModEntities;
import net.val.gloriousmasks.entity.custom.ModEntityTypes;
import net.val.gloriousmasks.item.ModItemGroups;
import net.val.gloriousmasks.item.ModItems;
import net.val.gloriousmasks.item.custom.CiemSwordItem;
import net.val.gloriousmasks.item.custom.GoldenPanItem;
import net.val.gloriousmasks.particle.ModParticles;
import net.val.gloriousmasks.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.locks.Lock;

public class GloriousMasks implements ModInitializer {
    public static final String MOD_ID = "glorious-masks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItemGroups.registerItemGroups();
        ModEffects.registerEffects();
        ModItems.registerModItems();
        ModDamageTypes.initialize();
        GoldenPanItem.registerCallbacks();
        GloriousMasksSounds.initialize();
        ModEntities.registerModEntities();
        ModEntityTypes.registerModEntities();
        ModBlocks.registerModBlocks();
        RegisterGloriousMasksItems.registerPaleItems();
        Thrill.registerAttackCallback();
        Lockout.registerAttackCallback();
        ModParticles.registerParticles();

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUuid();
            MaskAbilities.clearPlayerData(id);
            ActorManager.offScriptActive.remove(id);
            ActorManager.actorSneakTicks.remove(id);
            ActorManager.lastDamageTicks.remove(id);
            ActorManager.offScriptCooldowns.remove(id);
            ActorManager.sympathyInProgress.remove(id);
            ActorManager.offScriptAddedInvis.remove(id);
        });

        EnchantmentEvents.ALLOW_ENCHANTING.register(
                (enchantment, target, context) -> {
                    if ((target.isOf(ModItems.CIEMSWORD)
                            || target.isOf(ModItems.ABSOLVEMENT))
                            && enchantment.matchesId(Identifier.ofVanilla("knockback"))) {
                        return TriState.FALSE;
                    }

                    return TriState.DEFAULT;
                }
        );

        ServerTickEvents.END_SERVER_TICK.register(NullManager::tick);


        EntitySleepEvents.STOP_SLEEPING.register((entity, sleepingPos) -> {
            if (entity instanceof ServerPlayerEntity player) {
                NullManager.onWakeUp(player);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                UUID id = player.getUuid();
                boolean wearingPaleSet = MaskAbilities.isWearingFullPaleArmor(player);

                if (wearingPaleSet && !player.hasStatusEffect(ModEffects.ACTOR)) {
                    player.addStatusEffect(new StatusEffectInstance(
                            ModEffects.ACTOR,
                            -1,
                            0,
                            false,
                            false,
                            true
                    ));
                } else if (!wearingPaleSet && player.hasStatusEffect(ModEffects.ACTOR)) {
                    player.removeStatusEffect(ModEffects.ACTOR);
                    ActorManager.offScriptActive.remove(id);
                    ActorManager.actorSneakTicks.remove(id);
                    ActorManager.offScriptCooldowns.remove(id);
                    ActorManager.lastDamageTicks.remove(id);
                    ActorManager.offScriptAddedInvis.remove(id);
                }

                if (player.hasStatusEffect(ModEffects.ACTOR)) {
                    int cooldown = ActorManager.offScriptCooldowns.getOrDefault(id, 0);
                    if (cooldown > 0) {
                        ActorManager.offScriptCooldowns.put(id, cooldown - 1);
                    }

                    if (ActorManager.offScriptActive.contains(id)) {
                        if (!player.hasStatusEffect(StatusEffects.INVISIBILITY)) {
                            ActorManager.offScriptActive.remove(id);
                            ActorManager.offScriptAddedInvis.remove(id);
                            player.removeStatusEffect(ModEffects.OFF_SCRIPT);
                        } else if (!player.hasStatusEffect(ModEffects.OFF_SCRIPT)) {
                            ActorManager.offScriptActive.remove(id);
                            if (ActorManager.offScriptAddedInvis.remove(id)) {
                                player.removeStatusEffect(StatusEffects.INVISIBILITY);
                            }
                        }
                    }

                    int currentCooldown = ActorManager.offScriptCooldowns.getOrDefault(id, 0);
                    if (currentCooldown <= 0 && !ActorManager.offScriptActive.contains(id)) {
                        long lastDamage = ActorManager.lastDamageTicks.getOrDefault(id, 0L);
                        boolean inCombat = lastDamage > 0L && (long) server.getTicks() - lastDamage <= 100L;

                        if (player.isSneaking() && inCombat) {
                            int sneakTicks = ActorManager.actorSneakTicks.merge(id, 1, Integer::sum);
                            if (sneakTicks >= 40) {
                                ActorManager.offScriptActive.add(id);
                                ActorManager.actorSneakTicks.remove(id);
                                ActorManager.offScriptCooldowns.put(id, 1200);
                                if (!player.hasStatusEffect(StatusEffects.INVISIBILITY)) {
                                    player.addStatusEffect(new StatusEffectInstance(
                                            StatusEffects.INVISIBILITY,
                                            100,
                                            0,
                                            false,
                                            false,
                                            false
                                    ));
                                    ActorManager.offScriptAddedInvis.add(id);
                                }
                                player.addStatusEffect(new StatusEffectInstance(
                                        ModEffects.OFF_SCRIPT,
                                        100,
                                        0,
                                        false,
                                        false,
                                        true
                                ));
                                StatusEffectInstance flagEffect = player.getStatusEffect(ModEffects.OFF_SCRIPT);
                                if (flagEffect != null) {
                                    EntityStatusEffectS2CPacket flagPacket = new EntityStatusEffectS2CPacket(player.getId(), flagEffect, false);
                                    for (ServerPlayerEntity tracker : PlayerLookup.tracking(player)) {
                                        tracker.networkHandler.sendPacket(flagPacket);
                                    }
                                }
                            }
                        } else {
                            ActorManager.actorSneakTicks.remove(id);
                        }
                    }
                }
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<ServerPlayerEntity> allPlayers = server.getPlayerManager().getPlayerList();
            Set<UUID> shouldHaveEffect = new HashSet<>();

            Registry<Enchantment> enchantmentRegistry = server.getRegistryManager()
                    .get(RegistryKeys.ENCHANTMENT);
            Optional<RegistryEntry.Reference<Enchantment>> stuntDoubleEntry = enchantmentRegistry
                    .getEntry(ModEnchantments.STUNT_DOUBLE);

            for (ServerPlayerEntity player : allPlayers) {
                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
                if (helmet.isOf(ModItems.PALE_HELMET)
                        && stuntDoubleEntry.isPresent()
                        && EnchantmentHelper.getLevel(stuntDoubleEntry.get(), helmet) > 0) {
                    Vec3d pos = player.getPos();

                    for (ServerPlayerEntity nearby : allPlayers) {
                        if (nearby.getWorld() == player.getWorld() && nearby.squaredDistanceTo(pos) <= 225.0) {
                            shouldHaveEffect.add(nearby.getUuid());
                        }
                    }
                }
            }
            for (ServerPlayerEntity player : allPlayers) {
                boolean has = player.hasStatusEffect(ModEffects.STUNT_DOUBLE);
                boolean should = shouldHaveEffect.contains(player.getUuid());
                if (should && !has) {
                    player.addStatusEffect(new StatusEffectInstance(
                            ModEffects.STUNT_DOUBLE,
                            -1,
                            0,
                            false,
                            false,
                            true
                    ));
                } else if (!should && has) {
                    player.removeStatusEffect(ModEffects.STUNT_DOUBLE);
                }
            }
        });
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isOf(Items.AMETHYST_SHARD)) {
                BlockPos pos = hitResult.getBlockPos();
                BlockState state = world.getBlockState(pos);
                if (state.isOf(ModBlocks.CHISELED_PALE_STEEL_BLOCK)) {
                    if (!world.isClient) {
                        world.setBlockState(
                                pos,
                                ModBlocks.CRIMPED_CHISELED_PALE_STEEL_BLOCK.getDefaultState()
                        );
                        if (!player.isCreative()) {
                            stack.decrement(1);
                        }
                    }
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });

        LOGGER.info("Starting The 9/5");

        //MIT License

        //Thank you, Ego, for giving me permission to port Masks N Glory to 1.21.1!
        //All credits for most of the assets in this port go to Ego.
        //https://github.com/VainnGlory

        //Copyright (c) 2025 Jayden Deason

        //Permission is hereby granted, free of charge, to any person obtaining a copy
        //of this software and associated documentation files (the "Software"), to deal
        //in the Software without restriction, including without limitation the rights
        //to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
        //copies of the Software, and to permit persons to whom the Software is
        //furnished to do so, subject to the following conditions:

        //The above copyright notice and this permission notice shall be included in all
        //copies or substantial portions of the Software.

        //THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
        //IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
        //FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
        //AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
        // LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
        //OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
        //SOFTWARE.
    }
}