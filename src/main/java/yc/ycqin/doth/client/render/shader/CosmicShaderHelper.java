package yc.ycqin.doth.client.render.shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ARBShaderObjects;
import yc.ycqin.doth.event.ClientEvent;
import yc.ycqin.doth.util.ReflectionHelper;

import java.nio.FloatBuffer;

public class CosmicShaderHelper {

    public static final ShaderCallback shaderCallback;

    public static float[] lightlevel = new float[3];

    public static boolean inventoryRender = false;
    public static float cosmicOpacity = 1.0f;

    /**
     * 按渲染调用覆盖的 cosmic UVs。非 null 时替代全局 ClientEvent.cosmicUVs。
     * 用于让不同方块使用不同星图纹理。
     */
    public static FloatBuffer cosmicUVsOverride = null;

    // --- 方块级 shader 参数覆盖（默认值保持原版行为） ---
    public static float starDensityOverride = 1.0f;
    public static float starSizeOverride = 1.0f;
    public static float colorShiftOverride = 0.0f;
    public static float autoRotateOverride = 0.0f;
    public static float starSharpnessOverride = 1.0f;
    public static float starThresholdOverride = 0.0f;
    public static float starGlowOverride = 0.0f;

    static {
        shaderCallback = new ShaderCallback() {
            @Override
            public void call(int shader) {
                Minecraft mc = Minecraft.getMinecraft();
                float yaw = 0;
                float pitch = 0;
                float scale = 1.0f;

                if (!inventoryRender) {
                    yaw = (float) ((mc.player.rotationYaw * 2 * Math.PI) / 360.0);
                    pitch = -(float) ((mc.player.rotationPitch * 2 * Math.PI) / 360.0);
                } else {
                    scale = 25.0f;
                }

                int x = ARBShaderObjects.glGetUniformLocationARB(shader, "yaw");
                ARBShaderObjects.glUniform1fARB(x, yaw);

                int z = ARBShaderObjects.glGetUniformLocationARB(shader, "pitch");
                ARBShaderObjects.glUniform1fARB(z, pitch);

                int l = ARBShaderObjects.glGetUniformLocationARB(shader, "lightlevel");
                ARBShaderObjects.glUniform3fARB(l, lightlevel[0], lightlevel[1], lightlevel[2]);

                int lightmix = ARBShaderObjects.glGetUniformLocationARB(shader, "lightmix");
                ARBShaderObjects.glUniform1fARB(lightmix, 0.2f);

                int uvs = ARBShaderObjects.glGetUniformLocationARB(shader, "cosmicuvs");
                FloatBuffer buf = cosmicUVsOverride != null ? cosmicUVsOverride : ClientEvent.cosmicUVs;
                ARBShaderObjects.glUniformMatrix2ARB(uvs, false, buf);

                int s = ARBShaderObjects.glGetUniformLocationARB(shader, "externalScale");
                ARBShaderObjects.glUniform1fARB(s, scale);

                int o = ARBShaderObjects.glGetUniformLocationARB(shader, "opacity");
                ARBShaderObjects.glUniform1fARB(o, cosmicOpacity);

                // 方块级自定义参数
                int sd = ARBShaderObjects.glGetUniformLocationARB(shader, "starDensity");
                ARBShaderObjects.glUniform1fARB(sd, starDensityOverride);

                int ss = ARBShaderObjects.glGetUniformLocationARB(shader, "starSize");
                ARBShaderObjects.glUniform1fARB(ss, starSizeOverride);

                int cs = ARBShaderObjects.glGetUniformLocationARB(shader, "colorShift");
                ARBShaderObjects.glUniform1fARB(cs, colorShiftOverride);

                int ar = ARBShaderObjects.glGetUniformLocationARB(shader, "autoRotate");
                ARBShaderObjects.glUniform1fARB(ar, autoRotateOverride);

                int sp = ARBShaderObjects.glGetUniformLocationARB(shader, "starSharpness");
                ARBShaderObjects.glUniform1fARB(sp, starSharpnessOverride);

                int st = ARBShaderObjects.glGetUniformLocationARB(shader, "starThreshold");
                ARBShaderObjects.glUniform1fARB(st, starThresholdOverride);

                int sg = ARBShaderObjects.glGetUniformLocationARB(shader, "starGlow");
                ARBShaderObjects.glUniform1fARB(sg, starGlowOverride);
            }
        };
    }

    /**
     * 重置所有方块级覆盖参数为默认值
     */
    public static void resetOverrides() {
        cosmicUVsOverride = null;
        starDensityOverride = 1.0f;
        starSizeOverride = 1.0f;
        colorShiftOverride = 0.0f;
        autoRotateOverride = 0.0f;
        starSharpnessOverride = 1.0f;
        starThresholdOverride = 0.0f;
        starGlowOverride = 0.0f;
    }

    /**
     * 根据给定星图 sprite 构建 cosmicUVs FloatBuffer（10 槽全部填入同一 sprite 的 UV）
     */
    public static FloatBuffer buildCosmicUVs(TextureAtlasSprite starSprite) {
        return buildMixedCosmicUVs(starSprite, starSprite, 10);
    }

    /**
     * 构建混合 cosmicUVs：前 activeSlots 个槽用 starSprite，其余用 blankSprite。
     * activeSlots=10 等价于全部用 starSprite。
     */
    public static FloatBuffer buildMixedCosmicUVs(TextureAtlasSprite starSprite, TextureAtlasSprite blankSprite, int activeSlots) {
        FloatBuffer buf = BufferUtils.createFloatBuffer(4 * 10);
        for (int i = 0; i < 10; i++) {
            TextureAtlasSprite sprite = (i < activeSlots) ? starSprite : blankSprite;
            buf.put(sprite.getMinU());
            buf.put(sprite.getMinV());
            buf.put(sprite.getMaxU());
            buf.put(sprite.getMaxV());
        }
        buf.flip();
        return buf;
    }

    public static void useShader() {
        ShaderHelper.useShader(ShaderHelper.cosmicShader, shaderCallback);
    }

    public static void releaseShader() {
        ShaderHelper.releaseShader();
    }

    public static void setLightFromLocation(World world, BlockPos pos) {
        if (world == null) {
            setLightLevel(1.0f);
            return;
        }

        int coord = world.getCombinedLight(pos, 0);

        int[] map = ReflectionHelper.getLightmapColors();
        if (map == null) {
            setLightLevel(1.0f);
            return;
        }

        int mx = (coord % 65536) / 16;
        int my = (coord / 65536) / 16;

        int lightcolour = map[my * 16 + mx];

        setLightLevel(((lightcolour >> 16) & 0xFF) / 256.0f,
                ((lightcolour >> 8) & 0xFF) / 256.0f,
                ((lightcolour) & 0xFF) / 256.0f);
    }

    public static void setLightLevel(float level) {
        setLightLevel(level, level, level);
    }

    public static void setLightLevel(float r, float g, float b) {
        lightlevel[0] = Math.max(0.0f, Math.min(1.0f, r));
        lightlevel[1] = Math.max(0.0f, Math.min(1.0f, g));
        lightlevel[2] = Math.max(0.0f, Math.min(1.0f, b));
    }
}
