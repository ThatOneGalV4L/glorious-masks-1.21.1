package net.val.gloriousmasks.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.random.Random;
import net.val.gloriousmasks.effect.ModEffects;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class NullManager {

    private static final Map<UUID, Integer> nullTicks = new HashMap<>();


    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();



            if (!player.hasStatusEffect(ModEffects.NULL_EFFECT)) {
                nullTicks.remove(id);
                continue;
            }

            int prev = nullTicks.getOrDefault(id, 0);
            int curr = prev + 1;
            nullTicks.put(id, curr);
            int interval = 1200;
            if (curr % interval == 0) {

                long seed = player.getUuid().getLeastSignificantBits() ^ ((long) curr * 6364136223846793005L);
                Random rng = Random.create(seed);
                double nx = player.getX() + (rng.nextDouble() * 2.0 - 1.0) * 2;
                double nz = player.getZ() + (rng.nextDouble() * 2.0 - 1.0) * 2;
                player.teleport(
                        (ServerWorld) player.getWorld(),
                        nx, player.getY(), nz,
                        new HashSet<>(), player.getYaw(), player.getPitch()
                );
            }
        }
    }

    public static void onWakeUp(ServerPlayerEntity player) {
        nullTicks.remove(player.getUuid());
        player.removeStatusEffect(ModEffects.NULL_EFFECT);
    }
}