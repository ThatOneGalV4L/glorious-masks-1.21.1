package net.val.gloriousmasks.mixins;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.val.gloriousmasks.item.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class CanConsumeMixin {

    @Inject(method = "canConsume", at = @At("HEAD"), cancellable = true)
    private void masksnglory$togCanConsume(boolean ignoreHunger, CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.TOG_MASK)) {
            cir.setReturnValue(true);
        }
    }
}