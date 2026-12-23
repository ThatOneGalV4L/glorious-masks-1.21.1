package net.val.gloriousmasks.mixins;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import net.val.gloriousmasks.item.ModItems;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BipedEntityModel.class)
public abstract class TwoHandedWeaponPoseMixin<T extends LivingEntity> {
    @Shadow
    @Final
    public ModelPart head;

    @Shadow
    public BipedEntityModel.ArmPose rightArmPose;

    @Shadow
    public BipedEntityModel.ArmPose leftArmPose;

    @Inject(
            method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",
            at = @At("HEAD")
    )
    private void gloriousMasks$poseTwoHandedWeapons(
            T entity,
            float limbAngle,
            float limbDistance,
            float animationProgress,
            float headYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        if (!(entity instanceof PlayerEntity)
//                || entity.handSwinging
                || entity.isSleeping()
                || entity.hasVehicle()) {
            return;
        }

        boolean CiemSword = entity.getMainHandStack().isOf(ModItems.CIEMSWORD) || entity.getMainHandStack().isOf(ModItems.CIEMSHEATHED);
        boolean EmptyOffhand = entity.getOffHandStack().isEmpty();

        if (!CiemSword || !EmptyOffhand) {
            return;
        }
        if (entity.getMainArm() == Arm.RIGHT) {
            rightArmPose = BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
            leftArmPose = BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
        } else {
            leftArmPose = BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
            rightArmPose = BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
        }
    }
}