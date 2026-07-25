package yc.ycqin.doth.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.common.Iplayer.IPlayerNeuroLink;
import yc.ycqin.doth.common.capability.CapabilityNeuroLink;

import java.util.List;

public class NeuroLinkWorldRenderer {
    private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("srparasites:textures/entity/layer/cosmichasking.png");

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null) return;

        IPlayerNeuroLink neuro = player.getCapability(CapabilityNeuroLink.PLAYER_NEURO_LINK, null);
        if (neuro == null || !neuro.isChanneling()) return;

        List<Integer> targetIds = neuro.getTargets();
        if (targetIds == null || targetIds.isEmpty()) return;

        float partialTicks = event.getPartialTicks();

        for (int id : targetIds) {
            Entity target = player.world.getEntityByID(id);
            if (target instanceof EntityLivingBase && target.isEntityAlive()) {
                renderBeam(player, (EntityLivingBase) target, partialTicks);
            }
        }
    }

    private void renderBeam(EntityPlayer player, EntityLivingBase target, float partialTicks) {

        Minecraft mc = Minecraft.getMinecraft();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();

        double camX = mc.getRenderManager().viewerPosX;
        double camY = mc.getRenderManager().viewerPosY;
        double camZ = mc.getRenderManager().viewerPosZ;

        mc.getTextureManager().bindTexture(BEAM_TEXTURE);

        GlStateManager.glTexParameteri(3553, 10242, 10497);
        GlStateManager.glTexParameteri(3553, 10243, 10497);

        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.depthMask(true);

        OpenGlHelper.setLightmapTextureCoords(
                OpenGlHelper.lightmapTexUnit,
                240.0F,
                240.0F
        );

        GlStateManager.tryBlendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );

        float f2 =
                (float) player.world.getTotalWorldTime()
                        + partialTicks;

        float f3 = f2 * 0.5F % 1.0F;

        Vec3d vec3d =
                getPosition(
                        target,
                        target.height * 0.5D,
                        partialTicks
                );

        Vec3d vec3d1 =
                getPosition(
                        player,
                        player.height * 0.5D,
                        partialTicks
                );

        Vec3d vec3d2 =
                vec3d.subtract(vec3d1);

        double d0 =
                vec3d2.lengthVector() + 1.0D;

        vec3d2 =
                vec3d2.normalize();

        float f5 =
                (float) Math.acos(vec3d2.y);

        float f6 =
                (float) Math.atan2(
                        vec3d2.z,
                        vec3d2.x
                );

        GlStateManager.pushMatrix();

        GlStateManager.translate(
                vec3d1.x - camX,
                vec3d1.y - camY,
                vec3d1.z - camZ
        );

        GlStateManager.rotate(
                (((float) Math.PI / 2F) - f6)
                        * (180F / (float) Math.PI),
                0.0F,
                1.0F,
                0.0F
        );

        GlStateManager.rotate(
                f5 * (180F / (float) Math.PI),
                1.0F,
                0.0F,
                0.0F
        );

        double d1 =
                (double) f2
                        * 0.05D
                        * -1.5D;

        bufferbuilder.begin(
                7,
                DefaultVertexFormats.POSITION_TEX_COLOR
        );

        float f = 10.0F;

        int j = 178;
        int k = 0;
        int l = 250;
        double d4 =
                Math.cos(
                        d1 + 2.356194490192345D
                ) * 0.282D;

        double d5 =
                Math.sin(
                        d1 + 2.356194490192345D
                ) * 0.282D;

        double d6 =
                Math.cos(
                        d1 + Math.PI / 4D
                ) * 0.282D;

        double d7 =
                Math.sin(
                        d1 + Math.PI / 4D
                ) * 0.282D;

        double d8 =
                Math.cos(
                        d1 + 3.9269908169872414D
                ) * 0.282D;

        double d9 =
                Math.sin(
                        d1 + 3.9269908169872414D
                ) * 0.282D;

        double d10 =
                Math.cos(
                        d1 + 5.497787143782138D
                ) * 0.282D;

        double d11 =
                Math.sin(
                        d1 + 5.497787143782138D
                ) * 0.282D;

        double d12 =
                Math.cos(
                        d1 + Math.PI
                ) * 0.2D;

        double d13 =
                Math.sin(
                        d1 + Math.PI
                ) * 0.2D;

        double d14 =
                Math.cos(d1) * 0.2D;

        double d15 =
                Math.sin(d1) * 0.2D;

        double d16 =
                Math.cos(
                        d1 + Math.PI / 2D
                ) * 0.2D;

        double d17 =
                Math.sin(
                        d1 + Math.PI / 2D
                ) * 0.2D;

        double d18 =
                Math.cos(
                        d1 + Math.PI * 1.5D
                ) * 0.2D;

        double d19 =
                Math.sin(
                        d1 + Math.PI * 1.5D
                ) * 0.2D;

        double d22 =
                -1.0F + f3;

        double d23 =
                d0 * 2.5D + d22;

        bufferbuilder.pos(d12, d0, d13).tex(0.4999D, d23).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d12, 0.0D, d13).tex(0.4999D, d22).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d14, 0.0D, d15).tex(0.0D, d22).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d14, d0, d15).tex(0.0D, d23).color(j, k, l, 255).endVertex();

        bufferbuilder.pos(d16, d0, d17).tex(0.4999D, d23).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d16, 0.0D, d17).tex(0.4999D, d22).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d18, 0.0D, d19).tex(0.0D, d22).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d18, d0, d19).tex(0.0D, d23).color(j, k, l, 255).endVertex();

        double d24 = 0.0D;

        if (player.ticksExisted % 2 == 0) {
            d24 = 0.5D;
        }

        bufferbuilder.pos(d4, d0, d5).tex(0.5D, d24 + 0.5D).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d6, d0, d7).tex(1.0D, d24 + 0.5D).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d10, d0, d11).tex(1.0D, d24).color(j, k, l, 255).endVertex();
        bufferbuilder.pos(d8, d0, d9).tex(0.5D, d24).color(j, k, l, 255).endVertex();

        tessellator.draw();

        GlStateManager.popMatrix();

        GlStateManager.disableBlend();
        GlStateManager.enableCull();
    }

    private Vec3d getPosition(Entity entity, double yOffset, float partialTicks) {
        double x = entity.prevPosX + (entity.posX - entity.prevPosX) * partialTicks;
        double y = entity.prevPosY + (entity.posY - entity.prevPosY) * partialTicks + yOffset;
        double z = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * partialTicks;
        return new Vec3d(x, y, z);
    }
}
