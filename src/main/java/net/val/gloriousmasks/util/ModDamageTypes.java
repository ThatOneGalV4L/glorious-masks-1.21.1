package net.val.gloriousmasks.util;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.val.gloriousmasks.GloriousMasks;

import static net.val.gloriousmasks.GloriousMasks.MOD_ID;

public class ModDamageTypes {

    public static final RegistryKey<DamageType> PAN_DAMAGE =
            RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(MOD_ID, "pan"));
    public static final RegistryKey<DamageType> RUSTED_DAMAGE =
            RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(MOD_ID, "rusted"));

    public static DamageSource pan(LivingEntity attacker, LivingEntity target) {
        return target.getDamageSources().create(PAN_DAMAGE, attacker, attacker);
    }

    public static DamageSource rusted(LivingEntity attacker, LivingEntity target) {
        return target.getDamageSources().create(RUSTED_DAMAGE, attacker, attacker);
    }
    public static void initialize() {
        GloriousMasks.LOGGER.info("Registered Player's Souls");
    }
}