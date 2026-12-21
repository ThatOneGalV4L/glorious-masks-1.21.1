
package net.val.gloriousmasks.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class ModEffects {

    public static RegistryEntry<StatusEffect> ACTOR;
    public static RegistryEntry<StatusEffect> OFF_SCRIPT;
    public static RegistryEntry<StatusEffect> STUNT_DOUBLE;
    public static RegistryEntry<StatusEffect> LOCKOUT;
    public static RegistryEntry<StatusEffect> CLOT;
    public static RegistryEntry<StatusEffect> NULL_EFFECT;


    public static void registerEffects() {
        ACTOR = Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("glorious-masks", "actor"), new ActorEffect());
        OFF_SCRIPT = Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("glorious-masks", "off_script"), new OffScriptEffect());
        STUNT_DOUBLE = Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("glorious-masks", "stunt_double"), new StuntDoubleEffect());
        CLOT = Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("glorious-masks", "clot"), new ClotEffect());
        LOCKOUT = Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("glorious-masks", "lockout"), new LockoutEffect());
        NULL_EFFECT = Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("glorious-masks", "null_effect"), new NullEffect());

    }
}
