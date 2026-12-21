package net.val.gloriousmasks.item.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import net.val.gloriousmasks.util.MaskAbilities;
import net.val.gloriousmasks.util.ModRarities;

public class ModArmorItem extends ArmorItem {
    private final ModRarities rarity;

    public ModArmorItem(RegistryEntry<ArmorMaterial> material, Type type, Settings settings, ModRarities rarity) {
        super(material, type, settings);
        this.rarity = rarity;
    }

    @Override
    public Text getName(ItemStack stack) {
        Text baseName = super.getName(stack);
        return baseName.copy().setStyle(Style.EMPTY.withColor(rarity.color));
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!world.isClient() && entity instanceof PlayerEntity player) {
            ItemStack helmet = player.getInventory().getArmorStack(3);
            if (helmet == stack) {
                MaskAbilities.tick(player);
            }
        }
        super.inventoryTick(stack, world, entity, slot, selected);
    }
}