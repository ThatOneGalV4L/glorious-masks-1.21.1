package net.val.gloriousmasks.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.val.gloriousmasks.item.ModItems;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class MaskAbilities {

    private static final Set<UUID> togWasEating = new HashSet<>();

    public static void clearPlayerData(UUID id) {
        togWasEating.remove(id);
    }

    public static void tick(PlayerEntity player) {
        boolean eating = player.isUsingItem() && player.getActiveItem().contains(DataComponentTypes.FOOD);
        if (player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.TOG_MASK)) {
            if (!eating && togWasEating.remove(player.getUuid())) {
                player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.REGENERATION, 100, 1, false, true, true));
                player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.ABSORPTION, 2400, 0, false, true, true));
            } else if (eating) {
                togWasEating.add(player.getUuid());
            }

        }
    }

    public static boolean isWearingFullPaleArmor(PlayerEntity player) {
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        ItemStack leggings = player.getEquippedStack(EquipmentSlot.LEGS);
        ItemStack boots = player.getEquippedStack(EquipmentSlot.FEET);

        return (helmet.isOf(ModItems.PALE_HELMET) || helmet.isOf(ModItems.TOG_MASK))
                && chest.isOf(ModItems.PALE_CHESTPLATE)
                && leggings.isOf(ModItems.PALE_LEGGINGS)
                && boots.isOf(ModItems.PALE_BOOTS);
    }
}