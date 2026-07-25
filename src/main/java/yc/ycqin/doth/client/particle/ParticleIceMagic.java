package yc.ycqin.doth.client.particle;

import com.dhanantry.scapeandrunparasites.client.particle.ParticleKirinWarning;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class ParticleIceMagic extends Particle {
    // 贴图路径：使用巫术学模组的 ice_magic.png（你也可以换成自己的 mod 路径）
    private static final ResourceLocation TEX = new ResourceLocation("doth", "textures/particle/ice_magic.png");

    private final float sizeBlocks;   // 矩形的大小（边长）
    private final float yaw;          // 旋转角度（弧度）
    private final int max;            // 最大存活 tick

    public ParticleIceMagic(World world, double x, double y, double z,
                            float sizeBlocks, float yawRad, int maxAgeTicks) {
        super(world, x, y, z);
        this.sizeBlocks = sizeBlocks;
        this.yaw = yawRad;
        this.max = Math.max(1, maxAgeTicks);
        this.particleMaxAge = this.max;          // 原字段 particleMaxAge
        this.canCollide = false;                 // 原字段 canCollide 对应 field_190017_n
        this.particleGravity = 0.0F;             // 原 particleGravity
        this.motionX = this.motionY = this.motionZ = 0.0D;
        this.particleScale = 1.0F;               // 原 particleScale
        this.setRBGColorF(1.0F, 1.0F, 1.0F);     // 白色
    }

    @Override
    public int getFXLayer() {
        return 3; // 使用自定义纹理层
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
        }
    }

    @Override
    public void renderParticle(BufferBuilder buffer, Entity entityIn,
                               float partialTicks, float rotationX, float rotationZ,
                               float rotationYZ, float rotationXY, float rotationXZ) {
        // 绑定自定义纹理
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);

        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
        );
        GlStateManager.depthMask(false);

        // 计算世界坐标偏移（摄像机坐标）
        double x = this.posX - interpPosX;
        double y = this.posY - interpPosY;
        double z = this.posZ - interpPosZ;

        GlStateManager.translate(x, y, z);
        // 绕 Y 轴旋转（使矩形面向指定方向）
        GlStateManager.rotate((float) Math.toDegrees(this.yaw), 0.0F, 1.0F, 0.0F);

        float half = this.sizeBlocks * 0.5F;
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);

        // 四个顶点（平面矩形）
        buf.pos(-half, 0, -half).tex(0, 0).color(255, 255, 255, (int)(255 * this.particleAlpha)).endVertex();
        buf.pos(-half, 0,  half).tex(0, 1).color(255, 255, 255, (int)(255 * this.particleAlpha)).endVertex();
        buf.pos( half, 0,  half).tex(1, 1).color(255, 255, 255, (int)(255 * this.particleAlpha)).endVertex();
        buf.pos( half, 0, -half).tex(1, 0).color(255, 255, 255, (int)(255 * this.particleAlpha)).endVertex();

        tess.draw();

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    public static void spawnIceMagic(World world, double x, double y, double z, float sizeBlocks, float yawRad, int maxAgeTicks) {
        if (world.isRemote) {
            Particle p = new ParticleIceMagic(world, x, y, z, sizeBlocks, yawRad, maxAgeTicks);
            Minecraft.getMinecraft().effectRenderer.addEffect(p);
        }
    }
}
