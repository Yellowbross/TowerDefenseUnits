#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0; // Base mob texture
uniform sampler2D Sampler3; // Overlay texture

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 originalTexCoord;
in vec2 texCoord0;
in vec4 normal;

out vec4 fragColor;

vec3 blendOverlay(vec3 base, vec3 blend) {
    vec3 dark = 2.0 * base * blend;
    vec3 light = 1.0 - 2.0 * (1.0 - base) * (1.0 - blend);
    return mix(dark, light, step(0.5, base));
}

void main() {
    vec4 baseTex = texture(Sampler0, originalTexCoord);
    if (baseTex.a < 0.1) discard;

    vec4 overlayTex = texture(Sampler3, texCoord0);

    vec3 blendRGB = overlayTex.rgb * ColorModulator.rgb;
    float blendAlpha = overlayTex.a * ColorModulator.a;

    vec3 finalRGB = mix(baseTex.rgb, blendOverlay(baseTex.rgb, blendRGB), blendAlpha);

    vec4 color = vec4(finalRGB, blendAlpha);
        color *= vertexColor;
        color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
        color *= lightMapColor;

        fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
