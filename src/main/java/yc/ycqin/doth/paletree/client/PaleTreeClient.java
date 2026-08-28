package yc.ycqin.doth.paletree.client;

import java.util.Random;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.paletree.PaleTreeRegistry;
import yc.ycqin.doth.paletree.tile.TilePaleCore;

/**
 * 苍白巨树客户端：
 * 1. 注册物品模型（ModelRegistryEvent）
 * 2. 光柱渲染（RenderWorldLastEvent 全局绘制，不受 255 高度限制、不受区块剔除影响）：
 *    - 树身淡蓝色光晕：4 个交叉垂直面，从树根到树顶
 *    - 树冠顶部水平光晕环
 *    全部使用加法混合（additive），颜色贴合雪国的淡蓝
 * 3. 树心上方 50 格的"冰晶星系"特效：
 *    - 中心大冰晶：交叉菱形多面体，缓慢自转 + 呼吸脉动
 *    - 白色小冰晶沿倾斜轨道环绕中心，模拟行星公转
 *    - 大冰晶向下方四周发散旋转的淡蓝色光线（参考蓝C小剑剑掉落物光效：
 *      三角光扇 + 加法混合 + 整体慢速旋转，刻意放慢不晕眼）
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = DOTHMod.MODID, value = Side.CLIENT)
public class PaleTreeClient {

    private static final float R = 0.55F;
    private static final float G = 0.78F;
    private static final float B = 1.0F;

    /** 树心上方特效中心的高度偏移（格） */
    private static final int CRYSTAL_CENTER_OFFSET = 50;

    @SubscribeEvent
    public static void onModelRegistry(ModelRegistryEvent event) {
        registerItemModel(PaleTreeRegistry.PALE_LOG);
        registerItemModel(PaleTreeRegistry.PALE_LEAVES);
        registerItemModel(PaleTreeRegistry.PALE_SAPLING);
        registerItemModel(PaleTreeRegistry.PALE_CORE);
    }

    private static void registerItemModel(net.minecraft.block.Block block) {
        Item item = Item.getItemFromBlock(block);
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.world;
        Entity view = mc.getRenderViewEntity();
        if (world == null || view == null) {
            return;
        }
        float pt = event.getPartialTicks();
        double vx = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        double vy = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        double vz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;

        for (TileEntity te : world.loadedTileEntityList) {
            if (te instanceof TilePaleCore) {
                renderTree((TilePaleCore) te, vx, vy, vz, pt);
            }
        }
    }

    // ================= 近距离：光柱 / 光晕 / 冰晶星系 =================

    private static void renderTree(TilePaleCore te, double vx, double vy, double vz, float pt) {
        BlockPos p = te.getPos();
        double x = p.getX() + 0.5 - vx;
        double y = p.getY() - vy;
        double z = p.getZ() + 0.5 - vz;
        int baseY = te.getBaseY();
        double trunkBase = baseY - p.getY() + 0.5;
        double trunkTop = 1.0;
        long t = te.getWorld().getTotalWorldTime();
        float pulse = 0.82F + 0.18F * (float) Math.sin((t + pt) / 22.0);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, 0, z);
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);

        float[][] dirs = {{1, 0}, {0.7071F, 0.7071F}, {0, 1}, {-0.7071F, 0.7071F}};

        // 1) 树身光晕：从树根到树顶，4 个交叉面（无真光源，靠它撑起发光感）
        for (float[] d : dirs) {
            drawVQuad(d[0], d[1], 4.5, trunkBase, trunkTop, 0.085F * pulse, 0.065F * pulse);
        }

        // 2) 树冠顶部光晕环
        drawHaloRing(16.5, 2.2, 0.10F * pulse);

        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();

        // 4) 树心上方 50 格：冰晶星系特效
        renderCrystalSystem(te, vx, vy, vz, pt);
    }

    private static void drawVQuad(float dx, float dz, double hw, double y0, double y1, float a0, float a1) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
        buf.pos(dx * hw, y0, dz * hw).color(R, G, B, a0).endVertex();
        buf.pos(-dx * hw, y0, -dz * hw).color(R, G, B, a0).endVertex();
        buf.pos(-dx * hw, y1, -dz * hw).color(R, G, B, a1).endVertex();
        buf.pos(dx * hw, y1, dz * hw).color(R, G, B, a1).endVertex();
        tess.draw();
    }

    private static void drawHaloRing(double radius, double y, float alpha) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
        int segs = 24;
        for (int i = 0; i < segs; i++) {
            double a1 = i * Math.PI * 2.0 / segs;
            double a2 = (i + 1) * Math.PI * 2.0 / segs;
            double x1 = Math.cos(a1) * radius, z1 = Math.sin(a1) * radius;
            double x2 = Math.cos(a2) * radius, z2 = Math.sin(a2) * radius;
            buf.pos(0, y, 0).color(0.6F, 0.82F, 1.0F, alpha).endVertex();
            buf.pos(x1, y, z1).color(0.6F, 0.82F, 1.0F, alpha).endVertex();
            buf.pos(x2, y, z2).color(0.6F, 0.82F, 1.0F, alpha).endVertex();
            buf.pos(0, y, 0).color(0.6F, 0.82F, 1.0F, alpha).endVertex();
        }
        tess.draw();
    }

    // ================= 冰晶星系：中心大冰晶 + 环绕冰晶 + 旋转光线 =================

    /**
     * 树心上方 50 格处的天体特效：
     * 中心大冰晶缓慢自转，白色小冰晶沿倾斜轨道公转，
     * 大冰晶向下四周放射淡蓝色旋转光线（三角光扇，加法混合，整体慢速旋转）。
     */
    private static void renderCrystalSystem(TilePaleCore te, double vx, double vy, double vz, float pt) {
        BlockPos p = te.getPos();
        double cx = p.getX() + 0.5 - vx;
        double cy = p.getY() + CRYSTAL_CENTER_OFFSET + 0.5 - vy;
        double cz = p.getZ() + 0.5 - vz;
        float time = te.getWorld().getTotalWorldTime() + pt;
        long seed = te.getSeed();

        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy, cz);
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        float pulse = 0.9F + 0.1F * (float) Math.sin(time / 36.0);

        // 1) 向下四周旋转的淡蓝色光线
        drawRotatingRays(time, seed, pulse);
        // 2) 星系底部水平光晕环（半径接近树冠大小）
        drawHaloRing(11.5, -5.5, 0.08F * pulse);
        // 3) 中心大冰晶
        drawCenterCrystal(time, pulse);
        // 4) 环绕白色小冰晶
        drawOrbitingCrystals(time, seed, pulse);

        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    /** 从中心向下四周发散的淡蓝色光扇：整体绕 Y 轴慢速旋转，每束光带独立摆动 */
    private static void drawRotatingRays(float time, long seed, float pulse) {
        Random r = new Random(seed ^ 0x5EEDL);
        int rayCount = 16;
        // 整体旋转：0.0055 rad/tick ≈ 每秒 0.11 rad，约 57 秒一圈，刻意放慢
        double rot = time * 0.0055;
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        for (int i = 0; i < rayCount; i++) {
            double baseAng = i * (Math.PI * 2.0 / rayCount) + r.nextDouble() * 0.4;
            double ang = rot + baseAng + Math.sin(time * 0.009 + i * 1.7) * 0.10;
            // 向下倾斜角：0.45~1.15 rad（约 26°~66°，向下方四周斜射）
            double tilt = 0.75 + 0.32 * Math.sin(time * 0.013 + i * 2.3) + (r.nextDouble() - 0.5) * 0.15;
            double len = 13.0 + 6.0 * Math.sin(time * 0.011 + i * 1.9) + r.nextDouble() * 4.0;
            double w = 0.9 + 0.5 * Math.sin(time * 0.016 + i * 1.1);
            double dx = Math.sin(tilt) * Math.cos(ang);
            double dy = -Math.cos(tilt);
            double dz = Math.sin(tilt) * Math.sin(ang);
            double tx = dx * len, ty = dy * len, tz = dz * len;

            float ar = 0.30F * pulse;
            buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
            buf.pos(0, 0, 0).color(0.62F, 0.84F, 1.0F, ar).endVertex();
            buf.pos(tx - 0.7 * w, ty, tz - 0.5 * w).color(0.55F, 0.78F, 1.0F, 0.0F).endVertex();
            buf.pos(tx, ty + w, tz).color(0.55F, 0.78F, 1.0F, 0.0F).endVertex();
            buf.pos(tx + 0.7 * w, ty, tz + 0.5 * w).color(0.55F, 0.78F, 1.0F, 0.0F).endVertex();
            buf.pos(tx - 0.7 * w, ty, tz - 0.5 * w).color(0.55F, 0.78F, 1.0F, 0.0F).endVertex();
            tess.draw();
        }
    }

    /** 中心大冰晶：3 个交叉立菱形 + 1 个水平菱形 + 中心亮点，缓慢自转，体积接近树冠 */
    private static void drawCenterCrystal(float time, float pulse) {
        double rot = time * 0.007; // 缓慢自转，约 45 秒一圈
        double s = 5.8 + 0.4 * Math.sin(time / 26.0);

        GlStateManager.pushMatrix();
        GlStateManager.rotate((float) Math.toDegrees(rot), 0.0F, 1.0F, 0.0F);
        for (int i = 0; i < 3; i++) {
            drawDiamondFan(s, 0.42F * pulse, 1.0F, 0.98F, 0.92F, 0.86F, 0.92F, 1.0F);
            GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
        }
        // 水平菱形（错开 45°，避免与立菱形重叠成规整十字）
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
        drawDiamondFan(s * 0.85, 0.35F * pulse, 1.0F, 0.98F, 0.92F, 0.86F, 0.92F, 1.0F);
        GlStateManager.popMatrix();

        // 中心亮点（反方向微旋，与外壳形成层次）
        GlStateManager.pushMatrix();
        GlStateManager.rotate((float) Math.toDegrees(-rot * 1.6), 0.0F, 1.0F, 0.0F);
        drawDiamondFan(2.0, 0.85F * pulse, 1.0F, 1.0F, 1.0F, 0.95F, 0.97F, 1.0F);
        GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
        drawDiamondFan(2.0, 0.7F * pulse, 1.0F, 1.0F, 1.0F, 0.95F, 0.97F, 1.0F);
        GlStateManager.popMatrix();
    }

    /** 白色小冰晶：沿倾斜轨道公转，自带自转，模拟行星环绕，轨道范围贴近树冠大小 */
    private static void drawOrbitingCrystals(float time, long seed, float pulse) {
        Random r = new Random(seed);
        int count = 8;
        for (int i = 0; i < count; i++) {
            double radius = 8.5 + r.nextDouble() * 6.0;      // 轨道半径 8.5 ~ 14.5
            double tiltX = (r.nextDouble() - 0.5) * 1.0;     // 轨道平面倾角（绕X）
            double tiltZ = (r.nextDouble() - 0.5) * 1.0;     // 轨道平面倾角（绕Z）
            double phase = r.nextDouble() * Math.PI * 2.0;
            double speed = 0.0035 + r.nextDouble() * 0.0045; // 公转：约 60~150 秒一圈
            double selfRot = (r.nextDouble() - 0.5) * 0.02;  // 自转
            double size = 1.0 + r.nextDouble() * 0.8;        // 1.0 ~ 1.8

            double a = phase + speed * time;
            double x0 = Math.cos(a) * radius;
            double z0 = Math.sin(a) * radius;
            // 轨道平面倾斜：先绕 X 再绕 Z
            double y1 = -z0 * Math.sin(tiltX);
            double z1 = z0 * Math.cos(tiltX);
            double x2 = x0 * Math.cos(tiltZ) - y1 * Math.sin(tiltZ);
            double y2 = x0 * Math.sin(tiltZ) + y1 * Math.cos(tiltZ);
            double z2 = z1; // 绕 Z 轴旋转不影响 Z 分量

            GlStateManager.pushMatrix();
            GlStateManager.translate(x2, y2, z2);
            GlStateManager.rotate((float) Math.toDegrees(selfRot * time), 0.0F, 1.0F, 0.0F);
            // 交叉菱形：立着 + 水平，构成白色冰晶
            drawDiamondFan(size, 0.8F * pulse, 1.0F, 0.99F, 0.97F, 0.88F, 0.94F, 1.0F);
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            drawDiamondFan(size * 0.75, 0.6F * pulse, 1.0F, 0.99F, 0.97F, 0.88F, 0.94F, 1.0F);
            GlStateManager.popMatrix();
        }
    }

    /**
     * 绘制一个"菱形光扇"：中心点 + 4 个顶点（上下左右），
     * 中心亮、边缘渐隐，加法混合下呈现柔和的晶体光芒。
     */
    private static void drawDiamondFan(double s, float alpha,
                                       float cR, float cG, float cB,
                                       float eR, float eG, float eB) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buf.pos(0, 0, 0).color(cR, cG, cB, alpha).endVertex();
        buf.pos(0, s, 0).color(eR, eG, eB, 0.0F).endVertex();
        buf.pos(s, 0, 0).color(eR, eG, eB, 0.0F).endVertex();
        buf.pos(0, -s, 0).color(eR, eG, eB, 0.0F).endVertex();
        buf.pos(-s, 0, 0).color(eR, eG, eB, 0.0F).endVertex();
        tess.draw();
    }
}
