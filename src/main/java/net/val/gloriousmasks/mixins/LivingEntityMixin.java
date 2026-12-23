package net.val.gloriousmasks.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.val.gloriousmasks.effect.ModEffects;
import net.val.gloriousmasks.util.ActorManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Objects;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    public LivingEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }


    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void masksnglory$seizedPreventJump(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasStatusEffect(ModEffects.LOCKOUT)) {
            ci.cancel();
        }
    }
    @Inject(method = "damage", at = @At("TAIL"))
    private void masksnglory$actorSympathyAndTracking(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.getWorld().isClient) return;
        if (!cir.getReturnValue()) return;
        if (!(entity instanceof ServerPlayerEntity player)) return;
        if (!player.hasStatusEffect(ModEffects.ACTOR)) return;

        ServerWorld world = player.getServerWorld();
        ActorManager.lastDamageTicks.put(player.getUuid(), (long) Objects.requireNonNull(player.getServer()).getTicks());

        if (amount <= 4.0f) return;
        if (ActorManager.sympathyInProgress.contains(player.getUuid())) return;

        Vec3d pos = player.getPos();
        LivingEntity attacker = source.getAttacker() instanceof LivingEntity l ? l : null;

        ActorManager.sympathyInProgress.add(player.getUuid());
        int watcherCount = 0;
        for (PlayerEntity nearby : world.getPlayers()) {
            if (nearby == player) continue;
            if (nearby.equals(attacker)) continue;
            if (nearby.squaredDistanceTo(pos) > 400.0) continue;

            Vec3d eyePos = nearby.getEyePos();
            Vec3d targetEye = player.getEyePos();
            RaycastContext rayCtx = new RaycastContext(eyePos, targetEye, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, nearby);
            BlockHitResult result = world.raycast(rayCtx);
            if (result.getType() == HitResult.Type.BLOCK) continue;

            float maxActorDamage = Math.min(amount * 0.08f, 19.0f);
            nearby.damage(world.getDamageSources().generic(), maxActorDamage);
            watcherCount++;
            if (watcherCount >= 5) break;
        }
        ActorManager.sympathyInProgress.remove(player.getUuid());
    }


    @Shadow public abstract Map<StatusEffect, StatusEffectInstance> getActiveStatusEffects();

}