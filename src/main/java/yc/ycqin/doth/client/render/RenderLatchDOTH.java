package yc.ycqin.doth.client.render;

import com.dhanantry.scapeandrunparasites.client.renderer.RenderMalleable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.client.model.ModelLatchDOTH;
import yc.ycqin.doth.client.model.ModelLatchSegmentDOTH;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;
import yc.ycqin.doth.common.entity.LatchMathHelper;
import yc.ycqin.doth.common.entity.LatchParasiteHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;

/**
 * 寄染索渲染器
 * 完整复制自 srpcotesia 的 RenderLatch
 * extends SRP 自带的 RenderMalleable
 */
@SideOnly(Side.CLIENT)
public class RenderLatchDOTH extends RenderMalleable<EntityLatchDOTH> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(DOTHMod.MODID, "textures/entity/latch.png");
    private static final ResourceLocation SEGMENT_TEXTURE = new ResourceLocation(DOTHMod.MODID, "textures/entity/segment.png");
    List<ModelLatchSegmentDOTH> segments;

    public RenderLatchDOTH(RenderManager renderManager) {
        super(renderManager, new ModelLatchDOTH(), 0.5F);
        this.segments = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            this.segments.add(new ModelLatchSegmentDOTH(i));
        }
    }

    @Override
    protected void preRenderCallback(EntityLatchDOTH entitylivingbaseIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float f2 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f3 = (1.0F + f * 0.4F) * f2;
        float f4 = (1.0F + f * 0.1F) / f2;
        GlStateManager.scale(f3, f4, f3);
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean shouldRender(EntityLatchDOTH livingEntity, ICamera camera, double camX, double camY, double camZ) {
        if (super.shouldRender(livingEntity, camera, camX, camY, camZ)) {
            return livingEntity.ticksExisted > 3;
        }
        if (livingEntity.getOwner() != null) {
            return livingEntity.ticksExisted > 3 && camera.isBoundingBoxInFrustum(livingEntity.getOwner().getRenderBoundingBox());
        }
        return false;
    }

    @Override
    public void doRender(@Nonnull EntityLatchDOTH latch, double x, double y, double z,
                         float entityYaw, float partialTicks) {
        boolean renderorig = Minecraft.getMinecraft().player != latch.getVictim()
                || LatchParasiteHelper.isParasite(Minecraft.getMinecraft().player);
        if (renderorig) {
            super.doRender(latch, x, y, z, entityYaw, partialTicks);
        } else if (!MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Pre<>(
                latch, this, partialTicks, x, y, z))) {
            MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Post<>(
                    latch, this, partialTicks, x, y, z));
        }

        EntityPlayer owner = latch.getOwner();
        if (owner == null) return;

        Vec3d latchLastTick = new Vec3d(latch.lastTickPosX, latch.lastTickPosY, latch.lastTickPosZ);
        Vec3d ownerLastTick = new Vec3d(owner.lastTickPosX, owner.lastTickPosY, owner.lastTickPosZ);
        Vec3d partialVec1 = LatchMathHelper.lerp(latchLastTick, latch.getPositionVector(), partialTicks)
                .addVector(0.0D, latch.height / 2.0F, 0.0D);
        Vec3d partialVec2 = LatchMathHelper.lerp(ownerLastTick, owner.getPositionVector(), partialTicks)
                .addVector(0.0D, owner.height * 0.6F, 0.0D);

        Vec3d stepVec = partialVec2.subtract(partialVec1);
        double step = 1.0D / this.segments.size();
        stepVec = stepVec.scale(step);

        GlStateManager.pushMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.translate(x, y + (latch.height / 2.0F), z);

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        GlStateManager.disableAlpha();
        GlStateManager.depthMask(true);

        int i = 61680;
        int j = i % 65536;
        int k = i / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j, k);

        for (ModelLatchSegmentDOTH segment : this.segments) {
            GlStateManager.translate(stepVec.x, stepVec.y, stepVec.z);
            bindTexture(SEGMENT_TEXTURE);
            segment.render(latch, 0.0F, 0.0F,
                    latch.ticksExisted + partialTicks, entityYaw, 0.0F, 0.03125F);
        }

        i = latch.getBrightnessForRender();
        j = i % 65536;
        k = i / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j, k);
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(@Nonnull EntityLatchDOTH entity) {
        return TEXTURE;
    }
}
