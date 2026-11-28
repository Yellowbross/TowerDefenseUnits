package com.yellowbrossproductions.towerdefenseunits.client.model.units;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Stinker;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class StinkerModel<T extends Stinker> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(TowerDefenseUnits.MOD_ID, "stinker"), "main");
    private final ModelPart root;
    private final ModelPart slab;
    private final ModelPart slimy;
    private final ModelPart fence;
    private final ModelPart dispenser;
    private final ModelPart cheek1;
    private final ModelPart cheek2;
    private final ModelPart nose;
    private final ModelPart mushroom3;
    private final ModelPart mushroomhalf3;
    private final ModelPart mushroom4;
    private final ModelPart mushroomhalf4;
    private final ModelPart pimple1;
    private final ModelPart pimple4;
    private final ModelPart pimple2;
    private final ModelPart pimple3;
    private final ModelPart slime;
    private final ModelPart slime2;
    private final ModelPart potato;
    private final ModelPart mushroom1;
    private final ModelPart mushroomhalf1;
    private final ModelPart mushroom2;
    private final ModelPart mushroomhalf2;

    public StinkerModel(ModelPart root) {
        this.root = root;
        this.slab = root.getChild("slab");
        this.slimy = this.slab.getChild("slimy");
        this.fence = this.slab.getChild("fence");
        this.dispenser = this.fence.getChild("dispenser");
        this.cheek1 = this.dispenser.getChild("cheek1");
        this.cheek2 = this.dispenser.getChild("cheek2");
        this.nose = this.dispenser.getChild("nose");
        this.mushroom3 = this.dispenser.getChild("mushroom3");
        this.mushroomhalf3 = this.mushroom3.getChild("mushroomhalf3");
        this.mushroom4 = this.dispenser.getChild("mushroom4");
        this.mushroomhalf4 = this.mushroom4.getChild("mushroomhalf4");
        this.pimple1 = this.dispenser.getChild("pimple1");
        this.pimple4 = this.dispenser.getChild("pimple4");
        this.pimple2 = this.dispenser.getChild("pimple2");
        this.pimple3 = this.dispenser.getChild("pimple3");
        this.slime = this.slab.getChild("slime");
        this.slime2 = this.slab.getChild("slime2");
        this.potato = this.slab.getChild("potato");
        this.mushroom1 = this.slab.getChild("mushroom1");
        this.mushroomhalf1 = this.mushroom1.getChild("mushroomhalf1");
        this.mushroom2 = this.slab.getChild("mushroom2");
        this.mushroomhalf2 = this.mushroom2.getChild("mushroomhalf2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition slab = partdefinition.addOrReplaceChild("slab", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition slimy = slab.addOrReplaceChild("slimy", CubeListBuilder.create().texOffs(48, 103).addBox(-12.0F, -5.0F, -8.0F, 20.0F, 5.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 0.0F, -2.0F, 0.0F, 0.2618F, 0.0F));

        PartDefinition fence = slab.addOrReplaceChild("fence", CubeListBuilder.create().texOffs(64, 0).addBox(-2.0F, -16.0F, -2.0F, 4.0F, 16.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(80, 0).addBox(-2.0F, -16.0F, -2.0F, 4.0F, 16.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -8.0F, 0.0F));

        PartDefinition dispenser = fence.addOrReplaceChild("dispenser", CubeListBuilder.create().texOffs(0, 24).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(0, 56).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

        PartDefinition cheek1 = dispenser.addOrReplaceChild("cheek1", CubeListBuilder.create().texOffs(112, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.0F, -7.0F, -8.0F, 0.7854F, 0.0F, 0.2618F));

        PartDefinition cheek2 = dispenser.addOrReplaceChild("cheek2", CubeListBuilder.create().texOffs(112, 0).mirror().addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-7.0F, -7.0F, -8.0F, 0.7854F, 0.0F, -0.2618F));

        PartDefinition nose = dispenser.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(108, 8).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.5F, -7.0F, 1.0472F, 0.0F, 0.0F));

        PartDefinition mushroom3 = dispenser.addOrReplaceChild("mushroom3", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, -15.0F, 1.0F, 0.0F, 0.0F, -0.2618F));

        PartDefinition mushroomhalf3 = mushroom3.addOrReplaceChild("mushroomhalf3", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        PartDefinition mushroom4 = dispenser.addOrReplaceChild("mushroom4", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.0F, -11.0F, -3.0F, 0.0F, 0.0F, -1.309F));

        PartDefinition mushroomhalf4 = mushroom4.addOrReplaceChild("mushroomhalf4", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        PartDefinition pimple1 = dispenser.addOrReplaceChild("pimple1", CubeListBuilder.create().texOffs(112, 109).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -15.0F, 4.0F, -0.1745F, 0.0F, 0.1745F));

        PartDefinition pimple4 = dispenser.addOrReplaceChild("pimple4", CubeListBuilder.create().texOffs(112, 109).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -10.0F, 8.0F, 0.0F, 0.0F, -0.1745F));

        PartDefinition pimple2 = dispenser.addOrReplaceChild("pimple2", CubeListBuilder.create().texOffs(112, 109).mirror().addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.5F)).mirror(false), PartPose.offsetAndRotation(4.0F, -12.0F, 4.0F, -0.4363F, 0.0F, 0.5236F));

        PartDefinition pimple3 = dispenser.addOrReplaceChild("pimple3", CubeListBuilder.create().texOffs(112, 109).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(-0.5F)), PartPose.offsetAndRotation(6.0F, -9.0F, 0.0F, -0.4363F, 0.0F, 0.8727F));

        PartDefinition slime = slab.addOrReplaceChild("slime", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        PartDefinition slime2 = slab.addOrReplaceChild("slime2", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -22.0F, 0.0F, 0.0F, 0.0F, -0.5236F));

        PartDefinition potato = slab.addOrReplaceChild("potato", CubeListBuilder.create().texOffs(30, 0).addBox(-6.0F, -4.0F, -1.0F, 7.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 0.0F, -9.0F, 0.3491F, 0.0F, 0.0F));

        PartDefinition mushroom1 = slab.addOrReplaceChild("mushroom1", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0F, -4.0F, -7.0F, 0.6109F, -0.7854F, 0.0F));

        PartDefinition mushroomhalf1 = mushroom1.addOrReplaceChild("mushroomhalf1", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        PartDefinition mushroom2 = slab.addOrReplaceChild("mushroom2", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0F, -4.0F, 2.0F, -0.6109F, -1.2217F, 0.0F));

        PartDefinition mushroomhalf2 = mushroom2.addOrReplaceChild("mushroomhalf2", CubeListBuilder.create().texOffs(32, 120).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Stinker entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float f3 = ageInTicks / 60.0F;

        this.dispenser.xRot = headPitch * ((float) Math.PI / 180F);
        this.dispenser.yRot = netHeadYaw * ((float) Math.PI / 180F);

        this.dispenser.xRot += (Mth.sin(f3 * 0.8F) * 3.5f) * ((float) Math.PI / 180F);
        this.dispenser.zRot += (Mth.sin(f3 * 3.2F) * 7.0f) * ((float) Math.PI / 180F);
        this.dispenser.y += (Mth.sin(f3 * 2.0F) * 1.5f);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        slab.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
