package net.val.gloriousmasks;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import static net.val.gloriousmasks.GloriousMasks.LOGGER;
import static net.val.gloriousmasks.GloriousMasks.MOD_ID;
import static net.val.gloriousmasks.item.ModItems.PALE_TEMPLATE;

public class RegisterGloriousMasksItems {

    private static <T extends Item> void registerItem(String name, T item) {
        Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), (Item) item);
    }

    private static void registerMNGItems() {
        registerItem("pale_upgrade_smithing_template", PALE_TEMPLATE);
    }

    public static void registerPaleItems() {
        registerMNGItems();
        LOGGER.info("Registering Peak Items for " + MOD_ID);
    }
}