package net.val.gloriousmasks.mixins;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.val.gloriousmasks.effect.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class StuntDoubleMixin {

    @Inject(method = "tryUseTotem", at = @At("HEAD"), cancellable = true)
    private void masksnglory$disableTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.hasStatusEffect(ModEffects.STUNT_DOUBLE)) {
            cir.setReturnValue(false);
        }
    }
}