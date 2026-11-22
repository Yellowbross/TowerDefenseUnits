package com.yellowbrossproductions.towerdefenseunits.client.render.units;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.client.model.units.AngererForcefieldModel;
import com.yellowbrossproductions.towerdefenseunits.client.model.units.AngererModel;
import com.yellowbrossproductions.towerdefenseunits.client.render.AbstractUnitRenderer;
import com.yellowbrossproductions.towerdefenseunits.client.render.layer.AngererItemLayer;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Angerer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public class AngererRenderer extends AbstractUnitRenderer<Angerer, AngererModel<Angerer>> {
    private static final ResourceLocation TEXTURE = TowerDefenseUnits.prefix("textures/entity/units/defense/angerer/angerer.png");
    private static final ResourceLocation TNT = TowerDefenseUnits.prefix("textures/entity/units/defense/angerer/tnt.png");
    private final Random random = new Random();

    private static final ResourceLocation FORCEFIELD1 = TowerDefenseUnits.prefix("textures/entity/units/defense/angerer/forcefield.png");
    private final AngererForcefieldModel<Angerer> forcefield;

    public AngererRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new AngererModel<>(renderManagerIn.bakeLayer(AngererModel.LAYER_LOCATION)), 0.5f);
        this.addLayer(new AngererItemLayer<>(this, renderManagerIn.getItemInHandRenderer()));
        this.forcefield = new AngererForcefieldModel<>(renderManagerIn.bakeLayer(AngererForcefieldModel.LAYER_LOCATION));
    }

    @Override
    protected void scale(Angerer pLivingEntity, PoseStack pPoseStack, float pPartialTickTime) {
        pPoseStack.scale(0.6f, 0.6f, 0.6f);
    }

    @Override
    public void render(Angerer pLivingEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        super.render(pLivingEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);

        if (pLivingEntity.getForcefieldHealth() > 0) {
            pPoseStack.pushPose();
            pPoseStack.scale(-1.001F, -1.001F, 1.001F);

            pPoseStack.translate(this.getRenderOffset(pLivingEntity, pPartialTick).x, this.getRenderOffset(pLivingEntity, pPartialTick).y - 2.0d, this.getRenderOffset(pLivingEntity, pPartialTick).z);
            pPoseStack.translate(this.getForcefieldShake(pLivingEntity).x, this.getForcefieldShake(pLivingEntity).y, this.getForcefieldShake(pLivingEntity).z);

            float f = (float)pLivingEntity.tickCount + pPartialTick;
            VertexConsumer vertexconsumer = pBuffer.getBuffer(RenderType.energySwirl(FORCEFIELD1, this.xOffset(f) % 1.0F, f * 0.001F % 1.0F));
            this.forcefield.renderToBuffer(pPoseStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 0.5F, 0.5F, 0.5F, 1.0F);

            pPoseStack.popPose();
        }
    }

    protected float xOffset(float pTickCount) {
        return pTickCount * 0.001F;
    }

    @Override
    public ResourceLocation getTextureLocation(Angerer pEntity) {
        if (pEntity.getFusionType() == 1) return TNT;
        return TEXTURE;
    }

    private Vec3 getForcefieldShake(Angerer angerer) {
        float ranMult = (Math.abs(angerer.getForcefieldHealth() - 2000)) / 2000.0f;
        return new Vec3((-0.5 + random.nextDouble()) * ranMult, (-0.5 + random.nextDouble()) * ranMult, (-0.5 + random.nextDouble()) * ranMult);
    }

    @Override
    public boolean shouldRender(Angerer pLivingEntity, Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
        if (super.shouldRender(pLivingEntity, pCamera, pCamX, pCamY, pCamZ)) return true;

        double size = 3.5d;
        AABB aabb = new AABB(pLivingEntity.getX() - size, pLivingEntity.getY() - size, pLivingEntity.getZ() - size,
                pLivingEntity.getX() + size, pLivingEntity.getY() + size, pLivingEntity.getZ() + size);

        return pCamera.isVisible(aabb);
    }
}
