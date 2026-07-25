package yc.ycqin.doth.client.render;
import com.dhanantry.scapeandrunparasites.client.model.entity.derived.ModelKirin;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.derived.RenderKirin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import yc.ycqin.doth.common.entity.FakeKirinEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShadowKirinRenderer {
    private static final ResourceLocation TEX = RenderKirin.TEXTURES; // 使用普通纹理，也可使用专用纹理
    private final ModelKirin model = new ModelKirin();
    private final Map<UUID, FakeKirinEntity> fakeEntities = new HashMap<>();

    public FakeKirinEntity getFakeEntity(EntityPlayer player) {
        UUID uuid = player.getUniqueID();
        FakeKirinEntity fake = fakeEntities.get(uuid);
        if (fake == null || fake.world != player.world) {
            fake = new FakeKirinEntity(player.world);
            fakeEntities.put(uuid, fake);
        }
        return fake;
    }

    public void render(EntityPlayer player, double x, double y, double z, float partialTicks) {
        FakeKirinEntity fakeEntity = getFakeEntity(player);
        sync(player, fakeEntity);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + 0.3F, z);

        float yaw = interpolateRotation(player.prevRenderYawOffset, player.renderYawOffset, partialTicks);
        GlStateManager.rotate(-yaw, 0F, 1F, 0F);
        GlStateManager.scale(1.2F, 1.2F, 1.2F);
        GlStateManager.rotate(180F, 1F, 0F, 0F);

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.depthMask(true);
        GlStateManager.color(1F, 1F, 1F, 0.6F);
        GlStateManager.disableCull();

        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);

        model.setLivingAnimations(fakeEntity, fakeEntity.limbSwing, fakeEntity.limbSwingAmount, partialTicks);
        model.setRotationAngles(fakeEntity.limbSwing, fakeEntity.limbSwingAmount,
                fakeEntity.ticksExisted + partialTicks, fakeEntity.rotationYawHead,
                fakeEntity.rotationPitch, 0.0625F, fakeEntity);
        model.render(fakeEntity, fakeEntity.limbSwing, fakeEntity.limbSwingAmount,
                fakeEntity.ticksExisted + partialTicks, fakeEntity.rotationYawHead,
                fakeEntity.rotationPitch, 0.0625F);

        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.popMatrix();
    }

    private void sync(EntityPlayer player, FakeKirinEntity fake) {
        fake.ticksExisted = player.ticksExisted;
        fake.prevRotationYaw = player.prevRotationYaw;
        fake.rotationYaw = player.rotationYaw;
        fake.prevRotationYawHead = player.prevRotationYawHead;
        fake.rotationYawHead = player.rotationYawHead;
        fake.prevRotationPitch = player.prevRotationPitch;
        fake.rotationPitch = player.rotationPitch;
        fake.limbSwing = player.limbSwing;
        fake.limbSwingAmount = player.limbSwingAmount;
        fake.prevLimbSwingAmount = player.prevLimbSwingAmount;
        fake.setSneaking(player.isSneaking());
        fake.onGround = player.onGround;
        fake.motionX = player.motionX;
        fake.motionY = player.motionY;
        fake.motionZ = player.motionZ;
        fake.renderYawOffset = player.renderYawOffset;
    }

    private float interpolateRotation(float prevYaw, float yaw, float partialTicks) {
        float f;
        for (f = yaw - prevYaw; f < -180.0F; f += 360.0F) {}
        while (f >= 180.0F) f -= 360.0F;
        return prevYaw + partialTicks * f;
    }
}
