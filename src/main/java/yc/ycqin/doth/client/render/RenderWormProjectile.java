package yc.ycqin.doth.client.render;

import com.dhanantry.scapeandrunparasites.client.model.entity.inborn.ModelLodo;
import com.dhanantry.scapeandrunparasites.client.renderer.entity.inborn.RenderLodo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;
import yc.ycqin.doth.common.entity.EntityWormProjectile;

@SideOnly(Side.CLIENT)
public class RenderWormProjectile extends Render<EntityWormProjectile> {
    private static final ResourceLocation TEXTURE = RenderLodo.TEXTURES; // 普通虫灵纹理
    private final ModelLodo model = new ModelLodo();

    public RenderWormProjectile(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    public void doRender(EntityWormProjectile entity, double x, double y, double z, float entityYaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        // 根据运动方向旋转
        double mx = entity.motionX;
        double my = entity.motionY;
        double mz = entity.motionZ;
        float yaw = (float) Math.toDegrees(Math.atan2(mz, mx));
        float pitch = (float) Math.toDegrees(Math.atan2(my, Math.sqrt(mx * mx + mz * mz)));
        GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(pitch, 1.0F, 0.0F, 0.0F);
        // 虫灵模型需要额外旋转以面对飞行方向
        GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(0.5F, 0.5F, 0.5F);

        // 绑定纹理
        this.bindTexture(TEXTURE);

        // 设置模型的旋转角度（使模型有生命感）
        float age = entity.ticksExisted + partialTicks;
        float limbSwing = (float) Math.sin(age * 0.6) * 0.2F;
        model.render(entity, limbSwing, 0.5F, age, 0, 0, 0.0625F);

        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityWormProjectile entity) {
        return TEXTURE;
    }
}
