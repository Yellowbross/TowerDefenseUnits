package com.yellowbrossproductions.towerdefenseunits.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.yellowbrossproductions.towerdefenseunits.TowerDefenseUnits;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Matrix4f;

import java.util.function.BiFunction;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@OnlyIn(Dist.CLIENT)
public abstract class TDURenderTypes extends RenderType {
    public TDURenderTypes(String pName, VertexFormat pFormat, VertexFormat.Mode pMode, int pBufferSize, boolean pAffectsCrumbling, boolean pSortOnUpload, Runnable pSetupState, Runnable pClearState) {
        super(pName, pFormat, pMode, pBufferSize, pAffectsCrumbling, pSortOnUpload, pSetupState, pClearState);
    }

    private static final BiFunction<ResourceLocation, Boolean, RenderType> TWO_DIMENSIONAL_EFFECTS = Util.memoize((resourceLocation, compositeState) -> {
        CompositeState rendertype$compositestate = CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                .setTextureState(new TextureStateShard(resourceLocation, false, false))
                .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                .createCompositeState(compositeState);
        return create("twoDimensionalEffects", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true, rendertype$compositestate);
    });

    public static RenderType twoDimensionalEffects(ResourceLocation resourceLocation, boolean compositeState) {
        return TWO_DIMENSIONAL_EFFECTS.apply(resourceLocation, compositeState);
    }

    public static RenderType getMask(ResourceLocation location) {
        CompositeState rendertype = CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER).setTextureState(new TextureStateShard(location, true, false)).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setDepthTestState(EQUAL_DEPTH_TEST).setTransparencyState(GLINT_TRANSPARENCY).setTexturingState(ENTITY_GLINT_TEXTURING).createCompositeState(false);

        return create("mask",
                DefaultVertexFormat.POSITION_TEX,
                VertexFormat.Mode.QUADS,
                256,
                true,
                true,
                rendertype);
    }

    // Code borrowed from PeasantLib
    public static final ShaderStateShard RENDERTYPE_ENTITY_TEXTURED_TRANSLUCENT_OVERLAY_SHADER = new ShaderStateShard(TDUShaders::getRendertypeEntityTexturedTranslucentOverlayShader);

    private static final Function<Triple<ResourceLocation, ResourceLocation, Float>, RenderType> ENTITY_TEXTURED_TRANSLUCENT_OVERLAY = Util.memoize(triple -> {
        ResourceLocation parentTex = triple.getLeft();
        ResourceLocation overlayTex = triple.getMiddle();
        float scale = triple.getRight();

        CustomIndexedMultiTextureStateShard textures = CustomIndexedMultiTextureStateShard.builder()
                .add(0, parentTex, false, false)
                .add(3, overlayTex, false, false)
                .build();

        CompositeState state = CompositeState.builder()
                .setTextureState(textures)
                .setTexturingState(new ScaledTexturingStateShard(scale))
                .setShaderState(RENDERTYPE_ENTITY_TEXTURED_TRANSLUCENT_OVERLAY_SHADER)
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setCullState(NO_CULL)
                .setLightmapState(LIGHTMAP)
                .setOverlayState(OVERLAY)
                .setWriteMaskState(COLOR_WRITE)
                .createCompositeState(false);

        return create(TowerDefenseUnits.MOD_ID + ":entity_textured_translucent_overlay", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true, state);
    });

    public static RenderType entityTexturedTranslucentOverlay(ResourceLocation pParentTexture, ResourceLocation pOverlayTexture, float pPixelDensity) {
        return ENTITY_TEXTURED_TRANSLUCENT_OVERLAY.apply(Triple.of(pParentTexture != null ? pParentTexture : TowerDefenseUnits.prefix("textures/nothing.png"), pOverlayTexture, pPixelDensity));
    }

    public static class CustomIndexedMultiTextureStateShard extends EmptyTextureStateShard {
        private final Optional<ResourceLocation> cutoutTexture;

        CustomIndexedMultiTextureStateShard(Map<Integer, Triple<ResourceLocation, Boolean, Boolean>> pTextures) {
            super(() -> {
                for (Map.Entry<Integer, Triple<ResourceLocation, Boolean, Boolean>> entry : pTextures.entrySet()) {
                    Minecraft.getInstance().getTextureManager().getTexture(entry.getValue().getLeft()).setFilter(entry.getValue().getMiddle(), entry.getValue().getRight());
                    RenderSystem.setShaderTexture(entry.getKey(), entry.getValue().getLeft());
                }
            }, () -> {
            });
            this.cutoutTexture = pTextures.values().stream().findFirst().map(Triple::getLeft);
        }

        @Override
        protected Optional<ResourceLocation> cutoutTexture() {
            return this.cutoutTexture;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private final Map<Integer, Triple<ResourceLocation, Boolean, Boolean>> textures = new HashMap<>();

            public Builder add(int pIndex, ResourceLocation pTexture, boolean pBlur, boolean pMipmap) {
                this.textures.put(pIndex, Triple.of(pTexture, pBlur, pMipmap));
                return this;
            }

            public CustomIndexedMultiTextureStateShard build() {
                return new CustomIndexedMultiTextureStateShard(this.textures);
            }
        }
    }

    public static class ScaledTexturingStateShard extends TexturingStateShard {
        public ScaledTexturingStateShard(float pUScale, float pVScale) {
            super(TowerDefenseUnits.MOD_ID + ":scaled_texturing", () -> RenderSystem.setTextureMatrix(new Matrix4f().scaling(pUScale, pVScale, 1)), RenderSystem::resetTextureMatrix);
        }

        public ScaledTexturingStateShard(float pScale) {
            this(pScale, pScale);
        }
    }
}
