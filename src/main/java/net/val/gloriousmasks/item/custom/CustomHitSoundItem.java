package net.val.gloriousmasks.item.custom;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public interface CustomHitSoundItem {
    void playHitSound(PlayerEntity player);

    float getMiningSpeedMultiplier(ItemStack stack, BlockState state);
}
