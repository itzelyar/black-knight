package com.blackknight.client;

import com.blackknight.BlackKnightMod;
import com.blackknight.entity.ShadowServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Draws the Shadow Servant ghost with its own model and texture. */
public class ShadowServantRenderer extends MobRenderer<ShadowServant, ShadowServantRenderState, ShadowServantModel> {
    private static final Identifier TEXTURE = BlackKnightMod.id("textures/entity/shadow_servant.png");

    public ShadowServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ShadowServantModel(context.bakeLayer(ShadowServantModel.LAYER)), 0.4F);
    }

    @Override
    public ShadowServantRenderState createRenderState() {
        return new ShadowServantRenderState();
    }

    @Override
    public void extractRenderState(ShadowServant servant, ShadowServantRenderState state, float partialTick) {
        super.extractRenderState(servant, state, partialTick);
        state.stabbing = servant.isStabbing();
    }

    @Override
    public Identifier getTextureLocation(ShadowServantRenderState state) {
        return TEXTURE;
    }
}
