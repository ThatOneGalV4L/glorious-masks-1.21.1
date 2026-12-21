package net.val.gloriousmasks.item.custom;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.val.gloriousmasks.effect.ModEffects;

public class ModFoodComponents {
    public static final FoodComponent NULL = new FoodComponent.Builder().nutrition(10).saturationModifier(0.7f)
            .statusEffect(new StatusEffectInstance(ModEffects.NULL_EFFECT, 288000, 10, false, false, true), 1.0F)
            .alwaysEdible()
            .build();

}