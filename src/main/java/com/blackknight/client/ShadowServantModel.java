package com.blackknight.client;

import com.blackknight.BlackKnightMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Shadow Servant: a black hooded shadow (1.5 blocks tall) with an empty face, glowing purple eyes,
 * a ragged cape, legs, and a black sword.
 * Texture: textures/entity/shadow_servant.png, painted at 2x detail (128x128 image on a 64x64 UV layout).
 */
public class ShadowServantModel extends EntityModel<ShadowServantRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BlackKnightMod.id("shadow_servant"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart right_arm;
    private final ModelPart left_arm;
    private final ModelPart sword;
    private final ModelPart right_leg;
    private final ModelPart left_leg;

    public ShadowServantModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.right_arm = this.body.getChild("right_arm");
        this.left_arm = this.body.getChild("left_arm");
        this.sword = this.right_arm.getChild("sword");
        this.right_leg = root.getChild("right_leg");
        this.left_leg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-4.0F, 6.0F, -2.0F, 8.0F, 9.0F, 4.0F)
                .texOffs(0, 0).addBox(-4.0F, 6.0F, 2.0F, 8.0F, 13.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(48, 14).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offset(-5.0F, 7.0F, 0.0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(56, 14).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offset(5.0F, 7.0F, 0.0F));
        PartDefinition sword = right_arm.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(20, 27).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 3.0F)
                .texOffs(28, 27).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 1.0F)
                .texOffs(0, 27).addBox(-0.5F, -1.0F, -10.5F, 1.0F, 2.0F, 9.0F),
                PartPose.offset(0.0F, 7.5F, 0.0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offset(-2.0F, 15.0F, 0.0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offset(2.0F, 15.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(ShadowServantRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float walk = state.walkAnimationPos * 0.6662F;
        float amount = Math.min(1.0F, state.walkAnimationSpeed);
        this.right_leg.xRot = Mth.cos(walk) * 1.2F * amount;
        this.left_leg.xRot = Mth.cos(walk + Mth.PI) * 1.2F * amount;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        if (state.stabbing) {
            this.body.xRot = 0.2F; this.body.yRot = 0F; this.body.zRot = 0F;
            this.right_arm.xRot = -1.45F; this.right_arm.yRot = 0F; this.right_arm.zRot = 0.0F;
            this.sword.xRot = 1.45F; this.sword.yRot = 0F; this.sword.zRot = 0F;
            this.left_arm.xRot = -0.4F; this.left_arm.yRot = 0F; this.left_arm.zRot = -0.3F;
            return;
        }
        this.right_arm.xRot = -0.25F; this.right_arm.yRot = 0F; this.right_arm.zRot = 0.1F;
        this.sword.xRot = 0.25F; this.sword.yRot = 0F; this.sword.zRot = 0F;
        this.left_arm.xRot = 0.1F; this.left_arm.yRot = 0F; this.left_arm.zRot = -0.1F;
        this.right_arm.xRot += Mth.cos(walk + Mth.PI) * 0.5F * amount;
        this.left_arm.xRot += Mth.cos(walk) * 0.5F * amount + Mth.sin(t * 0.09F) * 0.05F;
    }
}
