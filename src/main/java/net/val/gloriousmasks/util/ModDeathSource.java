package net.val.gloriousmasks.util;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

public interface ModDeathSource {
    DamageSource getKillSource(LivingEntity attacker, LivingEntity target);
}
