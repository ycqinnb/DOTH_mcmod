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

    @Override
    public boolean isGlobalRenderer(TileEntityAltarController te) {
        return true;
    }

}