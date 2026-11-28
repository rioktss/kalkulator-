package com.example.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * AGSL fragment shader inspired by Kyant0/AndroidLiquidGlass and FletchMcKee/liquid:
 * Computes a smooth Signed Distance Field (SDF) rounded shape in pixel coordinates,
 * simulating curved lens dome sheen, Fresnel rim refraction, subtle chromatic edge
 * dispersion, and touch press bloom directly on the GPU (Android 13+, API 33+).
 */
private const val LIQUID_GLASS_AGSL = """
    uniform float2 iResolution;
    uniform float iCornerRadius;
    uniform float4 iBaseColor;
    uniform float iPress;
    uniform float iIsAccent;
    uniform float iIsDark;

    float sdRoundBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + float2(r);
        return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = max(iResolution * 0.5, float2(1.0));
        float r = min(iCornerRadius, min(halfSize.x, halfSize.y));
        float2 p = fragCoord - halfSize;

        float dist = sdRoundBox(p, halfSize - float2(0.5), r);
        if (dist > 1.0) {
            return half4(0.0);
        }

        // Normalized coordinates from -1..1
        float2 norm = p / halfSize;

        // Smooth edge proximity (0 inside, 1 right at the rim)
        float rimZone = smoothstep(-min(halfSize.x, halfSize.y) * 0.42, 0.0, dist);
        float edgeSharp = smoothstep(-2.4, -0.35, dist) * (1.0 - smoothstep(-0.35, 0.75, dist));

        // Directional studio lighting vector from top-left (-0.65, -0.76)
        float2 lightDir = normalize(float2(-0.62, -0.78));
        float2 radialDir = length(p) > 0.001 ? normalize(p) : float2(0.0, -1.0);
        float dirLight = dot(radialDir, lightDir);

        // Top curved droplet crescent + soft lower bounce
        float topSheen = smoothstep(0.15, -0.95, norm.y) * (iIsDark > 0.5 ? 0.14 : 0.34);
        float bottomBounce = smoothstep(0.45, 0.98, norm.y) * (iIsDark > 0.5 ? 0.06 : 0.14);

        // Specular rim arcs (brighter along top-left & bottom-right curves, soft along sides)
        float dualArc = clamp(max(dirLight, -dirLight * 0.55), 0.0, 1.0);
        float rimStrength = (0.16 + 0.84 * pow(dualArc, 1.45)) * edgeSharp;
        float rimBaseAlpha = iIsDark > 0.5 ? (iIsAccent > 0.5 ? 0.46 : 0.36) : 0.82;

        // Subtle chromatic dispersion along curved rim (icy cyan-blue top / warm bottom)
        float3 dispersionTint = mix(
            float3(0.78, 0.91, 1.0),
            float3(1.0, 0.92, 0.80),
            smoothstep(-0.5, 0.8, norm.y)
        );
        if (iIsAccent > 0.5) {
            dispersionTint = float3(1.0, 0.90, 0.72);
        }

        // Tactile radial press light bloom
        float centerDist = length(norm);
        float pressGlow = iPress * (1.0 - smoothstep(0.0, 1.0, centerDist)) * (iIsAccent > 0.5 ? 0.24 : 0.18);

        float3 rgb = iBaseColor.rgb;
        rgb = mix(rgb, rgb + float3(0.08), rimZone * (iIsDark > 0.5 ? 0.35 : 0.20));
        rgb += float3(1.0) * (topSheen + bottomBounce + pressGlow);
        rgb += dispersionTint * rimStrength * (rimBaseAlpha + iPress * 0.32);

        float aaAlpha = 1.0 - smoothstep(-0.5, 0.75, dist);
        float outAlpha = clamp(iBaseColor.a + rimStrength * 0.22 + pressGlow * 0.25, 0.0, 1.0) * aaAlpha;

        return half4(clamp(rgb, 0.0, 1.0) * outAlpha, outAlpha);
    }
"""

internal fun isAgslSupported(isInEditMode: Boolean): Boolean {
    if (isInEditMode) return false
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    val fp = Build.FINGERPRINT ?: ""
    if (fp.contains("robolectric", ignoreCase = true)) return false
    return true
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class LiquidGlassShaderHolder(
    val shader: RuntimeShader,
) {
    val brush: ShaderBrush = ShaderBrush(shader)

    fun update(
        widthPx: Float,
        heightPx: Float,
        cornerRadiusPx: Float,
        baseColor: Color,
        pressProgress: Float,
        isAccent: Boolean,
        isDark: Boolean,
    ) {
        shader.setFloatUniform("iResolution", widthPx.coerceAtLeast(1f), heightPx.coerceAtLeast(1f))
        shader.setFloatUniform("iCornerRadius", cornerRadiusPx.coerceAtLeast(1f))
        shader.setFloatUniform(
            "iBaseColor",
            baseColor.red,
            baseColor.green,
            baseColor.blue,
            baseColor.alpha,
        )
        shader.setFloatUniform("iPress", pressProgress.coerceIn(0f, 1f))
        shader.setFloatUniform("iIsAccent", if (isAccent) 1f else 0f)
        shader.setFloatUniform("iIsDark", if (isDark) 1f else 0f)
    }
}

@Composable
internal fun rememberLiquidGlassShaderHolder(): LiquidGlassShaderHolder? {
    val inEditMode = LocalInspectionMode.current
    return remember(inEditMode) {
        if (!isAgslSupported(inEditMode)) {
            null
        } else {
            runCatching {
                LiquidGlassShaderHolder(RuntimeShader(LIQUID_GLASS_AGSL))
            }.getOrNull()
        }
    }
}
