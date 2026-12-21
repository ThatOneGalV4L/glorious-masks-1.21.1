package net.val.gloriousmasks.mixins;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.val.gloriousmasks.util.MaskAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class EffectMixin {

    @ModifyVariable(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"), argsOnly = true)
    private StatusEffectInstance masksnglory$paleBoost(StatusEffectInstance effect) {
        if (!((Object) this instanceof PlayerEntity player)) return effect;
        if (!MaskAbilities.isWearingFullPaleArmor(player)) return effect;
        return new StatusEffectInstance(effect.getEffectType(), effect.getDuration(), Math.min(effect.getAmplifier() + 1, 255),
                effect.isAmbient(), effect.shouldShowParticles(), effect.shouldShowIcon());
    }
}