package net.val.gloriousmasks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.val.gloriousmasks.entity.custom.ModEntityTypes;
import net.val.gloriousmasks.entity.custom.PaleSteelCoinRenderer;
import net.val.gloriousmasks.particle.ModParticles;
import net.val.gloriousmasks.particle.NullEffectParticle;
import net.val.gloriousmasks.particle.NullParticles;
import net.val.gloriousmasks.util.MemoryOverlay;

public class GloriousMasksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        EntityRendererRegistry.register(ModEntityTypes.PALE_STEEL_COIN_ENTITY_TYPE, PaleSteelCoinRenderer::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.NULL_EFFECT, NullEffectParticle.Factory::new);

        NullParticles.register();
        MemoryOverlay.register();

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, registrationHelper, context) -> {
        });
    }
}