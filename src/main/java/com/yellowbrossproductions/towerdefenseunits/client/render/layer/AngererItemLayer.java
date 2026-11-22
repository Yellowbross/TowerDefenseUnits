package com.yellowbrossproductions.towerdefenseunits.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.client.model.units.AngererModel;
import com.yellowbrossproductions.towerdefenseunits.client.render.TDURenderTypes;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Angerer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AngererItemLayer<T extends Angerer, M extends AngererModel<T>> extends ItemInHandLayer<T, M> {
    public static final ResourceLocation LOW = TowerDefenseUnits.prefix("textures/entity/units/defense/angerer/item_crack_low.png");
    public static final ResourceLocation MEDIUM = TowerDefenseUnits.prefix("textures/entity/units/defense/angerer/item_crack_medium.png");
    public static final ResourceLocation HIGH = TowerDefenseUnits.prefix("textures/entity/units/defense/angerer/item_crack_high.png");

    public AngererItemLayer(RenderLayerParent pRenderer, ItemInHandRenderer pItemInHandRenderer) {
        super(pRenderer, pItemInHandRenderer);
    }

    @Override
    protected void renderArmWithItem(LivingEntity pLivingEntity, ItemStack pItemStack, ItemDisplayContext pDisplayContext, HumanoidArm pArm, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        if (pArm == HumanoidArm.RIGHT && !pItemStack.isEmpty()) {
            pPoseStack.pushPose();
            this.getParentModel().translateToHand(pArm, pPoseStack);
            pPoseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            pPoseStack.translate((float) 1 / 16.0F, 0.125F, -0.625F);

            this.itemInHandRenderer.renderItem(pLivingEntity, pItemStack, pDisplayContext, false, pPoseStack, pBuffer, pPackedLight);

            if (pItemStack.isDamageableItem()) {
                int healthCalculation = pItemStack.getMaxDamage() / 4;
                int damage = pItemStack.getDamageValue();
                RenderType overlayType = null;

                if (damage >= healthCalculation * 3) {
                    overlayType = RenderType.crumbling(HIGH);
                } else if (damage >= healthCalculation * 2) {
                    overlayType = RenderType.crumbling(MEDIUM);
                } else if (damage >= healthCalculation) {
                    overlayType = RenderType.crumbling(LOW);
                }

                if (overlayType != null) {
                    pPoseStack.pushPose();
                    pPoseStack.scale(1.002F, 1.002F, 1.002F);

                    final RenderType finalOverlayType = overlayType;
                    MultiBufferSource overlayBuffer = ignoredType -> pBuffer.getBuffer(finalOverlayType);

                    this.itemInHandRenderer.renderItem(pLivingEntity, pItemStack, pDisplayContext, false, pPoseStack, overlayBuffer, pPackedLight);

                    pPoseStack.popPose();
                }
            }
            pPoseStack.popPose();
        }
    }
}
