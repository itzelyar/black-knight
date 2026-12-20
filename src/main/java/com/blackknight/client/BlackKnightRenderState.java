package com.blackknight.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the model needs to know each frame: the usual living-entity data plus the knight's pose. */
public class BlackKnightRenderState extends LivingEntityRenderState {
    public int knightPose;
}
