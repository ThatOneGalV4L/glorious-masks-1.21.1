package net.val.gloriousmasks.item.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.val.gloriousmasks.item.ModItems;

public class NullItem extends Item {

    public NullItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        boolean nullSeeds = false;
        if (!world.isClient && user instanceof PlayerEntity player) {
            nullSeeds = player.getOffHandStack().isOf(ModItems.NULL)
                    && player.getMainHandStack().isOf(Items.WHEAT_SEEDS);
        }
        ItemStack result = super.finishUsing(stack, world, user);
        if (!world.isClient && nullSeeds && user instanceof PlayerEntity player) {
            ItemStack mainhand = player.getMainHandStack();
            if (mainhand.isOf(Items.WHEAT_SEEDS)) {
                int count = mainhand.getCount();
                player.setStackInHand(
                        Hand.MAIN_HAND,
                        new ItemStack(ModItems.NULL, count)
                );
            }
        }

        return result;
    }
}