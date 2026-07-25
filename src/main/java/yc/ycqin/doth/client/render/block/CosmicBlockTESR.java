package yc.ycqin.doth.client.render.block;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import yc.ycqin.doth.client.render.shader.CosmicShaderHelper;
import yc.ycqin.doth.common.block.TileEntityCosmic;
import yc.ycqin.doth.event.ClientEvent;

/**
 * 宇宙（cosmic）着色器方块 TESR。
 * <p>
 * 方块本体由 chunk 渲染管线处理，此 TESR 负责第二 pass：叠加星云效果。
 * 手动构建 1×1×1 立方体（ITEM 顶点格式，带法线），用 mask sprite 作为 UV 源，
 * 与 {@code CosmicItemRender} 中用 {@code ItemQuadBakery.bakeItem()} 构建 mask 模型的逻辑完全对应。
 */
public class CosmicBlockTESR extends TileEntitySpecialRenderer<TileEntityCosmic> {

    @Override
    public void render(TileEntityCosmic te, double x, double y, double z,
                       float partialTicks, int destroyStage, float alpha) {

        World world = te.getWorld();
        BlockPos pos = te.getPos();
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        if (!(block instanceof IBlockCosmicRenderer)) return;
        IBlockCosmicRenderer cbr = (IBlockCosmicRenderer) block;
        TextureAtlasSprite sprite = cbr.getMaskTexture(state);
        if (sprite == null) return;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        // 与 CosmicItemRender#renderSimple 使用相同的 GL 状态
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableAlpha();
        // 用 LEQUAL + polygon offset 替代 EQUAL，避免 chunk 渲染与 TESR 的深度精度差异
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.enablePolygonOffset();
        GlStateManager.doPolygonOffset(-1.0F, -1.0F);

        CosmicShaderHelper.cosmicOpacity = cbr.getMaskOpacity(state);
        CosmicShaderHelper.setLightFromLocation(world, pos);

        // 使用方块指定的星图纹理和参数
        TextureAtlasSprite starSprite = cbr.getStarTexture(state);
        int slotCount = cbr.getStarSlotCount(state);
        CosmicShaderHelper.cosmicUVsOverride = CosmicShaderHelper.buildMixedCosmicUVs(
                starSprite, ClientEvent.BLANK, slotCount);
        CosmicShaderHelper.starDensityOverride = cbr.getStarDensity(state);
        CosmicShaderHelper.starSizeOverride = cbr.getStarSize(state);
        CosmicShaderHelper.colorShiftOverride = cbr.getColorShift(state);
        CosmicShaderHelper.autoRotateOverride = cbr.getAutoRotate(state);
        CosmicShaderHelper.starSharpnessOverride = cbr.getStarSharpness(state);
        CosmicShaderHelper.starThresholdOverride = cbr.getStarThreshold(state);
        CosmicShaderHelper.starGlowOverride = cbr.getStarGlow(state);
        CosmicShaderHelper.useShader();

        drawMaskCube(sprite);

        CosmicShaderHelper.releaseShader();
        CosmicShaderHelper.resetOverrides();

        GlStateManager.doPolygonOffset(0.0F, 0.0F);
        GlStateManager.disablePolygonOffset();
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();

        GlStateManager.popMatrix();
    }

    /**
     * 用 mask sprite 构建一个 1×1×1 立方体并渲染。
     * 顶点格式为 ITEM（POS+COLOR+TEX+NORMAL+PAD），与 cosmic.vert 需要法线的要求一致。
     * 逻辑对应 CosmicItemRender 里 ItemQuadBakery.bakeItem() 构建 mask 模型的步骤。
     */
    private static void drawMaskCube(TextureAtlasSprite sprite) {
        float u0 = sprite.getMinU();
        float v0 = sprite.getMinV();
        float u1 = sprite.getMaxU();
        float v1 = sprite.getMaxV();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.ITEM);

        // 六个面，颜色全白(255,255,255,255)，让 shader 自己做光照计算

        // Y- (底面), normal (0, -1, 0)
        putFace(buf, 0,0,0, 1,0,0, 1,0,1, 0,0,1, u0,v0, u1,v0, u1,v1, u0,v1, 255,255,255,255, 0,-1,0);
        // Y+ (顶面), normal (0, 1, 0)
        putFace(buf, 0,1,1, 1,1,1, 1,1,0, 0,1,0, u0,v0, u1,v0, u1,v1, u0,v1, 255,255,255,255, 0,1,0);
        // Z- (北), normal (0, 0, -1)
        putFace(buf, 0,0,0, 0,1,0, 1,1,0, 1,0,0, u0,v0, u0,v1, u1,v1, u1,v0, 255,255,255,255, 0,0,-1);
        // Z+ (南), normal (0, 0, 1)
        putFace(buf, 1,0,1, 1,1,1, 0,1,1, 0,0,1, u0,v0, u0,v1, u1,v1, u1,v0, 255,255,255,255, 0,0,1);
        // X- (西), normal (-1, 0, 0)
        putFace(buf, 0,0,1, 0,1,1, 0,1,0, 0,0,0, u0,v0, u0,v1, u1,v1, u1,v0, 255,255,255,255, -1,0,0);
        // X+ (东), normal (1, 0, 0)
        putFace(buf, 1,0,0, 1,1,0, 1,1,1, 1,0,1, u0,v0, u0,v1, u1,v1, u1,v0, 255,255,255,255, 1,0,0);

        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        tess.draw();
    }

    private static void putFace(BufferBuilder buf,
                                float x0,float y0,float z0, float x1,float y1,float z1,
                                float x2,float y2,float z2, float x3,float y3,float z3,
                                float u0,float v0, float u1,float v1,
                                float u2,float v2, float u3,float v3,
                                int r,int g,int b,int a, int nx,int ny,int nz) {
        buf.pos(x0, y0, z0).color(r, g, b, a).tex(u0, v0).normal(nx, ny, nz).endVertex();
        buf.pos(x1, y1, z1).color(r, g, b, a).tex(u1, v1).normal(nx, ny, nz).endVertex();
        buf.pos(x2, y2, z2).color(r, g, b, a).tex(u2, v2).normal(nx, ny, nz).endVertex();
        buf.pos(x3, y3, z3).color(r, g, b, a).tex(u3, v3).normal(nx, ny, nz).endVertex();
    }
}
