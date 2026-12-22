
package net.val.gloriousmasks.util;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.val.gloriousmasks.effect.ModEffects;
import net.val.gloriousmasks.enchantments.ModEnchantments;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Lockout {
    private static final Map<UUID, Integer> hitCount = new HashMap<>();
    private static final Map<UUID, Long> lastHitTime = new HashMap<>();
    private static final long HIT_TIMEOUT_MS = 2000;
    private static final int HITS_REQUIRED = 6;
    private static final int EFFECT_DURATION = 150;
    private static int getHitCount(UUID id) {
        return hitCount.getOrDefault(id, 0);
    }
    public static void registerAttackCallback() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (hand != Hand.MAIN_HAND || world.isClient) {
                return ActionResult.PASS;
            }
            if (!(entity instanceof LivingEntity target)) {
                return ActionResult.PASS;
            }
            if (!(world instanceof ServerWorld serverWorld)) {
                return ActionResult.PASS;
            }
            ItemStack weapon = player.getMainHandStack();
            RegistryEntry<Enchantment> lockout = serverWorld.getRegistryManager()
                    .get(RegistryKeys.ENCHANTMENT)
                    .getEntry(ModEnchantments.LOCKOUT)
                    .orElse(null);
            float cooldown = player.getAttackCooldownProgress(0.0f);
            if (lockout == null || EnchantmentHelper.getLevel(lockout, weapon) <= 0 || cooldown <= 0.85f) {
                return ActionResult.PASS;
            }
            UUID id = player.getUuid();
            long now = System.currentTimeMillis();
            Long lastHit = lastHitTime.get(id);
            if (lastHit != null && (now - lastHit) > HIT_TIMEOUT_MS) {
                hitCount.put(id, 0);
            }
            int count = getHitCount(id) + 1;
            lastHitTime.put(id, now);
            if (count >= HITS_REQUIRED) {
                hitCount.put(id, 0);
                target.addStatusEffect(new StatusEffectInstance(
                        ModEffects.LOCKOUT,
                        EFFECT_DURATION,
                        0,
                        false,
                        true,
                        true
                ));
            } else {
                hitCount.put(id, count);
            }
            return ActionResult.PASS;
        });
    }
}
