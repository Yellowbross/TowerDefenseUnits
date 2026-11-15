package com.yellowbrossproductions.towerdefenseunits.client.render;

import net.minecraft.client.renderer.ShaderInstance;

// Code borrowed from PeasantLib
public class TDUShaders {
    private static ShaderInstance rendertypeEntityTexturedTranslucentOverlayShader;

    public static ShaderInstance getRendertypeEntityTexturedTranslucentOverlayShader() {
        return rendertypeEntityTexturedTranslucentOverlayShader;
    }

    public static void setRendertypeEntityTexturedTranslucentOverlayShader(ShaderInstance shader) {
        rendertypeEntityTexturedTranslucentOverlayShader = shader;
    }
}
