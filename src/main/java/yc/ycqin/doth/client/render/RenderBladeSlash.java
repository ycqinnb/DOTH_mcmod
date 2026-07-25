package yc.ycqin.doth.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleCrit;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.*;

/**
 * 白色刀光特效渲染器
 * 在目标位置生成十字交叉的白色弧形刀光粒子
 */
@SideOnly(Side.CLIENT)
public class RenderBladeSlash {
    private static final List<BladeSlashEffect> activeEffects = new ArrayList<>();
    private static final List<SlicePlaneEffect> slicePlanes = new ArrayList<>();
    private static class BladeSlashEffect {
        final Vec3d position;
        final Vec3d normal;
        final Vec3d perp1, perp2;
        final int sliceCount;
        int ticksRemaining;
        BladeSlashEffect(Vec3d pos, Vec3d norm, int slices) {
            this.position = pos;
            this.normal = norm;
            this.sliceCount = slices;
            this.ticksRemaining = 20;
            if (Math.abs(norm.x) < 0.9) {
                this.perp1 = new Vec3d(1, 0, 0).crossProduct(norm).normalize();
            } else {
                this.perp1 = new Vec3d(0, 1, 0).crossProduct(norm).normalize();
            }
            this.perp2 = norm.crossProduct(this.perp1).normalize();
        }
    }

    private static class SlicePlaneEffect {
        final Vec3d center;        // 平面中心点（世界坐标）
        final Vec3d normal;
        final Vec3d perp1, perp2;  // 平面上两个正交方向
        float radius;
        int ticksRemaining;
        SlicePlaneEffect(Vec3d center, Vec3d normal, float radius) {
            this.center = center;
            this.normal = normal.normalize();
            // 构建两个垂直轴
            if (Math.abs(this.normal.x) < 0.9) {
                this.perp1 = new Vec3d(1, 0, 0).crossProduct(this.normal).normalize();
            } else {
                this.perp1 = new Vec3d(0, 1, 0).crossProduct(this.normal).normalize();
            }
            this.perp2 = this.normal.crossProduct(this.perp1).normalize();
            this.radius = radius;
            this.ticksRemaining = 15;   // 刀光持续帧数
        }
    }
    /** 由 SPacketDragonSlash 触发 */
    public static void spawnBladeParticles(Vec3d pos, Vec3d normal, int sliceCount) {
        activeEffects.add(new BladeSlashEffect(pos, normal, sliceCount));
        World world = Minecraft.getMinecraft().world;
        Random rand = world.rand;
        Vec3d perp1, perp2;
        if (Math.abs(normal.x) < 0.9) {
            perp1 = new Vec3d(1, 0, 0).crossProduct(normal).normalize();
        } else {
            perp1 = new Vec3d(0, 1, 0).crossProduct(normal).normalize();
        }
        perp2 = normal.crossProduct(perp1).normalize();
        // 白色魔法暴击粒子（刀光主体）
        for (int i = 0; i < 100; i++) {
            double angle = (i / 100.0) * Math.PI * 2;
            double radius = 0.5 + rand.nextDouble() * 2.5;
            double normalOff = (rand.nextDouble() - 0.5) * 3.0;
            Vec3d p = pos
                    .add(perp1.scale(Math.cos(angle) * radius))
                    .add(perp2.scale(Math.sin(angle) * radius))
                    .add(normal.scale(normalOff));
            world.spawnParticle(EnumParticleTypes.CRIT_MAGIC,
                    p.x, p.y, p.z,
                    (rand.nextDouble() - 0.5) * 0.15,
                    (rand.nextDouble() - 0.5) * 0.15,
                    (rand.nextDouble() - 0.5) * 0.15);
        }
        // 白色烟雾残留
        for (int i = 0; i < 30; i++) {
            double x = pos.x + (rand.nextDouble() - 0.5) * 3.0;
            double y = pos.y + (rand.nextDouble() - 0.5) * 3.0;
            double z = pos.z + (rand.nextDouble() - 0.5) * 3.0;
            world.spawnParticle(EnumParticleTypes.CLOUD, x, y, z, 0, 0.01, 0);
        }
        // 核心火花
        for (int i = 0; i < 20; i++) {
            world.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK,
                    pos.x, pos.y, pos.z,
                    (rand.nextDouble() - 0.5) * 0.3,
                    (rand.nextDouble() - 0.5) * 0.3,
                    (rand.nextDouble() - 0.5) * 0.3);
        }
        // 音效
        world.playSound(pos.x, pos.y, pos.z,
                SoundEvent.REGISTRY.getObject(new ResourceLocation("minecraft", "entity.player.attack.sweep")),
                SoundCategory.PLAYERS, 2.0F, 0.5F, false);
    }
    /**
     * 添加切面圆环刀光（由 SPacketDragonSlash 调用）
     * @param center 受害者中心位置
     * @param normal 俯冲方向（法向量）
     * @param offsets 各平面沿法向量的偏移
     */
    public static void addSlicePlanes(Vec3d center, Vec3d normal, float[] offsets) {
        float entityWidth = 0.8F; // 近似实体宽度
        Vec3d n = normal.normalize();
        for (float off : offsets) {
            Vec3d planeCenter = center.add(n.scale(off));
            slicePlanes.add(new SlicePlaneEffect(planeCenter, n, entityWidth * 1.2F));
        }
    }
    /**
     * 渲染所有刀光（弧形 + 切面圆环）
     */
    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        float partialTicks = event.getPartialTicks();
        Entity viewer = Minecraft.getMinecraft().getRenderViewEntity();
        if (viewer == null) return;
        double vx = viewer.lastTickPosX + (viewer.posX - viewer.lastTickPosX) * partialTicks;
        double vy = viewer.lastTickPosY + (viewer.posY - viewer.lastTickPosY) * partialTicks;
        double vz = viewer.lastTickPosZ + (viewer.posZ - viewer.lastTickPosZ) * partialTicks;
        GlStateManager.pushMatrix();
        GlStateManager.translate(-vx, -vy, -vz);
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        GlStateManager.depthMask(false);
        GlStateManager.glLineWidth(4.0F); // 粗线
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        // --- 绘制切面圆环刀光 ---
        Iterator<SlicePlaneEffect> it = slicePlanes.iterator();
        while (it.hasNext()) {
            SlicePlaneEffect sp = it.next();
            sp.ticksRemaining--;
            if (sp.ticksRemaining <= 0) {
                it.remove();
                continue;
            }
            float alpha = sp.ticksRemaining / 15.0F;
            int segments = 40;
            buf.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i < segments; i++) {
                double angle = (i / (double) segments) * Math.PI * 2;
                Vec3d pt = sp.center
                        .add(sp.perp1.scale(Math.cos(angle) * sp.radius))
                        .add(sp.perp2.scale(Math.sin(angle) * sp.radius));
                buf.pos(pt.x, pt.y, pt.z)
                        .color(1.0F, 1.0F, 1.0F, alpha * 0.9F)
                        .endVertex();
            }
            tess.draw();
            // 加个十字星形强化视觉
            buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
            for (int k = 0; k < 2; k++) {
                Vec3d dir = k == 0 ? sp.perp1 : sp.perp2;
                Vec3d p1 = sp.center.add(dir.scale(sp.radius));
                Vec3d p2 = sp.center.subtract(dir.scale(sp.radius));
                buf.pos(p1.x, p1.y, p1.z).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
                buf.pos(p2.x, p2.y, p2.z).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
            }
            tess.draw();
        }
        GlStateManager.glLineWidth(1.0F);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}