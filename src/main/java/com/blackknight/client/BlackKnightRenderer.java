package com.blackknight.client;

import com.blackknight.BlackKnightMod;
import com.blackknight.entity.BlackKnight;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Draws the Black Knight with his own model and texture. The scale attribute makes him 1.6x bigger. */
public class BlackKnightRenderer extends MobRenderer<BlackKnight, BlackKnightRenderState, BlackKnightModel> {
    private static final Identifier TEXTURE = BlackKnightMod.id("textures/entity/black_knight.png");

    public BlackKnightRenderer(EntityRendererProvider.Context context) {
        super(context, new BlackKnightModel(context.bakeLayer(BlackKnightModel.LAYER)), 0.9F);
    }

    @Override
    public BlackKnightRenderState createRenderState() {
        return new BlackKnightRenderState();
    }

    @Override
    public void extractRenderState(BlackKnight knight, BlackKnightRenderState state, float partialTick) {
        super.extractRenderState(knight, state, partialTick);
        state.knightPose = knight.getKnightPose();
    }

    @Override
    public Identifier getTextureLocation(BlackKnightRenderState state) {
        return TEXTURE;
    }
}
