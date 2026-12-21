package net.val.gloriousmasks.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.screen.AbstractRecipeScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

import net.val.gloriousmasks.util.UUIDLocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CraftingScreenHandler.class)
public abstract class CraftingScreenHandlerMixin extends AbstractRecipeScreenHandler<CraftingRecipeInput, CraftingRecipe> {

    public CraftingScreenHandlerMixin(ScreenHandlerType<?> screenHandlerType, int syncId) {
        super(screenHandlerType, syncId);
    }

    @WrapOperation(
            method = "updateResult",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/inventory/CraftingResultInventory;shouldCraftRecipe(Lnet/minecraft/world/World;Lnet/minecraft/server/network/ServerPlayerEntity;Lnet/minecraft/recipe/RecipeEntry;)Z"
            )
    )
    private static boolean gloriousmasks$restrictCrafting(
            CraftingResultInventory instance,
            World world,
            ServerPlayerEntity serverPlayerEntity,
            RecipeEntry<?> recipeEntry,
            Operation<Boolean> original
    ) {
        if (!original.call(instance, world, serverPlayerEntity, recipeEntry)) {
            return false;
        }
        ItemStack output = recipeEntry.value().getResult(world.getRegistryManager());
        return UUIDLocks.canCraft(serverPlayerEntity.getUuid(), output);
    }
}
