package com.yellowbrossproductions.towerdefenseunits.client.render.units;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.client.model.units.StinkerModel;
import com.yellowbrossproductions.towerdefenseunits.client.render.AbstractUnitRenderer;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Stinker;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StinkerRenderer extends AbstractUnitRenderer<Stinker, StinkerModel<Stinker>> {
    private static final ResourceLocation TEXTURE = TowerDefenseUnits.prefix("textures/entity/units/defense/stinker.png");

    public StinkerRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new StinkerModel<>(renderManagerIn.bakeLayer(StinkerModel.LAYER_LOCATION)), 0.5f);
    }

    @Override
    protected void scale(Stinker pLivingEntity, PoseStack pPoseStack, float pPartialTickTime) {
        pPoseStack.scale(0.6f, 0.6f, 0.6f);
    }

    @Override
    public ResourceLocation getTextureLocation(Stinker pEntity) {
        return TEXTURE;
    }
}
