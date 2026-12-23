package net.val.gloriousmasks.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.val.gloriousmasks.GloriousMasks;
import net.val.gloriousmasks.block.ModBlocks;
public class ModItemGroups {
    public static final ItemGroup SHARDS_GROUP = Registry.register(Registries.ITEM_GROUP,
            Identifier.of(GloriousMasks.MOD_ID, "shards"),
            FabricItemGroup.builder().displayName(Text.translatable("itemgroup.shards"))
                    .icon(() -> new ItemStack(ModItems.RUSTED)).entries((displayContext, entries) -> {
                        entries.add(ModItems.GILDEDINGOT);
                        entries.add(ModItems.RAWPALEINGOT);
                        entries.add(ModItems.NUGGET);
                        entries.add(ModItems.RUSTED);
                        entries.add(ModItems.BONE);
                        entries.add(ModItems.ECHODUST);
                        entries.add(ModItems.PALE_STEEL_COIN);

                        entries.add(ModItems.NULL);

                        entries.add(ModItems.TOG_MASK);

                        entries.add(ModItems.PALE_HELMET);
                        entries.add(ModItems.PALE_CHESTPLATE);
                        entries.add(ModItems.PALE_LEGGINGS);
                        entries.add(ModItems.PALE_BOOTS);

                        entries.add(ModItems.BONE_KNIFE);
                        entries.add(ModItems.RUSTED_SWORD);
                        entries.add(ModItems.ABSOLVEMENT);
                        entries.add(ModItems.GOLDEN_PAN);

                        entries.add(ModItems.CIEMSWORD);
                        entries.add(ModItems.CIEMSHEATHED);
                        entries.add(ModItems.CIEMSHEATHE);


                        entries.add(ModItems.PALE_TEMPLATE);

                        entries.add(ModItems.CHEERS);

                        entries.add(ModBlocks.PALE_STEEL_BLOCK);
                        entries.add(ModBlocks.PALE_STEEL_TILES);
                        entries.add(ModBlocks.CRIMPED_CHISELED_PALE_STEEL_BLOCK);
                        entries.add(ModBlocks.CHISELED_PALE_STEEL_BLOCK);

                    }).build());

    public static void registerItemGroups() {
        GloriousMasks.LOGGER.info("Registering Item Groups for " +GloriousMasks.MOD_ID);
    }
}