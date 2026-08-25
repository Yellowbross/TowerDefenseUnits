package com.yellowbrossproductions.towerdefenseunits.client.model.units;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Angerer;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Turret;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class AngererModel<T extends Angerer> extends HierarchicalModel<T> implements ArmedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(TowerDefenseUnits.MOD_ID, "angerer"), "main");
    private final ModelPart root;
    private final ModelPart slab;
    private final ModelPart fence;
    private final ModelPart dispenser;
    private final ModelPart dispenser2;
    private final ModelPart sign;
    private final ModelPart sign_rotated;
    private final ModelPart invisiblehand;
    private final ModelPart invisiblehand2;

    public AngererModel(ModelPart root) {
        this.root = root;
        this.slab = root.getChild("slab");
        this.fence = this.slab.getChild("fence");
        this.dispenser = this.fence.getChild("dispenser");
        this.dispenser2 = this.dispenser.getChild("dispenser2");
        this.sign = this.slab.getChild("sign");
        this.sign_rotated = this.sign.getChild("sign_rotated");
        this.invisiblehand = this.slab.getChild("invisiblehand");
        this.invisiblehand2 = this.slab.getChild("invisiblehand2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition slab = partdefinition.addOrReplaceChild("slab", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 8.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition invisiblehand = slab.addOrReplaceChild("invisiblehand", CubeListBuilder.create().texOffs(0, 120).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-14.0F, -10.0F, -13.0F, -1.5708F, -1.3963F, 0.0F));

        PartDefinition invisiblehand2 = slab.addOrReplaceChild("invisiblehand2", CubeListBuilder.create().texOffs(0, 120).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.0F, -10.0F, -13.0F, -1.5708F, -1.7453F, 0.0F));

        PartDefinition fence = slab.addOrReplaceChild("fence", CubeListBuilder.create().texOffs(64, 0).addBox(-2.0F, -16.0F, -2.0F, 4.0F, 16.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -8.0F, 0.0F));

        PartDefinition dispenser = fence.addOrReplaceChild("dispenser", CubeListBuilder.create().texOffs(0, 24).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -16.0F, 0.0F));

        PartDefinition dispenser2 = dispenser.addOrReplaceChild("dispenser2", CubeListBuilder.create().texOffs(0, 56).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition sign = slab.addOrReplaceChild("sign", CubeListBuilder.create(), PartPose.offset(9.0F, -20.0F, -12.0F));

        PartDefinition sign_rotated = sign.addOrReplaceChild("sign_rotated", CubeListBuilder.create().texOffs(92, 0).addBox(-8.0F, -16.0F, -1.0F, 16.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(120, 10).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3491F, 0.1745F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Angerer entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float f3 = ageInTicks / 60.0F;

        this.dispenser.xRot = headPitch * ((float) Math.PI / 180F);
        this.dispenser.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.dispenser.y += (Mth.sin(f3 * 5.0F) / 2.0F);

        this.invisiblehand.visible = false;
        this.invisiblehand2.visible = false;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        slab.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void translateToHand(HumanoidArm pSide, PoseStack pPoseStack) {
        this.getArm(pSide).translateAndRotate(pPoseStack);
    }

    protected ModelPart getArm(HumanoidArm pArm) {
        return pArm == HumanoidArm.LEFT ? this.invisiblehand2 : this.invisiblehand;
    }
}
