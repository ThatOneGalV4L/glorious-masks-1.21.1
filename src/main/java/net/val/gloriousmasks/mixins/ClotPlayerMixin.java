package net.val.gloriousmasks.mixins;

import net.minecraft.entity.player.PlayerEntity;
import net.val.gloriousmasks.effect.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class ClotPlayerMixin {

    @Inject(
            method = "canFoodHeal",
            at = @At("HEAD"),
            cancellable = true
    )
    private void masksnglory$clotBlocksRegen(CallbackInfoReturnable<Boolean> cir) {
        if (((PlayerEntity) (Object) this).hasStatusEffect(ModEffects.CLOT)) {
            cir.setReturnValue(false);
        }
    }
}