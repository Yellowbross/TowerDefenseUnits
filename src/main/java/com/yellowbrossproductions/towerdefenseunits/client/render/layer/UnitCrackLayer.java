package com.yellowbrossproductions.towerdefenseunits.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.client.render.TDURenderTypes;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UnitCrackLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public static final ResourceLocation LOW = TowerDefenseUnits.prefix("textures/entity/units/crack_overlay_low.png");
    public static final ResourceLocation MEDIUM = TowerDefenseUnits.prefix("textures/entity/units/crack_overlay_medium.png");
    public static final ResourceLocation HIGH = TowerDefenseUnits.prefix("textures/entity/units/crack_overlay_high.png");

    public UnitCrackLayer(RenderLayerParent<T, M> pRenderer) {
        super(pRenderer);
    }

    @Override
    public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, T pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTick, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        boolean flag = pLivingEntity.hurtTime > 0;

        float healthCalculation = (pLivingEntity.getMaxHealth() / 4.0F);
        if (pLivingEntity.getHealth() >= healthCalculation * 3) return;
        VertexConsumer buffer;
        if (pLivingEntity.getHealth() < healthCalculation * 3) {
            buffer = pBuffer.getBuffer(TDURenderTypes.entityTexturedTranslucentOverlay(this.getTextureLocation(pLivingEntity), LOW, 1));
            this.getParentModel().renderToBuffer(pPoseStack, buffer, pPackedLight, OverlayTexture.pack(0.0F, flag), 1, 1, 1, 1);
        }
        if (pLivingEntity.getHealth() < healthCalculation * 2) {
            buffer = pBuffer.getBuffer(TDURenderTypes.entityTexturedTranslucentOverlay(this.getTextureLocation(pLivingEntity), MEDIUM, 1));
            this.getParentModel().renderToBuffer(pPoseStack, buffer, pPackedLight, OverlayTexture.pack(0.0F, flag), 1, 1, 1, 1);
        }
        if (pLivingEntity.getHealth() < healthCalculation * 1) {
            buffer = pBuffer.getBuffer(TDURenderTypes.entityTexturedTranslucentOverlay(this.getTextureLocation(pLivingEntity), HIGH, 1));
            this.getParentModel().renderToBuffer(pPoseStack, buffer, pPackedLight, OverlayTexture.pack(0.0F, flag), 1, 1, 1, 1);
        }
    }
}
