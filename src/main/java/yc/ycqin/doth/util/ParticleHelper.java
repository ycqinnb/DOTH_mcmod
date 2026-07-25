package yc.ycqin.doth.util;

import com.hbm.particle.ParticleBlood;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

@SideOnly(Side.CLIENT)
public class ParticleHelper {

    public static void spawnWaterDrops(EntityLivingBase entity, int count) {
        World world = entity.world;
        if (!world.isRemote) return;

        // 眼部基础位置(双眼中心)
        double eyeX = entity.posX;
        double eyeY = entity.posY + entity.getEyeHeight() - 0.05;
        double eyeZ = entity.posZ;

        // 获取头部朝向
        float yaw = entity.rotationYawHead;
        double rad = Math.toRadians(yaw);
        double forwardX = -Math.sin(rad);
        double forwardZ = Math.cos(rad);

        // 左右方向(垂直于朝向)
        double leftX = -forwardZ;
        double leftZ = forwardX;

        // 外眼角偏移量
        double lateralOffset = 0.15;  // 左右偏移
        double forwardOffset = 0.3;   // 向前偏移(让眼角更立体)

        // 左外眼角坐标
        double leftEyeX = eyeX + leftX * lateralOffset + forwardX * forwardOffset;
        double leftEyeZ = eyeZ + leftZ * lateralOffset + forwardZ * forwardOffset;
        // 右外眼角坐标
        double rightEyeX = eyeX - leftX * lateralOffset + forwardX * forwardOffset;
        double rightEyeZ = eyeZ - leftZ * lateralOffset + forwardZ * forwardOffset;

        // ★ 随机选择左眼(true)或右眼(false)
        boolean isLeft = entity.getRNG().nextBoolean();

        // 确定目标眼角坐标
        double baseX = isLeft ? leftEyeX : rightEyeX;
        double baseZ = isLeft ? leftEyeZ : rightEyeZ;

        // 生成 count 个粒子(全部来自同一侧)
        for (int i = 0; i < count; i++) {
            double x = baseX + (entity.getRNG().nextDouble() - 0.5) * 0.03;
            double y = eyeY + (entity.getRNG().nextDouble() - 0.5) * 0.03;
            double z = baseZ + (entity.getRNG().nextDouble() - 0.5) * 0.03;

            double vx = (entity.getRNG().nextDouble() - 0.5) * 0.005;
            double vy = -0.08 - entity.getRNG().nextDouble() * 0.04;
            double vz = (entity.getRNG().nextDouble() - 0.5) * 0.005;

            WaterDropParticle particle = new WaterDropParticle(world, x, y, z, vx, vy, vz);
            particle.setRBGColorF(0.0F, 0.1F, 0.9F);
            Minecraft.getMinecraft().effectRenderer.addEffect(particle);
        }
    }

    // 绕Y轴旋转速度向量
    private static double[] rotateVelocity(double vx, double vy, double vz, float yawDeg) {
        double rad = Math.toRadians(yawDeg);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        double newX = vx * cos + vz * sin;
        double newZ = -vx * sin + vz * cos;
        return new double[]{newX, vy, newZ};
    }

    // 自定义粒子类(保留,用于精细控制)
    @SideOnly(Side.CLIENT)
    private static class WaterDropParticle extends Particle {
        public WaterDropParticle(World world, double x, double y, double z,
                                 double motionX, double motionY, double motionZ) {
            super(world, x, y, z, motionX, motionY, motionZ);
            // 默认颜色由外部设置,这里给个备用
            this.particleRed = 0.0F;
            this.particleGreen = 0.1F;
            this.particleBlue = 0.9F;
            this.particleAlpha = 0.9F;
            this.particleScale = 1F;
            this.particleMaxAge = 25;
            this.motionX = motionX;
            this.motionY = motionY;
            this.motionZ = motionZ;
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
        }
    }


    @SideOnly(Side.CLIENT)
    public static void spawnBloodSpit(Entity entity) {
        World world = entity.world;
        Minecraft mc = Minecraft.getMinecraft();
        int count = 1; 
        double x = entity.posX;
        double y = entity.posY + entity.getEyeHeight() - 0.2; // 从嘴巴位置偏下一点
        double z = entity.posZ;

        Random rand = world.rand;

        // 获取实体朝向，让血滴有向前下方的惯性（模拟"吐"的动作）
        Vec3d look = entity.getLookVec();
        double baseHorizX = look.x * 0.08;
        double baseHorizZ = look.z * 0.08;

        for (int i = 0; i < count; i++) {
            // 沿用原有的血滴飞行轨迹参数
            final double velX = baseHorizX + (rand.nextDouble() - 0.5) * 0.01;
            final double velZ = baseHorizZ + (rand.nextDouble() - 0.5) * 0.01;
            final double velY = -(0.25 + rand.nextDouble() * 0.11);

            // ==== 使用 HBM ParticleBlood（与 dragon_slash 分尸特效一致） ====
            ParticleBlood blood = new ParticleBlood(
                    world, x, y, z,
                    1.0F,                               // scale
                    0.4F + rand.nextFloat() * 0.4F,     // size
                    18 + rand.nextInt(10),              // maxAge
                    0.05F                               // gravity
            );
            blood.motion((float) velX, (float) velY, (float) velZ);
            blood.color(0.5F, 0.1F, 0.1F, 1.0F);       // 暗红色，与切割一致
            blood.onUpdate();
            mc.effectRenderer.addEffect(blood);
        }
    }
}
