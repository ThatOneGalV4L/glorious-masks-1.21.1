package net.val.gloriousmasks.mixins;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.val.gloriousmasks.GloriousMasks;
import net.val.gloriousmasks.item.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @ModifyVariable(method = "renderItem", at = @At(value = "HEAD"), argsOnly = true)
    public BakedModel useGoldenPanModel(
            BakedModel value,
            ItemStack stack,
            ModelTransformationMode renderMode,
            boolean leftHanded,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            int overlay
    ) {
        if (stack.isOf(ModItems.GOLDEN_PAN) && renderMode != ModelTransformationMode.GUI) {
            var modelManager = ((ItemRendererAccessor) this).mccourse$getModels().getModelManager();
            BakedModel detail = modelManager.getModel(
                    ModelIdentifier.ofInventoryVariant(Identifier.of(GloriousMasks.MOD_ID, "golden_pan_detail"))
            );
            if (detail == null || detail == modelManager.getMissingModel()) {
                detail = modelManager.getModel(
                        new ModelIdentifier(Identifier.of(GloriousMasks.MOD_ID, "item/golden_pan_detail"), "")
                );
            }
            if (detail != null && detail != modelManager.getMissingModel()) {
                return detail;
            }
        }
        return value;
    }
}