package com.blackknight.client;

import com.blackknight.BlackKnightMod;
import com.blackknight.entity.BlackKnight;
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
 * The Black Knight's own model: a big armored knight with a plumed great-helm, layered pauldrons,
 * a purple tabard with a silver cross, a cape, chainmail, and a giant axe that is part of the model
 * (so it can be raised and get stuck in the ground).
 * Generated together with its texture: textures/entity/black_knight.png is painted at 2x detail
 * (256x256 image on a 128x128 UV layout).
 */
public class BlackKnightModel extends EntityModel<BlackKnightRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BlackKnightMod.id("black_knight"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart right_arm;
    private final ModelPart left_arm;
    private final ModelPart axe;
    private final ModelPart right_leg;
    private final ModelPart left_leg;

    public BlackKnightModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.right_arm = this.body.getChild("right_arm");
        this.left_arm = this.body.getChild("left_arm");
        this.axe = this.right_arm.getChild("axe");
        this.right_leg = root.getChild("right_leg");
        this.left_leg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-7.0F, -12.0F, -4.5F, 14.0F, 12.0F, 9.0F)
                .texOffs(0, 58).addBox(-5.5F, 0.0F, -3.5F, 11.0F, 3.0F, 7.0F)
                .texOffs(0, 45).addBox(-6.0F, 2.0F, -4.0F, 12.0F, 5.0F, 8.0F)
                .texOffs(104, 0).addBox(-4.0F, -9.0F, -5.5F, 8.0F, 16.0F, 1.0F)
                .texOffs(8, 0).addBox(-6.5F, -11.5F, 4.5F, 13.0F, 22.0F, 1.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(102, 68).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 1.0F, 6.0F)
                .texOffs(36, 58).addBox(-1.0F, -13.0F, -3.0F, 2.0F, 3.0F, 7.0F)
                .texOffs(0, 78).addBox(-1.0F, -15.0F, 0.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, -12.0F, -0.5F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(38, 28).addBox(-5.0F, -3.5F, -4.5F, 8.0F, 5.0F, 9.0F)
                .texOffs(54, 58).addBox(-4.5F, 1.5F, -4.0F, 7.0F, 2.0F, 8.0F)
                .texOffs(84, 58).addBox(-3.5F, 3.5F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(80, 45).addBox(-4.0F, 8.5F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offset(-8.0F, -9.0F, 0.0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(72, 28).addBox(-3.0F, -3.5F, -4.5F, 8.0F, 5.0F, 9.0F)
                .texOffs(0, 68).addBox(-2.5F, 1.5F, -4.0F, 7.0F, 2.0F, 8.0F)
                .texOffs(30, 68).addBox(-1.5F, 3.5F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(104, 45).addBox(-2.0F, 8.5F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offset(8.0F, -9.0F, 0.0F));
        PartDefinition axe = right_arm.addOrReplaceChild("axe", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -18.0F, -1.0F, 2.0F, 26.0F, 2.0F)
                .texOffs(38, 78).addBox(-1.5F, 8.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(14, 78).addBox(-1.5F, -20.0F, -1.5F, 3.0F, 3.0F, 3.0F)
                .texOffs(82, 0).addBox(-1.0F, -24.0F, -11.0F, 2.0F, 11.0F, 9.0F)
                .texOffs(32, 28).addBox(-0.5F, -26.0F, -12.5F, 1.0F, 15.0F, 2.0F)
                .texOffs(26, 78).addBox(-1.0F, -21.0F, 1.5F, 2.0F, 2.0F, 4.0F),
                PartPose.offset(-1.0F, 11.0F, -0.5F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(40, 45).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F)
                .texOffs(50, 78).addBox(-2.5F, 2.0F, -3.5F, 5.0F, 2.0F, 1.0F)
                .texOffs(50, 68).addBox(-3.0F, 6.0F, -3.5F, 6.0F, 3.0F, 7.0F),
                PartPose.offset(-3.0F, 15.0F, 0.0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(60, 45).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F)
                .texOffs(62, 78).addBox(-2.5F, 2.0F, -3.5F, 5.0F, 2.0F, 1.0F)
                .texOffs(76, 68).addBox(-3.0F, 6.0F, -3.5F, 6.0F, 3.0F, 7.0F),
                PartPose.offset(3.0F, 15.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(BlackKnightRenderState state) {
        super.setupAnim(state); // resets every part to its default pose

        if (state.knightPose == BlackKnight.POSE_ASLEEP) {
            // statue: head bowed, leaning on the axe planted in front of him
            this.head.xRot = 0.55F; this.head.yRot = 0F; this.head.zRot = 0F;
            this.right_arm.xRot = -0.05F; this.right_arm.yRot = 0F; this.right_arm.zRot = 0.15F;
            this.left_arm.xRot = -0.05F; this.left_arm.yRot = -0.45F; this.left_arm.zRot = -0.1F;
            this.axe.xRot = 1.55F; this.axe.yRot = 0F; this.axe.zRot = 0F;
            return;
        }

        // looking around
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        if (state.knightPose == BlackKnight.POSE_WINDUP) {
            // axe raised high over his head
            this.body.xRot = -0.25F; this.body.yRot = 0F; this.body.zRot = 0F;
            this.right_arm.xRot = -2.55F; this.right_arm.yRot = 0F; this.right_arm.zRot = 0.1F;
            this.left_arm.xRot = -2.55F; this.left_arm.yRot = -0.35F; this.left_arm.zRot = -0.1F;
            this.axe.xRot = 2.45F; this.axe.yRot = 0F; this.axe.zRot = 0F;
            return;
        }
        if (state.knightPose == BlackKnight.POSE_STUCK) {
            // bent forward, axe blade buried in the ground in front of him
            this.body.xRot = 0.5F; this.body.yRot = 0F; this.body.zRot = 0F;
            this.head.xRot = -0.3F; this.head.yRot = 0F; this.head.zRot = 0F;
            this.right_arm.xRot = -0.05F; this.right_arm.yRot = 0F; this.right_arm.zRot = 0.1F;
            this.left_arm.xRot = -0.05F; this.left_arm.yRot = -0.45F; this.left_arm.zRot = -0.1F;
            this.axe.xRot = 1.0F; this.axe.yRot = 0F; this.axe.zRot = 0F;
            this.head.yRot = 0.0F;
            return;
        }

        if (state.knightPose == BlackKnight.POSE_GRAB) {
            // free hand reaching forward and up, holding you in the air
            this.left_arm.xRot = -2.1F; this.left_arm.yRot = 0.1F; this.left_arm.zRot = -0.15F;
            this.right_arm.xRot = -0.3F; this.right_arm.zRot = 0.1F;
            this.axe.xRot = 0.45F;
            this.body.xRot = -0.08F;
            return;
        }
        if (state.knightPose == BlackKnight.POSE_CHARGE) {
            // leaning forward, axe lowered like a battering ram, legs running
            this.body.xRot = 0.55F; this.body.yRot = 0F; this.body.zRot = 0F;
            this.head.xRot = -0.45F; this.head.yRot = 0F; this.head.zRot = 0F;
            this.right_arm.xRot = -1.2F; this.right_arm.yRot = 0F; this.right_arm.zRot = 0.1F;
            this.left_arm.xRot = -1.15F; this.left_arm.yRot = -0.5F; this.left_arm.zRot = -0.1F;
            this.axe.xRot = 2.0F; this.axe.yRot = 0F; this.axe.zRot = 0F;
            float run = state.ageInTicks * 0.9F;
            this.right_leg.xRot = Mth.cos(run) * 1.0F;
            this.left_leg.xRot = Mth.cos(run + Mth.PI) * 1.0F;
            return;
        }
        if (state.knightPose == BlackKnight.POSE_SPIN) {
            // arms out, axe level, the whole body spinning around
            this.right_arm.xRot = 0F; this.right_arm.yRot = 0F; this.right_arm.zRot = 1.45F;
            this.left_arm.xRot = 0F; this.left_arm.yRot = 0F; this.left_arm.zRot = -1.45F;
            this.axe.xRot = 1.57F; this.axe.yRot = 0F; this.axe.zRot = 0F;
            this.body.yRot = state.ageInTicks * 0.9F;
            this.head.yRot = 0.0F;
            return;
        }
        if (state.knightPose == BlackKnight.POSE_STAB) {
            // axe driven into the floor in front of him (the shockwave starts there)
            this.head.xRot = 0.15F; this.head.yRot = 0F; this.head.zRot = 0F;
            this.right_arm.xRot = -0.75F; this.right_arm.yRot = 0F; this.right_arm.zRot = 0.15F;
            this.left_arm.xRot = -0.8F; this.left_arm.yRot = -0.45F; this.left_arm.zRot = -0.1F;
            this.axe.xRot = 2.75F; this.axe.yRot = 0F; this.axe.zRot = 0F;
            return;
        }

        // walking: heavy steps, axe held upright at his side, slight breathing sway
        float walk = state.walkAnimationPos * 0.5F;
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);
        this.right_leg.xRot = Mth.cos(walk) * 0.9F * speed;
        this.left_leg.xRot = Mth.cos(walk + Mth.PI) * 0.9F * speed;
        this.right_arm.xRot = -0.3F + Mth.cos(walk + Mth.PI) * 0.25F * speed;
        this.right_arm.zRot = 0.1F;
        this.left_arm.xRot = 0.2F + Mth.cos(walk) * 0.35F * speed + Mth.sin(state.ageInTicks * 0.07F) * 0.04F;
        this.left_arm.zRot = -0.1F;
        this.axe.xRot = 0.45F;
        this.body.xRot = Mth.sin(state.ageInTicks * 0.07F) * 0.02F;
    }
}
