package yc.ycqin.doth.client.render;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
import yc.ycqin.doth.common.entity.EntityIceMagicPro;

import java.util.Deque;

public class RenderIceMagicPro extends Render<EntityIceMagicPro> {

    public RenderIceMagicPro(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(EntityIceMagicPro entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {
        double interpX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
        double interpY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
        double interpZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;

        GlStateManager.pushMatrix();
        GlStateManager.translate(interpX - renderManager.viewerPosX,
                interpY - renderManager.viewerPosY,
                interpZ - renderManager.viewerPosZ);

        // ---------- 拖尾（冰蓝色，粗线） ----------
        Deque<Vec3d> trail = entity.getTrail();
        if (trail != null && trail.size() >= 2) {
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.depthMask(false);
            GlStateManager.glLineWidth(4.0f);  // 加粗

            Tessellator tess = Tessellator.getInstance();
            BufferBuilder buf = tess.getBuffer();
            Vec3d[] points = trail.toArray(new Vec3d[0]);

            for (int i = 0; i < points.length - 1; i++) {
                float alpha = (float) i / points.length;
                // 冰蓝色渐变：起点偏蓝，终点亮蓝
                float r = 0.2f + 0.4f * (1 - alpha);
                float g = 0.6f + 0.3f * (1 - alpha);
                float b = 1.0f;

                buf.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
                buf.pos(points[i].x - interpX, points[i].y - interpY, points[i].z - interpZ)
                        .color(r, g, b, alpha * 0.9f).endVertex();
                buf.pos(points[i+1].x - interpX, points[i+1].y - interpY, points[i+1].z - interpZ)
                        .color(r + 0.2f, g + 0.2f, 1.0f, alpha * 0.9f).endVertex();
                tess.draw();
            }

            GlStateManager.depthMask(true);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
        }

        // ---------- 冰晶本体（闪烁菱形） ----------
        float time = entity.ticksExisted + partialTicks;
        float scale = 0.35f + 0.1f * (float) Math.sin(time * 0.2f);
        float alpha = 0.8f + 0.2f * (float) Math.sin(time * 0.3f);

        GlStateManager.pushMatrix();
        GlStateManager.rotate(-renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(scale, scale, scale);

        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();

        // 菱形主体
        float half = 0.5f;
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buf.pos(-half, -half, 0).color(0.2f, 0.6f, 1.0f, alpha).endVertex();
        buf.pos( half, -half, 0).color(0.3f, 0.7f, 1.0f, alpha).endVertex();
        buf.pos( half,  half, 0).color(0.5f, 0.9f, 1.0f, alpha).endVertex();
        buf.pos(-half,  half, 0).color(0.2f, 0.6f, 1.0f, alpha).endVertex();
        tess.draw();

        // 十字星
        buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        buf.pos(-half*0.8f, 0, 0).color(1.0f, 1.0f, 1.0f, alpha*0.7f).endVertex();
        buf.pos( half*0.8f, 0, 0).color(1.0f, 1.0f, 1.0f, alpha*0.7f).endVertex();
        buf.pos(0, -half*0.8f, 0).color(1.0f, 1.0f, 1.0f, alpha*0.7f).endVertex();
        buf.pos(0,  half*0.8f, 0).color(1.0f, 1.0f, 1.0f, alpha*0.7f).endVertex();
        tess.draw();

        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();

        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityIceMagicPro entity) {
        return null;
    }
}