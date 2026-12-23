package net.val.gloriousmasks.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;
import net.val.gloriousmasks.item.custom.AbsolvementItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class AbsorptionBypassMixin extends Entity {

    public AbsorptionBypassMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @WrapOperation(
            method = "damage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"
            )
    )
    private void mask$modKillSource(
            LivingEntity instance,
            DamageSource source,
            float amount,
            Operation<Void> original
    ) {
        boolean bypassAbsorption = AbsolvementItem.bypassesAbsorption(source);
        float absorption = instance.getAbsorptionAmount();

        if (bypassAbsorption) {
            instance.setAbsorptionAmount(0.0F);
        }

        original.call(instance, source, amount);

        if (bypassAbsorption) {
            instance.setAbsorptionAmount(absorption);
        }
    }
}