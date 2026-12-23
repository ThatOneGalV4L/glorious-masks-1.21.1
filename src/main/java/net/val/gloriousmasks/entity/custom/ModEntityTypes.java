package net.val.gloriousmasks.entity.custom;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.val.gloriousmasks.GloriousMasks;

public class ModEntityTypes {

    public static final EntityType<PaleSteelCoinEntity> PALE_STEEL_COIN_ENTITY_TYPE = Registry.register(
            Registries.ENTITY_TYPE,
             Identifier.of(GloriousMasks.MOD_ID, "pale_steel_coin"),
            FabricEntityTypeBuilder.<PaleSteelCoinEntity>create(SpawnGroup.MISC, PaleSteelCoinEntity::new)
                    .dimensions(EntityDimensions.fixed(0.4F, 0.4F))
                    .trackRangeBlocks(64)
                    .trackedUpdateRate(3)
                    .build()
    );

    public static void registerEntityTypes() {}

    public static void registerModEntities() {
        GloriousMasks.LOGGER.info("Registering ModEntityTypes for " + GloriousMasks.MOD_ID);
    }
}