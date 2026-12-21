
package net.val.gloriousmasks.util;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.val.gloriousmasks.enchantments.ModEnchantments;
import net.val.gloriousmasks.item.ModItems;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Thrill {

    private static final Map<UUID, Integer> comboCount = new HashMap<>();
    private static final Map<UUID, Long> lastHitTime = new HashMap<>();

    private static final long COMBO_TIMEOUT_MS = 2000;
    private static final int MAX_COMBO = 8;
    private static final int HEAL_START_COMBO = 2;
    private static final float MAX_BONUS_DAMAGE = 1.5f;
    private static final float MAX_BONUS_HEAL = 1.5f;

    private static int getCombo(PlayerEntity player) {
        return comboCount.getOrDefault(player.getUuid(), 0);
    }

    private static void incrementCombo(PlayerEntity player) {
        UUID playerId = player.getUuid();
        long currentTime = System.currentTimeMillis();

        Long lastHit = lastHitTime.get(playerId);

        if (lastHit != null && (currentTime - lastHit) > COMBO_TIMEOUT_MS) {
            comboCount.put(playerId, 0);
        }

        int currentCombo = comboCount.getOrDefault(playerId, 0);

        comboCount.put(playerId, Math.min(currentCombo + 1, MAX_COMBO));
        lastHitTime.put(playerId, currentTime);
    }

    private static float calculateBonusDamage(int combo) {
        float progress = Math.min((float) combo / MAX_COMBO, 1.0f);
        return MAX_BONUS_DAMAGE * progress;
    }

    private static float calculateHealAmount(int combo) {
        if (combo < HEAL_START_COMBO) {
            return 0f;
        }

        float progress = (float) (combo - HEAL_START_COMBO)
                / (MAX_COMBO - HEAL_START_COMBO);

        return MAX_BONUS_HEAL * progress;
    }

    public static void registerAttackCallback() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {

            if (hand != Hand.MAIN_HAND || world.isClient
                    || !(entity instanceof LivingEntity target)) {
                return ActionResult.PASS;
            }

            ItemStack weapon = player.getMainHandStack();

            if (!(world instanceof ServerWorld serverWorld)) {
                return ActionResult.PASS;
            }

            RegistryEntry<Enchantment> serial = serverWorld.getRegistryManager()
                    .get(RegistryKeys.ENCHANTMENT)
                    .getEntry(ModEnchantments.THRILL)
                    .orElse(null);

            if (serial == null) {
                return ActionResult.PASS;
            }

            int level = EnchantmentHelper.getLevel(serial, weapon);
            float cooldown = player.getAttackCooldownProgress(0.0f);

            if (level > 0 && cooldown >= 0.85f) {

                incrementCombo(player);

                int combo = getCombo(player);

                float bonusDamage = calculateBonusDamage(combo);
                float healAmount = calculateHealAmount(combo);

                serverWorld.getServer().execute(() -> {

                    if (!target.isAlive()) {
                        return;
                    }

                    if (bonusDamage > 0) {
                        target.hurtTime = 0;
                        target.timeUntilRegen = 0;
                        target.damage(
                                player.getDamageSources().playerAttack(player),
                                bonusDamage
                        );
                    }

                    if (healAmount > 0) {
                        player.heal(healAmount);
                    }
                });
            }

            return ActionResult.PASS;
        });
    }
}
