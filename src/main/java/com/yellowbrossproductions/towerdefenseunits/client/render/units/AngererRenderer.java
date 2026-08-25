package com.yellowbrossproductions.towerdefenseunits.client.render.units;

import com.mojang.blaze3d.vertex.PoseStack;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import com.yellowbrossproductions.towerdefenseunits.client.model.units.AngererModel;
import com.yellowbrossproductions.towerdefenseunits.client.render.AbstractUnitRenderer;
import com.yellowbrossproductions.towerdefenseunits.client.render.layer.AngererItemLayer;
import com.yellowbrossproductions.towerdefenseunits.entities.units.Angerer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AngererRenderer extends AbstractUnitRenderer<Angerer, AngererModel<Angerer>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(TowerDefenseUnits.MOD_ID, "textures/entity/units/defense/angerer/angerer.png");
    private static final ResourceLocation TNT = new ResourceLocation(TowerDefenseUnits.MOD_ID, "textures/entity/units/defense/angerer/tnt.png");

    public AngererRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new AngererModel<>(renderManagerIn.bakeLayer(AngererModel.LAYER_LOCATION)), 0.5f);
        this.addLayer(new AngererItemLayer<>(this, renderManagerIn.getItemInHandRenderer()));
    }

    @Override
    protected void scale(Angerer pLivingEntity, PoseStack pPoseStack, float pPartialTickTime) {
        pPoseStack.scale(0.6f, 0.6f, 0.6f);
    }

    @Override
    public ResourceLocation getTextureLocation(Angerer pEntity) {
        if (pEntity.getFusionType() == 1) return TNT;
        return TEXTURE;
    }
}
