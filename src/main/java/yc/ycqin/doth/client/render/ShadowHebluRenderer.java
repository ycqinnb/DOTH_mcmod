package yc.ycqin.doth.client.render;

import com.dhanantry.scapeandrunparasites.client.model.entity.derived.ModelHeblu;
import com.dhanantry.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import yc.ycqin.doth.common.entity.FakeHebluEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShadowHebluRenderer {

    private static final ResourceLocation TEX =
            new ResourceLocation("srparasites:textures/entity/monster/heblumc.png");

    private final ModelHeblu model = new ModelHeblu();

    private final Map<UUID, FakeHebluEntity> fakeEntities = new HashMap<>();

    public ShadowHebluRenderer() {
    }

    public FakeHebluEntity getFakeEntity(EntityPlayer player) {

        UUID uuid = player.getUniqueID();

        FakeHebluEntity fake = fakeEntities.get(uuid);

        // 不存在 或 world变化
        if (fake == null || fake.world != player.world) {

            fake = new FakeHebluEntity(player.world);

            fakeEntities.put(uuid, fake);
        }

        return fake;
    }


    public void render(EntityPlayer player,
                       double x,
                       double y,
                       double z,
                       float partialTicks) {

        FakeHebluEntity fakeEntity = getFakeEntity(player);

        if (fakeEntity == null) {
            fakeEntity = new FakeHebluEntity(player.world);
        }

        sync(player);

        GlStateManager.pushMatrix();

        GlStateManager.translate(x, y + 0.3F, z);

        float yaw = interpolateRotation(
                player.prevRenderYawOffset,
                player.renderYawOffset,
                partialTicks
        );

        GlStateManager.rotate(-yaw, 0F, 1F, 0F);

        //GlStateManager.translate(x, y + 0.3F, z);

        GlStateManager.scale(1.2F, 1.2F, 1.2F);

        GlStateManager.rotate(180F, 1F, 0F, 0F);

        GlStateManager.enableBlend();

        GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
        );

        GlStateManager.depthMask(true);

        GlStateManager.color(1F, 1F, 1F, 0.6F);

        GlStateManager.disableCull();

        net.minecraft.client.Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TEX);



        model.setLivingAnimations(
                fakeEntity,
                fakeEntity.limbSwing,
                fakeEntity.limbSwingAmount,
                partialTicks
        );

        model.setRotationAngles(
                fakeEntity.limbSwing,
                fakeEntity.limbSwingAmount,
                fakeEntity.ticksExisted + partialTicks,
                fakeEntity.rotationYawHead,
                fakeEntity.rotationPitch,
                0.0625F,
                fakeEntity
        );

        model.render(
                fakeEntity,
                fakeEntity.limbSwing,
                fakeEntity.limbSwingAmount,
                fakeEntity.ticksExisted + partialTicks,
                fakeEntity.rotationYawHead,
                fakeEntity.rotationPitch,
                0.0625F
        );

        GlStateManager.enableCull();

        GlStateManager.disableBlend();

        GlStateManager.color(1F,1F,1F,1F);

        GlStateManager.popMatrix();
    }

    private void sync(EntityPlayer player) {
        FakeHebluEntity fakeEntity = getFakeEntity(player);

        fakeEntity.ticksExisted = player.ticksExisted;

        fakeEntity.prevRotationYaw = player.prevRotationYaw;
        fakeEntity.rotationYaw = player.rotationYaw;

        fakeEntity.prevRotationYawHead = player.prevRotationYawHead;
        fakeEntity.rotationYawHead = player.rotationYawHead;

        fakeEntity.prevRotationPitch = player.prevRotationPitch;
        fakeEntity.rotationPitch = player.rotationPitch;

        fakeEntity.limbSwing = player.limbSwing;
        fakeEntity.limbSwingAmount = player.limbSwingAmount;

        fakeEntity.prevLimbSwingAmount = player.prevLimbSwingAmount;

        fakeEntity.setSneaking(player.isSneaking());

        fakeEntity.onGround = player.onGround;

        fakeEntity.motionX = player.motionX;
        fakeEntity.motionY = player.motionY;
        fakeEntity.motionZ = player.motionZ;

        fakeEntity.renderYawOffset = player.renderYawOffset;
    }

    private float interpolateRotation(float prevYaw, float yaw, float partialTicks) {
        float f;

        for (f = yaw - prevYaw; f < -180.0F; f += 360.0F) {}

        while (f >= 180.0F) {
            f -= 360.0F;
        }

        return prevYaw + partialTicks * f;
    }
}