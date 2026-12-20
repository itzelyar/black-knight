package com.blackknight.client;

import com.blackknight.BlackKnightMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registers the Black Knight's model and renderer. */
@Mod.EventBusSubscriber(modid = BlackKnightMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BlackKnightModel.LAYER, BlackKnightModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BlackKnightMod.BLACK_KNIGHT.get(), BlackKnightRenderer::new);
    }
}
