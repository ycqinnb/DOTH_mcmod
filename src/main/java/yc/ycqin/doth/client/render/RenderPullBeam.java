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
import org.lwjgl.opengl.GL11;
import yc.ycqin.doth.common.Iplayer.IPlayerPuller;
import yc.ycqin.doth.common.capability.PlayerPuller;
import yc.ycqin.doth.event.CapabilityHandler;

public class RenderPullBeam {
    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {

        Minecraft mc = Minecraft.getMinecraft();

        if (mc.world == null || mc.player == null) {
            return;
        }

        for (EntityPlayer player : mc.world.playerEntities) {

            IPlayerPuller cap =
                    player.getCapability(
                            CapabilityHandler.PLAYER_PULLER,
                            null
                    );

            if (!(cap instanceof PlayerPuller)) {
                continue;
            }

            PlayerPuller puller =
                    (PlayerPuller) cap;

            if (!puller.isClientPulling()) {
                continue;
            }

            int targetId =
                    puller.getSyncedTargetId();

            if (targetId == -1) {
                continue;
            }

            Entity entity =
                    mc.world.getEntityByID(targetId);

            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }

            EntityLivingBase target =
                    (EntityLivingBase) entity;

            renderBeam(
                    player,
                    target,
                    event.getPartialTicks()
            );
        }
    }

    private void renderBeam(
            EntityPlayer player,
            EntityLivingBase target,
            float partialTicks
    ){
        Minecraft mc = Minecraft.getMinecraft();
        double viewerX = mc.getRenderManager().viewerPosX;
        double viewerY = mc.getRenderManager().viewerPosY;
        double viewerZ = mc.getRenderManager().viewerPosZ;

        // ===== 玩家位置 =====

        double px =
                player.lastTickPosX +
                        (player.posX - player.lastTickPosX) * partialTicks;

        double py =
                player.lastTickPosY +
                        (player.posY - player.lastTickPosY) * partialTicks
                        + player.getEyeHeight();

        double pz =
                player.lastTickPosZ +
                        (player.posZ - player.lastTickPosZ) * partialTicks;

        // ===== 目标位置 =====

        double tx =
                target.lastTickPosX +
                        (target.posX - target.lastTickPosX) * partialTicks;

        double ty =
                target.lastTickPosY +
                        (target.posY - target.lastTickPosY) * partialTicks
                        + target.height * 0.5D;

        double tz =
                target.lastTickPosZ +
                        (target.posZ - target.lastTickPosZ) * partialTicks;

        // ===== 转相对坐标 =====

        px -= viewerX;
        py -= viewerY;
        pz -= viewerZ;

        tx -= viewerX;
        ty -= viewerY;
        tz -= viewerZ;

        // ===== SRP 原版 Guardian Beam =====

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();

        mc.getTextureManager().bindTexture(
                new ResourceLocation("textures/entity/guardian_beam.png")
        );

        GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 10497);
        GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 10497);

        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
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

        float time =
                (float) player.world.getTotalWorldTime()
                        + partialTicks;

        float textureOffset =
                time * 0.5F % 1.0F;

        Vec3d start = new Vec3d(px, py, pz);
        Vec3d end = new Vec3d(tx, ty, tz);

        Vec3d diff = end.subtract(start);

        double length = diff.lengthVector() + 1.0D;

        diff = diff.normalize();

        float pitch =
                (float) Math.acos(diff.y);

        float yaw =
                (float) Math.atan2(diff.z, diff.x);

        GlStateManager.pushMatrix();

        GlStateManager.translate(px, py, pz);

        GlStateManager.rotate(
                ((((float)Math.PI / 2F) + -yaw)
                        * (180F / (float)Math.PI)),
                0.0F,
                1.0F,
                0.0F
        );

        GlStateManager.rotate(
                pitch * (180F / (float)Math.PI),
                1.0F,
                0.0F,
                0.0F
        );

        double anim =
                (double) time * 0.05D * -1.5D;

        bufferbuilder.begin(
                7,
                DefaultVertexFormats.POSITION_TEX_COLOR
        );

        // ===== 原版黄色 =====

        int r = 255;
        int g = 255;
        int b = 120;

        double radius1 = 0.2D;
        double radius2 = 0.282D;

        double d4  = Math.cos(anim + 2.356194490192345D) * radius2;
        double d5  = Math.sin(anim + 2.356194490192345D) * radius2;

        double d6  = Math.cos(anim + (Math.PI / 4D)) * radius2;
        double d7  = Math.sin(anim + (Math.PI / 4D)) * radius2;

        double d8  = Math.cos(anim + 3.9269908169872414D) * radius2;
        double d9  = Math.sin(anim + 3.9269908169872414D) * radius2;

        double d10 = Math.cos(anim + 5.497787143782138D) * radius2;
        double d11 = Math.sin(anim + 5.497787143782138D) * radius2;

        double d12 = Math.cos(anim + Math.PI) * radius1;
        double d13 = Math.sin(anim + Math.PI) * radius1;

        double d14 = Math.cos(anim) * radius1;
        double d15 = Math.sin(anim) * radius1;

        double d16 = Math.cos(anim + Math.PI / 2D) * radius1;
        double d17 = Math.sin(anim + Math.PI / 2D) * radius1;

        double d18 = Math.cos(anim + Math.PI * 1.5D) * radius1;
        double d19 = Math.sin(anim + Math.PI * 1.5D) * radius1;

        double texV1 = -1.0F + textureOffset;
        double texV2 = length * 2.5D + texV1;

        // ===== 主 Beam =====

        bufferbuilder.pos(d12, length, d13)
                .tex(0.4999D, texV2)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d12, 0.0D, d13)
                .tex(0.4999D, texV1)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d14, 0.0D, d15)
                .tex(0.0D, texV1)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d14, length, d15)
                .tex(0.0D, texV2)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d16, length, d17)
                .tex(0.4999D, texV2)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d16, 0.0D, d17)
                .tex(0.4999D, texV1)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d18, 0.0D, d19)
                .tex(0.0D, texV1)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d18, length, d19)
                .tex(0.0D, texV2)
                .color(r, g, b, 255)
                .endVertex();

        double flicker = 0.0D;

        if (player.ticksExisted % 2 == 0) {
            flicker = 0.5D;
        }

        // ===== 外层旋转纹理 =====

        bufferbuilder.pos(d4, length, d5)
                .tex(0.5D, flicker + 0.5D)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d6, length, d7)
                .tex(1.0D, flicker + 0.5D)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d10, length, d11)
                .tex(1.0D, flicker)
                .color(r, g, b, 255)
                .endVertex();

        bufferbuilder.pos(d8, length, d9)
                .tex(0.5D, flicker)
                .color(r, g, b, 255)
                .endVertex();

        tessellator.draw();

        GlStateManager.popMatrix();

        GlStateManager.enableLighting();
        GlStateManager.enableCull();

    }
}