package net.val.gloriousmasks.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.val.gloriousmasks.entity.custom.PaleSteelCoinEntity;
import net.val.gloriousmasks.item.ModItems;

import java.util.*;

public class Parry {

    private static final int PARRY_WINDOW_TICKS = 10;
    private static final double SPEED_MULTIPLIER = 1.3;
    private static final Map<UUID, ParryData> pendingParries = new HashMap<>();

    private static final double PROJECTILE_PARRY_RANGE = 3.0;

    private static final int PAN_PARRY_WINDOW_TICKS = 20;
    private static final Map<UUID, Long> panParryWindows = new HashMap<>();
    private static final Map<UUID, Long> panParryCooldowns = new HashMap<>();

    private static final int ParryCooldown = 20;
    private static final int ParrySucceedCooldown = 10;
    private static final Map<UUID, Long> parryCooldowns = new HashMap<>();

//    private static boolean isOnCooldown(PlayerEntity player, World world) {
//        Long cooldownEnd = parryCooldowns.get(player.getUuid());
//        return cooldownEnd != null && world.getTime() < cooldownEnd;
//    }

    private static void setCooldown(PlayerEntity player, World world, int ticks) {
        parryCooldowns.put(player.getUuid(), world.getTime() + ticks);
    }

    public static void registerArrow(UUID playerId, PersistentProjectileEntity arrow, long fireTime) {
        pendingParries.put(playerId, new ParryData(arrow, fireTime));
    }

    public static boolean tryParry(PlayerEntity player, World world) {
//        if (isOnCooldown(player, world)) return false;

        UUID id = player.getUuid();
        ParryData data = pendingParries.remove(id);

        if (data == null || world.getTime() - data.fireTime > PARRY_WINDOW_TICKS || data.arrow.isRemoved()) {
            setCooldown(player, world, ParryCooldown);
            return false;
        }

        Vec3d vel = data.arrow.getVelocity();
        data.arrow.setVelocity(vel.multiply(SPEED_MULTIPLIER));
        data.arrow.setDamage(data.arrow.getDamage() * SPEED_MULTIPLIER);
        data.arrow.setCritical(true);
        data.arrow.velocityModified = true;

        playParryEffects(player, world);
        setCooldown(player, world, ParrySucceedCooldown);
        return true;
    }

    public static void activatePanParryWindow(UUID playerId, long currentTime) {
        panParryWindows.put(playerId, currentTime);
    }

    public static boolean tryProjectileParry(PlayerEntity player, World world) {
//        if (isOnCooldown(player, world)) return false;

        Vec3d lookVec = player.getRotationVec(1.0f);
        Vec3d eyePos = player.getEyePos();

        List<ProjectileEntity> nearby = world.getEntitiesByClass(
                ProjectileEntity.class,
                player.getBoundingBox().expand(PROJECTILE_PARRY_RANGE),
                e -> !e.isRemoved()
                        && e.getOwner() != player
                        && e.getVelocity().lengthSquared() > 0.01
        );

        if (nearby.isEmpty()) {
            setCooldown(player, world, ParryCooldown);
            return false;
        }

        ProjectileEntity closest = nearby.stream()
                .filter(e -> {
                    Vec3d toE = e.getPos().subtract(eyePos);
                    return toE.lengthSquared() > 0.001 && lookVec.dotProduct(toE.normalize()) >= 0.5;
                })
                .min(Comparator.comparingDouble(e -> e.squaredDistanceTo(player)))
                .orElse(null);

        if (closest == null) {
            setCooldown(player, world, ParryCooldown);
            return false;
        }

        Entity originalOwner = closest.getOwner();
        double boostedSpeed = closest.getVelocity().length() * SPEED_MULTIPLIER;

        if (originalOwner != null && !originalOwner.isRemoved()) {
            Vec3d toOwner = originalOwner.getPos()
                    .add(0, originalOwner.getHeight() / 2.0, 0)
                    .subtract(closest.getPos());

            if (toOwner.lengthSquared() > 0.001) {
                closest.setVelocity(toOwner.normalize().multiply(boostedSpeed));
            } else {
                closest.setVelocity(closest.getVelocity().negate().multiply(SPEED_MULTIPLIER));
            }
        } else {
            closest.setVelocity(closest.getVelocity().negate().multiply(SPEED_MULTIPLIER));
        }

        closest.velocityModified = true;

        if (!(closest instanceof PaleSteelCoinEntity)) {
            closest.setOwner(player);
        }

        if (closest instanceof PersistentProjectileEntity arrow) {
            arrow.setDamage(arrow.getDamage() * SPEED_MULTIPLIER);
            arrow.setCritical(true);
        }

        playParryEffects(player, world);
        setCooldown(player, world, ParrySucceedCooldown);
        return true;
    }

    private static void playParryEffects(PlayerEntity player, World world) {
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.6F, 1.4F);
    }

    private record ParryData(PersistentProjectileEntity arrow, long fireTime) {}
}