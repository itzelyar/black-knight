package com.blackknight.client;

import com.blackknight.BlackKnightMod;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Black Knight is drawn with the wither skeleton model. His netherite armor and axe are drawn
 * on top, and the scale attribute makes him 1.6x bigger.
 */
@Mod.EventBusSubscriber(modid = BlackKnightMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BlackKnightMod.BLACK_KNIGHT.get(), WitherSkeletonRenderer::new);
    }
}
