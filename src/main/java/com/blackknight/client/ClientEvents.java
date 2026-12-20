package com.blackknight.client;

import com.blackknight.BlackKnightMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registers the models and renderers for the Black Knight and his Shadow Servants. */
@Mod.EventBusSubscriber(modid = BlackKnightMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BlackKnightModel.LAYER, BlackKnightModel::createBodyLayer);
        event.registerLayerDefinition(ShadowServantModel.LAYER, ShadowServantModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BlackKnightMod.BLACK_KNIGHT.get(), BlackKnightRenderer::new);
        event.registerEntityRenderer(BlackKnightMod.SHADOW_SERVANT.get(), ShadowServantRenderer::new);
    }
}
