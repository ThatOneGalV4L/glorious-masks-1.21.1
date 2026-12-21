package net.val.gloriousmasks.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModEnchantments {
    public static final RegistryKey<Enchantment> HOME_RUN = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of("glorious-masks", "home_run")
    );
    public static final RegistryKey<Enchantment> REVERB = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of("glorious-masks", "reverb")
    );
    public static final RegistryKey<Enchantment> SKULL = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of("glorious-masks", "skull_breaker")
    );
    public static final RegistryKey<Enchantment> CHEF = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of("glorious-masks", "chef")
    );
    public static final RegistryKey<Enchantment> THRILL = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of("glorious-masks", "thrill")
    );
    public static final RegistryKey<Enchantment> LOCKOUT = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of("glorious-masks", "lockout")
    );
    public static final RegistryKey<Enchantment> STUNT_DOUBLE = RegistryKey.of(
            RegistryKeys.ENCHANTMENT,
            Identifier.of("glorious-masks", "stunt_double")
    );
}