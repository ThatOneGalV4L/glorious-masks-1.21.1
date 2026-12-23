package net.val.gloriousmasks.mixins;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;
import net.val.gloriousmasks.item.ModItems;
import net.val.gloriousmasks.util.ActorManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity {

    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    private void masksnglory$offScriptProjectileImmunity(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (!self.getWorld().isClient && ActorManager.offScriptActive.contains(self.getUuid())) {
            if (source.isIn(DamageTypeTags.IS_PROJECTILE)) {
                cir.setReturnValue(true);
            }
        }
    }
    @Inject(method = "disableShield", at = @At("HEAD"))
    private void gloriousmasks$disableSheathe(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getMainHandStack().isOf(ModItems.CIEMSHEATHE)
                || player.getOffHandStack().isOf(ModItems.CIEMSHEATHE)) {
            player.getItemCooldownManager().set(ModItems.CIEMSHEATHE, 100);
        }
    }
}