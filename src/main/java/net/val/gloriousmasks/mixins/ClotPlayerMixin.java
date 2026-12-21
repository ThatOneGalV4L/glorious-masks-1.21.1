package net.val.gloriousmasks.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.HungerManager;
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