package yc.ycqin.doth.client.render;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.obj.OBJLoader;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;
import slimeknights.tconstruct.library.fluid.FluidColored;
import yc.ycqin.doth.common.entity.tileEntity.TileEntityAltarController;


import java.util.Random;
import java.util.Set;

@SideOnly(Side.CLIENT)
public class RenderAltarController extends TileEntitySpecialRenderer<TileEntityAltarController> {
    private static final int FRAME_COUNT = 48;
    private IBakedModel[] frames = new IBakedModel[FRAME_COUNT];

    private void loadFrames() {
        if (frames[0] != null) return;

        for (int i = 0; i < FRAME_COUNT; i++) {
            String name = String.format(
                    "doth:models/block/jitan%04d.obj",
                    i + 1
            );

            try {
                ResourceLocation modelLoc =
                        new ResourceLocation(name);

                IModel raw = OBJLoader.INSTANCE.loadModel(modelLoc);

                if (raw instanceof OBJModel) {
                    raw = ((OBJModel) raw).process(
                            ImmutableMap.of("flip-v", "true"));
                }

                IModel retextured =
                        raw.retexture(ImmutableMap.of(
                                "Material_0",
                                "doth:blocks/jitan"
                        ));

                frames[i] = retextured.bake(
                        TRSRTransformation.identity(),
                        DefaultVertexFormats.ITEM,
                        loc -> Minecraft.getMinecraft()
                                .getTextureMapBlocks()
                                .getAtlasSprite(loc.toString())
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void render(TileEntityAltarController te,
                       double x,
                       double y,
                       double z,
                       float partialTicks,
                       int destroyStage,
                       float alpha) {

        if (te == null || te.getWorld() == null)
            return;
        GlStateManager.disableCull();

        loadFrames();

        long ms = Minecraft.getSystemTime();

        int frame =
                (int)((ms / 41.6667) % 48);
        IBakedModel model = frames[frame];

        GlStateManager.pushMatrix();

        GlStateManager.translate(x + 0.5, y, z + 0.5);

        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

        GlStateManager.disableLighting();

        Tessellator tess = Tessellator.getInstance();

        BufferBuilder buffer = tess.getBuffer();

        buffer.begin(GL11.GL_QUADS,
                DefaultVertexFormats.POSITION_TEX
        );



        for (BakedQuad quad : model.getQuads(null, null, 0L)) {
            drawQuad(buffer, quad);
        }

        for (EnumFacing face : EnumFacing.values()) {
            for (BakedQuad quad : model.getQuads(null, face, 0L)) {
                drawQuad(buffer, quad);
            }
        }

        tess.draw();
        if (te != null && te.getTank().getFluidAmount() > 0) {
            FluidStack fluid = te.getTank().getFluid();
            if (fluid != null && fluid.getFluid() instanceof FluidColored) {
                FluidColored blood = (FluidColored) fluid.getFluid();
                int color = blood.getColor(fluid);
                float r = ((color >> 16) & 0xFF) / 255.0F;
                float g = ((color >> 8) & 0xFF) / 255.0F;
                float b = (color & 0xFF) / 255.0F;
                renderBloodSurface(te, x, y, z, r, g, b);
            } else {
                // 默认红色
                renderBloodSurface(te, x, y, z, 1.0F, 0.2F, 0.2F);
            }
        }

        // 渲染悬浮物品（6 槽位环绕排列，每个槽位一种物品）
        net.minecraftforge.items.IItemHandler inv = te.getCapability(
                net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
        if (inv != null) {
            int count = 0;
            for (int i = 0; i < inv.getSlots(); i++) {
                if (!inv.getStackInSlot(i).isEmpty()) count++;
            }
            int idx = 0;
            long time = te.getWorld().getTotalWorldTime();
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack item = inv.getStackInSlot(i);
                if (item.isEmpty()) continue;
                double angle = (time + partialTicks) * 0.02
                        + (count > 1 ? idx * Math.PI * 2.0 / count : 0);
                double ox = Math.cos(angle) * 0.35;
                double oz = Math.sin(angle) * 0.35;
                GlStateManager.pushMatrix();
                GlStateManager.translate(x + 0.5 + ox, y + 0.8, z + 0.5 + oz); // 调整高度至模型内部
                GlStateManager.rotate((time + partialTicks) * 2, 0, 1, 0);
                GlStateManager.scale(1.1f, 1.1f, 1.1f);
                Minecraft.getMinecraft().getRenderItem().renderItem(item, ItemCameraTransforms.TransformType.GROUND);
                GlStateManager.popMatrix();
                idx++;
            }
        }

        renderTransformProgress(te,x,y,z,partialTicks);

        Set<Integer> victims = te.getActiveVictims();
        for (int id : victims) {
            Entity target = te.getWorld().getEntityByID(id);
            if (target instanceof EntityLivingBase && target.isEntityAlive()) {
                renderTentacleParticles(te, (EntityLivingBase) target, partialTicks);
            }
        }

        // EntityVodo 献祭：绿色光柱（Vodo↔玩家直连 + 两端向外辐射）
        renderVodoBeams(te, x, y, z, partialTicks);

        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    private void drawQuad(BufferBuilder buffer, BakedQuad quad) {
        int[] data = quad.getVertexData();
        int stride = data.length / 4;
        for (int i = 0; i < 4; i++) {
            int offset = i * stride;
            float x = Float.intBitsToFloat(data[offset]);
            float y = Float.intBitsToFloat(data[offset + 1]);
            float z = Float.intBitsToFloat(data[offset + 2]);
            float u = Float.intBitsToFloat(data[offset + 4]);
            float v = Float.intBitsToFloat(data[offset + 5]);
            buffer.pos(x, y, z).tex(u, v).endVertex();
        }
    }

    private void renderBloodSurface(TileEntityAltarController te, double x, double y, double z, float r, float g, float b) {
        FluidStack stack = te.getTank().getFluid();
        if (stack == null) return;

        int amount = te.getTank().getFluidAmount();
        int capacity = te.getTank().getCapacity();

        if (capacity <= 0) return;

        float fillRatio = Math.min(1.0F, (float) amount / (float) capacity);

        float minHeight = 0.20F;
        float maxHeight = 0.50F;

        float height =
                minHeight +
                        (maxHeight - minHeight) * fillRatio;

        TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(stack.getFluid().getStill(stack).toString());

        if (sprite == null)
            return;

        int color = stack.getFluid().getColor(stack);

        float red = ((color >> 16) & 255) / 255F;
        float green = ((color >> 8) & 255) / 255F;
        float blue = (color & 255) / 255F;
        float alpha = 1.0F;

        float minU = sprite.getMinU();
        float maxU = sprite.getMaxU();
        float minV = sprite.getMinV();
        float maxV = sprite.getMaxV();

        Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(
                        TextureMap.LOCATION_BLOCKS_TEXTURE
                );

        GlStateManager.pushMatrix();
        GlStateManager.translate(
                0.0D,
                height,
                0.0D
        );

        GlStateManager.disableLighting();

        GlStateManager.enableBlend();

        GlStateManager.blendFunc(
                GL11.GL_SRC_ALPHA,
                GL11.GL_ONE_MINUS_SRC_ALPHA
        );

        //
        // 防止与模型底部Z-Fighting
        //
        GlStateManager.enablePolygonOffset();

        GlStateManager.doPolygonOffset(
                -1.0F,
                -10.0F
        );

        Tessellator tess =
                Tessellator.getInstance();

        BufferBuilder buffer =
                tess.getBuffer();

        buffer.begin(
                GL11.GL_QUADS,
                DefaultVertexFormats.POSITION_TEX_COLOR
        );
        float min = -0.32F;
        float max = 0.32F;

        buffer.pos(min, 0, min)
                .tex(minU, minV)
                .color(red, green, blue, alpha)
                .endVertex();

        buffer.pos(max, 0, min)
                .tex(maxU, minV)
                .color(red, green, blue, alpha)
                .endVertex();

        buffer.pos(max, 0, max)
                .tex(maxU, maxV)
                .color(red, green, blue, alpha)
                .endVertex();

        buffer.pos(min, 0, max)
                .tex(minU, maxV)
                .color(red, green, blue, alpha)
                .endVertex();

        tess.draw();

        GlStateManager.doPolygonOffset(0F, 0F);
        GlStateManager.disablePolygonOffset();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();

    }


    private void renderTransformProgress(TileEntityAltarController te, double x, double y, double z, float partialTicks) {
        if (te.transformProgress <= 0) return;
        float progress = te.transformProgress / 80.0f;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 1.2, z + 0.5);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0F, 0.2F, 0.5F, 0.6F);
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buffer = tess.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        double radius = 1.2;
        // 绘制一个螺旋上升的环 (简化)
        for (int i = 0; i < 36; i++) {
            float angle = (float) (Math.PI * 2 * i / 36);
            if (i / 36.0f > progress) continue;
            double r = radius * (1 - progress * 0.3);
            double x0 = Math.cos(angle) * r;
            double z0 = Math.sin(angle) * r;
            double y0 = 0.2 + progress * 0.8;
            buffer.pos(x0, y0, z0).endVertex();
            buffer.pos(x0 + 0.05, y0 + 0.1, z0 + 0.05).endVertex();
            buffer.pos(x0 + 0.1, y0, z0 + 0.1).endVertex();
            buffer.pos(x0, y0 + 0.2, z0).endVertex();
        }
        tess.draw();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }


    private static void renderTentacleParticles(
            TileEntityAltarController altar,
            EntityLivingBase target,
            float partialTicks) {

        World world = altar.getWorld();
        if (world == null) return;

        Vec3d start = new Vec3d(
                altar.getPos().getX() + 0.5,
                altar.getPos().getY() + 0.8,
                altar.getPos().getZ() + 0.5
        );

        Vec3d end = getEntityPosition(target, partialTicks);
        Vec3d dir = end.subtract(start);
        double length = dir.lengthVector();
        if (length < 0.5) return;

        dir = dir.normalize();
        Random rand = world.rand;
        long time = world.getTotalWorldTime();

        // ① 减少分段数（原 18 → 10）
        int segments = 10;

        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;

            Vec3d pos = start.add(dir.scale(length * t));

            // 轻微摆动（幅度减小，避免轮廓变粗）
            double sway = Math.sin(time * 0.1 + t * 6.0) * 0.06;
            double sway2 = Math.cos(time * 0.08 + t * 5.0) * 0.06;
            pos = pos.add(new Vec3d(0, sway, sway2));

            // ② 核心粒子：只用一个，且不随机偏移
            world.spawnParticle(
                    EnumParticleTypes.REDSTONE,
                    pos.x, pos.y, pos.z,
                    0.08, 0.0, 0.0   // 暗红，强度调低
            );

            // ③ 外层血雾：大幅降低概率（原 50% → 15%）
            if (rand.nextFloat() < 0.15f) {
                world.spawnParticle(
                        EnumParticleTypes.REDSTONE,
                        pos.x + (rand.nextDouble() - 0.5) * 0.08,
                        pos.y + (rand.nextDouble() - 0.5) * 0.08,
                        pos.z + (rand.nextDouble() - 0.5) * 0.08,
                        0.15, 0.0, 0.0
                );
            }

            // ④ 黑色阴影：每4段一个（原 3 → 4）
            if (i % 4 == 0) {
                world.spawnParticle(
                        EnumParticleTypes.SMOKE_NORMAL,
                        pos.x, pos.y, pos.z,
                        0, 0, 0
                );
            }

            // ⑤ 末端增强：仅在最后一段且概率 40%
            if (t > 0.8 && rand.nextFloat() < 0.4f) {
                world.spawnParticle(
                        EnumParticleTypes.PORTAL,
                        pos.x, pos.y, pos.z,
                        0, 0, 0
                );
                world.spawnParticle(
                        EnumParticleTypes.REDSTONE,
                        pos.x, pos.y, pos.z,
                        0.2, 0.0, 0.0
                );
            }
        }

        // ⑥ 根部爆发：减少数量（原 6 → 3）
        for (int i = 0; i < 3; i++) {
            double angle = (time * 0.2 + i * 120) * Math.PI / 180.0;
            double r = 0.3;
            double x = start.x + Math.cos(angle) * r;
            double z = start.z + Math.sin(angle) * r;
            double y = start.y;

            world.spawnParticle(
                    EnumParticleTypes.REDSTONE,
                    x, y, z,
                    0.2, 0.0, 0.0
            );
            if (i % 2 == 0) {
                world.spawnParticle(
                        EnumParticleTypes.SMOKE_NORMAL,
                        x, y, z,
                        0, 0, 0
                );
            }
        }
    }

    private static Vec3d getEntityPosition(Entity entity, float partialTicks) {
        double x = entity.prevPosX + (entity.posX - entity.prevPosX) * partialTicks;
        double y = entity.prevPosY + (entity.posY - entity.prevPosY) * partialTicks + entity.height * 0.5;
        double z = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * partialTicks;
        return new Vec3d(x, y, z);
    }

    // ==================== EntityVodo 献祭：绿色光柱（GL 直接连接 + 端点向外辐射） ====================

    // 绿色（明亮草绿，中心亮、边缘淡）
    private static final float VODO_R = 0.30F;
    private static final float VODO_G = 0.95F;
    private static final float VODO_B = 0.42F;
    private static final float VODO_ER = 0.22F;
    private static final float VODO_EG = 0.80F;
    private static final float VODO_EB = 0.32F;

    /** 祭坛上方辐射光柱的中心高度（格，相对祭坛方块中心） */
    private static final double ALTAR_RAY_HEIGHT = 1.6;

    private void renderVodoBeams(TileEntityAltarController te, double x, double y, double z, float partialTicks) {
        World world = te.getWorld();
        if (world == null) return;
        Minecraft mc = Minecraft.getMinecraft();

        int vodoId = te.getVodoVictimId();
        int targetId = te.getVodoTargetPlayerId();
        if (vodoId < 0 || targetId < 0) return;

        Entity vodo = world.getEntityByID(vodoId);
        Entity target = world.getEntityByID(targetId);
        if (!(vodo instanceof EntityLivingBase) || !vodo.isEntityAlive()) return;
        if (!(target instanceof EntityLivingBase) || !target.isEntityAlive()) return;

        double camX = mc.getRenderManager().viewerPosX;
        double camY = mc.getRenderManager().viewerPosY;
        double camZ = mc.getRenderManager().viewerPosZ;

        // 当前 GL 矩阵原点 = 祭坛方块中心 (x+0.5, y, z+0.5)（相机相对坐标）
        // 把 Vodo / 玩家换算成相对该原点的坐标
        Vec3d v = getEntityPosition(vodo, partialTicks);
        Vec3d p = getEntityPosition(target, partialTicks);
        double vx = v.x - camX - (x + 0.5);
        double vy = v.y - camY - y;
        double vz = v.z - camZ - (z + 0.5);
        double px = p.x - camX - (x + 0.5);
        double py = p.y - camY - y;
        double pz = p.z - camZ - (z + 0.5);

        float time = world.getTotalWorldTime() + partialTicks;
        float pulse = 0.85F + 0.15F * (float) Math.sin(time / 18.0);

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        // 1) 链接：Vodo → 祭坛辐射中央 → 玩家（两段绿色光柱）
        double cx = 0.0;
        double cy = ALTAR_RAY_HEIGHT;
        double cz = 0.0;
        drawLinkBeam(vx, vy, vz, cx, cy, cz, pulse);
        drawLinkBeam(cx, cy, cz, px, py, pz, pulse);

        // 2) 祭坛辐射中央向外辐射绿色光柱（星辉魔法式掉落物光扇）
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy, cz);
        drawRadiatingRays(time, 0x10D0L);
        GlStateManager.popMatrix();

        GlStateManager.depthMask(true);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    /** 在 from → to 之间绘制一道绿色光柱（两个交叉垂直面，加法混合） */
    private static void drawLinkBeam(double fx, double fy, double fz,
                                     double tx, double ty, double tz, float alpha) {
        double dx = tx - fx, dy = ty - fy, dz = tz - fz;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.01) return;
        dx /= len; dy /= len; dz /= len;

        // 任意一个与 dir 不平行的向量，叉积得到第一个垂直向量
        double ax = Math.abs(dx) < 0.9 ? 1.0 : 0.0;
        double ay = 0.0;
        double az = Math.abs(dx) >= 0.9 ? 1.0 : 0.0;
        double p1x = dy * az - dz * ay;
        double p1y = dz * ax - dx * az;
        double p1z = dx * ay - dy * ax;
        double p1l = Math.sqrt(p1x * p1x + p1y * p1y + p1z * p1z);
        if (p1l < 1e-6) return;
        p1x /= p1l; p1y /= p1l; p1z /= p1l;
        // 第二个垂直向量 = dir × p1
        double p2x = dy * p1z - dz * p1y;
        double p2y = dz * p1x - dx * p1z;
        double p2z = dx * p1y - dy * p1x;

        double w = 0.10; // 半宽

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        addBeamQuad(buf, fx, fy, fz, tx, ty, tz, p1x, p1y, p1z, w, alpha);
        addBeamQuad(buf, fx, fy, fz, tx, ty, tz, p2x, p2y, p2z, w, alpha);
        tess.draw();
    }

    private static void addBeamQuad(BufferBuilder buf,
                                    double fx, double fy, double fz,
                                    double tx, double ty, double tz,
                                    double px, double py, double pz, double w, float alpha) {
        buf.pos(fx - px * w, fy - py * w, fz - pz * w).color(VODO_R, VODO_G, VODO_B, alpha).endVertex();
        buf.pos(fx + px * w, fy + py * w, fz + pz * w).color(VODO_R, VODO_G, VODO_B, alpha).endVertex();
        buf.pos(tx + px * w, ty + py * w, tz + pz * w).color(VODO_ER, VODO_EG, VODO_EB, alpha * 0.6F).endVertex();
        buf.pos(tx - px * w, ty - py * w, tz - pz * w).color(VODO_ER, VODO_EG, VODO_EB, alpha * 0.6F).endVertex();
    }

    /**
     * 星辉魔法式掉落物光扇：中心点向随机方向射出细小三角光扇。
     * 参考 AstralSorcery renderLightRayFan(count=15, minScale=16, scale=12)：
     * 每次 6 次随机旋转（XYZXYZ）+ 最后 Z 旋转随时间缓慢转，
     * 每个光扇沿 +Y 方向射出，长度 fa≈0.27~1.33 格、宽 f4≈0.05~0.16 格。
     */
    private static void drawRadiatingRays(float time, long seed) {
        Random rand = new Random(seed);
        int count = 15;
        float f1 = time / 400.0F;
        float f2 = 0.0F;
        // minScale=16, scale=12 => Math.min(16, 120)=16；fa/f4 除以 30/(16/10)=18.75
        float divisor = 30.0F / (Math.min(16, 10 * 12) / 10.0F);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);

        for (int i = 0; i < count; i++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(rand.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(rand.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(rand.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(rand.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(rand.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(rand.nextFloat() * 360.0F + f1 * 360.0F, 0.0F, 0.0F, 1.0F);

            float fa = rand.nextFloat() * 20.0F + 5.0F + f2 * 10.0F;
            float f4 = rand.nextFloat() * 2.0F + 1.0F + f2 * 2.0F;
            fa /= divisor;
            f4 /= divisor;

            float ax = -0.7F * f4, ay = fa, az = -0.5F * f4;
            float bx = 0.7F * f4, by = fa, bz = -0.5F * f4;
            float cx = 0.0F, cy = fa, cz = 1.0F * f4;

            // 三角扇：中心 → A → B → C（3 个三角形）
            buf.pos(0, 0, 0).color(VODO_R, VODO_G, VODO_B, 1.0F).endVertex();
            buf.pos(ax, ay, az).color(VODO_ER, VODO_EG, VODO_EB, 0.0F).endVertex();
            buf.pos(bx, by, bz).color(VODO_ER, VODO_EG, VODO_EB, 0.0F).endVertex();

            buf.pos(0, 0, 0).color(VODO_R, VODO_G, VODO_B, 1.0F).endVertex();
            buf.pos(bx, by, bz).color(VODO_ER, VODO_EG, VODO_EB, 0.0F).endVertex();
            buf.pos(cx, cy, cz).color(VODO_ER, VODO_EG, VODO_EB, 0.0F).endVertex();

            buf.pos(0, 0, 0).color(VODO_R, VODO_G, VODO_B, 1.0F).endVertex();
            buf.pos(cx, cy, cz).color(VODO_ER, VODO_EG, VODO_EB, 0.0F).endVertex();
            buf.pos(ax, ay, az).color(VODO_ER, VODO_EG, VODO_EB, 0.0F).endVertex();

            GlStateManager.popMatrix();
        }
        tess.draw();
    }

    @Override
    public boolean isGlobalRenderer(TileEntityAltarController te) {
        return true;
    }

}