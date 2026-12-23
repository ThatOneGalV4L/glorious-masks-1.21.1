package net.val.gloriousmasks.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.val.gloriousmasks.GloriousMasks;
import net.val.gloriousmasks.item.custom.*;
import net.val.gloriousmasks.util.GloriousMasksSounds;
import net.val.gloriousmasks.util.ModRarities;

public class ModItems {
    public static final Item RUSTED = registerItem("pale_steel", new Item(new Item.Settings()));
    public static final Item BONE = registerItem("bone_alloy_ingot", new Item(new Item.Settings()));
    public static final Item RAWPALEINGOT = registerItem("unstable_pale_steel_ingot", new Item(new Item.Settings()));
    public static final Item NUGGET = registerItem("unstable_pale_steel_nugget", new NuggetItem(new Item.Settings()));
    public static final Item GILDEDINGOT = registerItem("gilded_ingot", new Item(new Item.Settings()));
    public static final Item ECHODUST = registerItem("echo_dust", new Item(new Item.Settings()));

    public static final Item NULL = registerItem("null", new NullItem(new Item.Settings().food(ModFoodComponents.NULL).rarity(Rarity.EPIC)));


    public static final Item TOG_MASK = registerItem("tog_mask",
            new ModArmorItem(ModArmorMaterials.TSHARD, ArmorItem.Type.HELMET, new Item.Settings().maxCount(1).fireproof().maxDamage(500), ModRarities.GOLDEN));

    public static final Item PALE_HELMET = registerItem("pale_helmet",
            new ModArmorItem(ModArmorMaterials.RUSTED, ArmorItem.Type.HELMET, new Item.Settings().maxCount(1).fireproof().maxDamage(500), ModRarities.PALE));
    public static final Item PALE_CHESTPLATE = registerItem("pale_chestplate",
            new ModArmorItem(ModArmorMaterials.RUSTED, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxCount(1).fireproof().maxDamage(500), ModRarities.PALE));
    public static final Item PALE_LEGGINGS = registerItem("pale_leggings",
            new ModArmorItem(ModArmorMaterials.RUSTED, ArmorItem.Type.LEGGINGS, new Item.Settings().maxCount(1).fireproof().maxDamage(500), ModRarities.PALE));
    public static final Item PALE_BOOTS = registerItem("pale_boots",
            new ModArmorItem(ModArmorMaterials.RUSTED, ArmorItem.Type.BOOTS, new Item.Settings().maxCount(1).fireproof().maxDamage(500), ModRarities.PALE));


    public static final Item RUSTED_SWORD = registerItem("bone_saber",
            new RustedSwordItem(ModToolMaterials.RUSTED, 3 , -2.2f, new Item.Settings().maxCount(1).fireproof(), ModRarities.BONE));
    public static final Item ABSOLVEMENT = registerItem("absolvement",
            new AbsolvementItem(ModToolMaterials.RUSTED, 3 , -2.2f, new Item.Settings().maxCount(1).fireproof(), ModRarities.NULL));
    public static final Item GOLDEN_PAN = registerItem("golden_pan",
            new GoldenPanItem(ModToolMaterials.RUSTED,0, -1.8f, new Item.Settings().maxCount(1).fireproof(), ModRarities.GOLDEN));
    public static final Item BONE_KNIFE = registerItem("bone_knife",
            new BoneKnifeItem(ModToolMaterials.RUSTED,1, -1.2f, new Item.Settings().maxCount(1).fireproof(), ModRarities.BONE));

    public static final Item CIEMSWORD = registerItem("ciemnosc",
            new CiemSwordItem(ModToolMaterials.RUSTED,3, -2.2f, new Item.Settings().maxCount(1).fireproof(), ModRarities.GOLDEN));
    public static final Item CIEMSHEATHED = registerItem("ciemnosc_sheathed",
            new CiemSheathedItem(ModToolMaterials.RUSTED,3, -2.2f, new Item.Settings().maxCount(1).fireproof(), ModRarities.GOLDEN));
    public static final Item CIEMSHEATHE = registerItem("sheathe",
            new CiemSheatheItem(ModToolMaterials.RUSTED,3, -2.2f, new Item.Settings().maxCount(1).fireproof(), ModRarities.GOLDEN));


    public static final Item PALE_STEEL_COIN = registerItem("pale_steel_coin",
            new PaleSteelCoinItem(new Item.Settings().maxCount(4), ModRarities.PALE));

    public static final Item PALE_TEMPLATE = PaleTemplateItem.createPaleUpgrade();


    public static final Item CHEERS = registerItem("cheers_music_disc",
            new Item(new Item.Settings().jukeboxPlayable(GloriousMasksSounds.CHEERS_KEY).maxCount(1)));



    private static void addItemsToIngredientItemGroup(FabricItemGroupEntries entries) {
        entries.add(RUSTED);
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(GloriousMasks.MOD_ID, name), item);
    }

    public static void registerModItems() {
        GloriousMasks.LOGGER.info("That one rat jumping at your face " + GloriousMasks.MOD_ID);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(ModItems::addItemsToIngredientItemGroup);
    }
}