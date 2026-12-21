package net.val.gloriousmasks.util;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.val.gloriousmasks.item.custom.GoldenPanItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Reverb {
    private static final Map<UUID, List<Echo>> echoes = new HashMap<>();
    private static final Map<UUID, Integer> barrages = new HashMap<>();

    private static class Echo {
        LivingEntity target;
        float damage;
        float fall;
        int endTick;
        float perBurst;

        Echo(LivingEntity target, float damage, float fall, int endTick) {
            this.target = target;
            this.damage = damage;
            this.fall = fall;
            this.endTick = endTick;
        }
    }

    public static void mark(ServerPlayerEntity player, LivingEntity target, float damage, float fall) {
        int endTick = player.getServer().getTicks() + 300;
        List<Echo> list = echoes.computeIfAbsent(player.getUuid(), id -> new ArrayList<>());
        Echo echo = null;
        for (Echo e : list) {
            if (e.target == target) {
                echo = e;
            }
        }
        if (echo != null) {
            echo.damage += damage;
            echo.fall = Math.max(echo.fall, fall);
            echo.endTick = endTick;
        } else {
            list.add(new Echo(target, damage, fall, endTick));
        }

        ServerWorld world = (ServerWorld) target.getWorld();
        world.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 1.5f, 0.7f);
        world.spawnParticles(ParticleTypes.SCULK_CHARGE_POP, target.getX(), target.getBodyY(0.5), target.getZ(), 14, 0.4, 0.5, 0.4, 0.02);
    }

    public static boolean hasMarks(PlayerEntity player) {
        List<Echo> list = echoes.get(player.getUuid());
        return list != null && !list.isEmpty();
    }

    private static boolean canReach(ServerPlayerEntity player, Echo echo) {
        return echo.target.isAlive() && !echo.target.isRemoved() && echo.target.getWorld() == player.getWorld() && echo.target.squaredDistanceTo(player) <= 2304.0;
    }

    private static void hit(ServerPlayerEntity player, LivingEntity target, float damage) {
        target.hurtTime = 0;
        target.timeUntilRegen = 0;
        target.damage(ModDamageTypes.pan(player, target), damage);
    }

    public static boolean releaseAll(ServerPlayerEntity player) {
        List<Echo> list = echoes.get(player.getUuid());
        if (list == null || list.isEmpty()) return false;
        ServerWorld world = player.getServerWorld();
        boolean released = false;

        Iterator<Echo> iterator = list.iterator();
        while (iterator.hasNext()) {
            Echo echo = iterator.next();
            if (!canReach(player, echo)) continue;
            iterator.remove();
            released = true;
            LivingEntity target = echo.target;

            hit(player, target, echo.damage);
            ItemStack weapon = player.getMainHandStack();
            if (weapon.getItem() instanceof GoldenPanItem) {
                int currentDents = GoldenPanItem.getDents(weapon);
                if (currentDents < GoldenPanItem.MAX_DENTS) {
                    GoldenPanItem.setDents(weapon, currentDents + 1);
                }
                GoldenPanItem.setLastRepairTick(weapon, world.getTime());
            }

            Vec3d away = new Vec3d(target.getX() - player.getX(), 0.0, target.getZ() - player.getZ());
            if (away.lengthSquared() > 1.0E-4) {
                away = away.normalize();
            } else {
                away = new Vec3d(1.0, 0.0, 0.0);
            }
            target.setVelocity(away.x * 1.2, 0.45, away.z * 1.2);
            target.velocityModified = true;
            GoldenPanItem.reverbImpact(player, target, world, echo.damage, echo.fall);
        }

        if (list.isEmpty()) {
            echoes.remove(player.getUuid());
        }
        return released;
    }

    public static void startBarrage(ServerPlayerEntity player) {
        List<Echo> list = echoes.get(player.getUuid());
        if (list == null || list.isEmpty()) return;
        for (Echo echo : list) {
            echo.perBurst = echo.damage / 8;
        }
        barrages.put(player.getUuid(), 0);
        player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.5f, 0.6f);
    }

    public static boolean tickBarrage(ServerPlayerEntity player, int useTicks) {
        Integer bursts = barrages.get(player.getUuid());
        if (bursts == null) return false;
        List<Echo> list = echoes.get(player.getUuid());
        if (bursts >= 8 || list == null || list.isEmpty()) {
            stopBarrage(player);
            return false;
        }
        if (useTicks % 4 != 0) return true;

        ServerWorld world = player.getServerWorld();
        Iterator<Echo> iterator = list.iterator();
        while (iterator.hasNext()) {
            Echo echo = iterator.next();
            if (!canReach(player, echo)) continue;
            LivingEntity target = echo.target;

            float f = Math.min(echo.perBurst, echo.damage);
            hit(player, target, f);
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
            target.setVelocity(Math.cos(angle) * 0.45, 0.2, Math.sin(angle) * 0.45);
            target.velocityModified = true;
            world.spawnParticles(ParticleTypes.SCULK_CHARGE_POP, target.getX(), target.getBodyY(0.5), target.getZ(), 6, 0.3, 0.4, 0.3, 0.05);
            world.playSound(null, target.getX(), target.getY(), target.getZ(), GloriousMasksSounds.ITEM_PAN_HIT, SoundCategory.PLAYERS, 0.7f, 0.8f + bursts * 0.08f);
            echo.damage -= f;
            if (echo.damage <= 0.01f) {
                iterator.remove();
            }
        }

        if (list.isEmpty()) {
            echoes.remove(player.getUuid());
        }
        int nextBurst = bursts + 1;
        barrages.put(player.getUuid(), nextBurst);
        boolean keepGoing = nextBurst < 8 && hasMarks(player);
        if (!keepGoing) {
            stopBarrage(player);
        }
        return keepGoing;
    }

    public static void stopBarrage(PlayerEntity player) {
        barrages.remove(player.getUuid());
    }

    public static void registerCallbacks() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int now = server.getTicks();
            Iterator<Map.Entry<UUID, List<Echo>>> players = echoes.entrySet().iterator();
            while (players.hasNext()) {
                Map.Entry<UUID, List<Echo>> entry = players.next();
                boolean online = server.getPlayerManager().getPlayer(entry.getKey()) != null;
                Iterator<Echo> iterator = entry.getValue().iterator();
                while (iterator.hasNext()) {
                    Echo echo = iterator.next();
                    LivingEntity target = echo.target;
                    if (!online || now >= echo.endTick || !target.isAlive() || target.isRemoved()) {
                        if (online && now >= echo.endTick && target.isAlive() && target.getWorld() instanceof ServerWorld world) {
                            world.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.PLAYERS, 0.8f, 0.6f);
                        }
                        iterator.remove();
                    } else if (now % 10 == 0 && target.getWorld() instanceof ServerWorld world) {
                        world.spawnParticles(ParticleTypes.SCULK_CHARGE_POP, target.getX(), target.getBodyY(0.6), target.getZ(), 2, 0.3, 0.4, 0.3, 0.0);
                    }
                }
                if (entry.getValue().isEmpty()) {
                    players.remove();
                    barrages.remove(entry.getKey());
                }
            }
        });
    }

}
