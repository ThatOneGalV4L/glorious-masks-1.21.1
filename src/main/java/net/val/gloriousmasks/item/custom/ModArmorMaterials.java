package net.val.gloriousmasks.item.custom;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.val.gloriousmasks.GloriousMasks;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class ModArmorMaterials {

    public static final RegistryEntry<ArmorMaterial> TSHARD = register(
            "tshard",
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.HELMET, 2);
            }),
            19,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            2.0F,
            0.1F,

            () -> Ingredient.ofItems(Items.GOLD_BLOCK)
    );

    public static final RegistryEntry<ArmorMaterial> RUSTED = register(
            "rust",
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.HELMET, 3);
                map.put(ArmorItem.Type.CHESTPLATE, 8);
                map.put(ArmorItem.Type.LEGGINGS, 6);
                map.put(ArmorItem.Type.BOOTS, 3);}),
            25,
            Registries.SOUND_EVENT.getEntry(SoundEvents.BLOCK_CHAIN_BREAK),
            1.0F,
            0.02F,
            () -> Ingredient.ofItems(Items.GOLD_BLOCK)
    );

    private static RegistryEntry<ArmorMaterial> register(
            String name,
            EnumMap<ArmorItem.Type, Integer> defense,
            int enchantability,
            RegistryEntry<SoundEvent> equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient
    ) {
        List<ArmorMaterial.Layer> layers = List.of(
                new ArmorMaterial.Layer(Identifier.of(GloriousMasks.MOD_ID, name))
        );
        ArmorMaterial material = new ArmorMaterial(
                defense,
                enchantability,
                equipSound,
                repairIngredient,
                layers,
                toughness,
                knockbackResistance
        );
        return Registry.registerReference(
                Registries.ARMOR_MATERIAL,
                Identifier.of(GloriousMasks.MOD_ID, name),
                material
        );
    }
}