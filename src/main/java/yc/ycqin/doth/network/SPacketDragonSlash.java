package yc.ycqin.doth.network;

import com.hbm.main.ResourceManager;
import com.hbm.particle.ParticleBlood;
import com.hbm.particle.ParticleSlicedMob;
import com.hbm.render.util.ModelRendererUtil;
import com.hbm.render.util.Triangle;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.client.render.RenderBladeSlash;

import java.util.Random;

/**
 * 服务端发送，客户端收到后：
 * 1. 渲染白色刀光粒子
 * 2. 触发HBM分尸效果（多平面）
 */
public class SPacketDragonSlash implements IMessage {
    private int targetEntityId;
    private float normX, normY, normZ;
    private float[] offsets;
    private float posX, posY, posZ;
    public SPacketDragonSlash() {}
    public SPacketDragonSlash(int targetId, float nx, float ny, float nz,
                              float[] offsets, float px, float py, float pz) {
        this.targetEntityId = targetId;
        this.normX = nx;
        this.normY = ny;
        this.normZ = nz;
        this.offsets = offsets;
        this.posX = px;
        this.posY = py;
        this.posZ = pz;
    }
    @Override
    public void fromBytes(ByteBuf buf) {
        targetEntityId = buf.readInt();
        normX = buf.readFloat();
        normY = buf.readFloat();
        normZ = buf.readFloat();
        posX = buf.readFloat();
        posY = buf.readFloat();
        posZ = buf.readFloat();
        int count = buf.readByte();
        offsets = new float[count];
        for (int i = 0; i < count; i++) {
            offsets[i] = buf.readFloat();
        }
    }
    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(targetEntityId);
        buf.writeFloat(normX);
        buf.writeFloat(normY);
        buf.writeFloat(normZ);
        buf.writeFloat(posX);
        buf.writeFloat(posY);
        buf.writeFloat(posZ);
        buf.writeByte(offsets.length);
        for (float f : offsets) {
            buf.writeFloat(f);
        }
    }
    // ==================== 客户端处理器 ====================
    public static class Handler implements IMessageHandler<SPacketDragonSlash, IMessage> {
        @SideOnly(Side.CLIENT)
        @Override
        public IMessage onMessage(SPacketDragonSlash msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                Entity target = Minecraft.getMinecraft().world.getEntityByID(msg.targetEntityId);
                if (!(target instanceof EntityLivingBase)) return;
                EntityLivingBase victim = (EntityLivingBase) target;
                Vec3d normal = new Vec3d(msg.normX, msg.normY, msg.normZ);
                Vec3d slashPos = new Vec3d(msg.posX, msg.posY, msg.posZ);
                // ==== 1. 白色刀光粒子 ====
                RenderBladeSlash.spawnBladeParticles(slashPos, normal, msg.offsets.length + 1);
                // ==== 2. HBM多平面切割 ====
                victim.setDead(); // 只执行一次
                ResourceLocation capTex = ResourceManager.gore_generic;
                Random rand = victim.world.rand;
                //for (int i = 0; i < msg.offsets.length; i++) {
                //for (int i = 0; i < 1; i++) {
                    float offset = msg.offsets[3];
                    // 构造切割平面数据（与HBM PacketSpecialDeath effectId=3 格式完全一致）
                    float[] data = new float[] {
                            msg.normX, msg.normY, msg.normZ,
                            offset,
                            Float.intBitsToFloat(0) // texId=0 → gore_generic 血肉切面
                    };
                    // ===== 调用HBM核心切割方法 =====
                    // 在生成粒子之前
                    RenderBladeSlash.addSlicePlanes(victim.getPositionVector(), normal, msg.offsets);
                    ParticleSlicedMob[] particles = ModelRendererUtil.generateCutParticles(
                            victim,
                            data,
                            capTex,
                            0.0F,   // glow=0 不发光
                            (capTris) -> {
                                // 每个切面生成血液粒子
                                int bloodCount = 8;
                                if (!capTris.isEmpty()) {
                                    for (int j = 0; j < bloodCount; j++) {
                                        Triangle randTri = capTris.get(rand.nextInt(capTris.size()));
                                        float r1 = rand.nextFloat();
                                        float r2 = rand.nextFloat();
                                        if (r2 < r1) { float tmp = r2; r2 = r1; r1 = tmp; }
                                        Vec3d bloodPos = randTri.p1.pos.scale(r1)
                                                .add(randTri.p2.pos.scale(r2 - r1))
                                                .add(randTri.p3.pos.scale(1.0F - r2));
                                        bloodPos = bloodPos.addVector(
                                                victim.posX, victim.posY, victim.posZ);
                                        ParticleBlood blood = new ParticleBlood(
                                                victim.world,
                                                bloodPos.x, bloodPos.y, bloodPos.z,
                                                1.0F, 0.4F + rand.nextFloat() * 0.4F,
                                                18 + rand.nextInt(10), 0.05F
                                        );
                                        Vec3d dir = new Vec3d(msg.normX, msg.normY, msg.normZ)
                                                .scale(-0.6)
                                                .add(new Vec3d(
                                                        rand.nextDouble() * 0.4 - 0.2,
                                                        rand.nextDouble() * 0.4 - 0.2,
                                                        rand.nextDouble() * 0.4 - 0.2));
                                        blood.motion((float) dir.x, (float) dir.y, (float) dir.z);
                                        blood.color(0.5F, 0.1F, 0.1F, 1.0F);
                                        blood.onUpdate();
                                        Minecraft.getMinecraft().effectRenderer.addEffect(blood);
                                    }
                                }
                            }
                    );
                    // 把所有碎块粒子加入渲染器
                    for (ParticleSlicedMob p : particles) {
                        Minecraft.getMinecraft().effectRenderer.addEffect(p);
                    }
                //}
            });
            return null;
        }
    }
}