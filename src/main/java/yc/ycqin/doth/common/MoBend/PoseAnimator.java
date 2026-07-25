package yc.ycqin.doth.common.MoBend;

import goblinbob.mobends.core.client.event.DataUpdateHandler;
import goblinbob.mobends.standard.data.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PoseAnimator {
    @Optional.Method(modid = "mobends")
    public static void applyKneelPose(PlayerData data) {
        float smooth = 0.7f;

        data.localOffset.slideTo(0, -3.2f, 0, smooth);
        data.globalOffset.slideTo(0, -3.2f, 0, smooth);

        data.body.rotation.setSmoothness(smooth).orientX(25f);
        data.centerRotation.orientZero();

        data.rightLeg.rotation.setSmoothness(smooth).orientX(26.1f);
        data.rightForeLeg.rotation.setSmoothness(smooth).orientX(64.46f);
        data.leftLeg.rotation.setSmoothness(smooth).orientX(-70.79f);
        data.leftForeLeg.rotation.setSmoothness(smooth).orientX(76.17f);

        data.leftArm.rotation.setSmoothness(smooth).orientX(0f);
        data.rightArm.rotation.setSmoothness(smooth).orientX(0f);
        data.leftForeArm.rotation.setSmoothness(smooth).orientX(0f);
        data.rightForeArm.rotation.setSmoothness(smooth).orientX(0f);

        float headPitch = (Float) data.headPitch.get();
        float headYaw   = (Float) data.headYaw.get();
        data.head.rotation.setSmoothness(1f)
                .orientX(headPitch + 39.1f)
                .rotateY(headYaw);

        data.renderRotation.setSmoothness(0.7f).orientZero();
    }

    @Optional.Method(modid = "mobends")
    public static void applyBowPose(PlayerData data) {
        float smooth = 0.7f;
        data.body.rotation.setSmoothness(smooth).orientX(23.79f);
        data.centerRotation.orientZero();

        data.leftLeg.rotation.setSmoothness(smooth).orientX(0f);
        data.rightLeg.rotation.setSmoothness(smooth).orientX(0f);
        data.leftForeLeg.rotation.setSmoothness(smooth).orientX(0f);
        data.rightForeLeg.rotation.setSmoothness(smooth).orientX(0f);

        data.rightArm.rotation.setSmoothness(smooth)
                .orientX(2.02f)
                .orientY(-15.95f)
                .orientZ(-33.44f);
        data.rightForeArm.rotation.setSmoothness(smooth).orientX(-51.78f);

        data.leftArm.rotation.setSmoothness(smooth).orientX(0f);
        data.leftForeArm.rotation.setSmoothness(smooth).orientX(0f);

        float headPitch = (Float) data.headPitch.get();
        float headYaw   = (Float) data.headYaw.get();
        data.head.rotation.setSmoothness(1f)
                .orientX(headPitch + 44.42f)
                .rotateY(headYaw);

        data.renderRotation.setSmoothness(smooth).orientZero();
        data.localOffset.slideToZero(smooth);
        data.globalOffset.slideToZero(smooth);
    }

    /**
     * 植物大战僵尸式进食动画
     * 双手轮流弯向嘴巴区域，模拟啃咬进食
     */
    @Optional.Method(modid = "mobends")
    public static void applyEatPose(PlayerData data) {
        float smooth = 0.7f;

        // ---- 振荡时间 ----
        boolean clientOk = Minecraft.getMinecraft().player != null
                && Minecraft.getMinecraft().player.world != null;
        float t;
        if (clientOk) {
            long worldTime = Minecraft.getMinecraft().player.world.getTotalWorldTime() % 24000;
            t = (float) ((worldTime * 0.12) % (Math.PI * 2));
        } else {
            t = (float) ((System.currentTimeMillis() * 0.004) % (Math.PI * 2));
        }

        // 左右手 180° 交替
        float leftP  = t;
        float rightP = (float) (t + Math.PI);

        // ---- 手臂计算 ----
        // sin 在正半周期时手抬起（送到嘴边），负半周期时放下
        // 用 max(0, sin) 确保只有抬起的动作，放下时恢复自然垂落
        float leftSin  = (float) Math.max(0, Math.sin(leftP));
        float rightSin = (float) Math.max(0, Math.sin(rightP));

        // 上臂：向前摆动，把肩膀送到嘴附近（-X = 向前）
        float leftUpperX  = -leftSin  * 45.0f;
        float rightUpperX = -rightSin * 45.0f;

        // 增加小幅横向收拢，让手更靠近脸（Z轴旋转向身体内侧）
        float leftUpperZ  =  leftSin  * 60.0f;
        float rightUpperZ = -rightSin * 60.0f;

        data.leftArm.rotation.setSmoothness(smooth)
                .orientX(leftUpperX)
                .orientZ(leftUpperZ);
        data.rightArm.rotation.setSmoothness(smooth)
                .orientX(rightUpperX)
                .orientZ(rightUpperZ);

        // 前臂：向上弯曲，把手送到嘴边（-X = 向上弯）
        // 更大的角度让手真正碰到嘴部区域
        float leftForeX  = -leftSin  * 75.0f;
        float rightForeX = -rightSin * 75.0f;

        data.leftForeArm.rotation.setSmoothness(smooth)
                .orientX(leftForeX);
        data.rightForeArm.rotation.setSmoothness(smooth)
                .orientX(rightForeX);

        // ---- 身体：前倾 + 轻微晃动 ----
        data.body.rotation.setSmoothness(smooth)
                .orientX(15.0f + (float) (Math.sin(t) * 2.0f));
        data.centerRotation.orientZero();

        // ---- 腿部：微微分开 + 微屈，更自然 ----
        data.leftLeg.rotation.setSmoothness(smooth).orientX(-5.0f);
        data.rightLeg.rotation.setSmoothness(smooth).orientX(-5.0f);
        data.leftForeLeg.rotation.setSmoothness(smooth).orientX(10.0f);
        data.rightForeLeg.rotation.setSmoothness(smooth).orientX(10.0f);

        // ---- 头部：低头 + 随节奏微微点头 ----
        float headPitch = (Float) data.headPitch.get();
        float headYaw   = (Float) data.headYaw.get();
        float headDown  = (float) (Math.abs(Math.sin(t)) * 8.0f);
        data.head.rotation.setSmoothness(1f)
                .orientX(headPitch + headDown + 20.0f)  // 20°基础低头
                .rotateY(headYaw);

        // ---- 稳定的整体偏移 ----
        data.renderRotation.setSmoothness(smooth).orientZero();
        data.localOffset.slideToZero(smooth);
        data.globalOffset.slideToZero(smooth);
    }

    @Optional.Method(modid = "mobends")
    public static void applySitPose(PlayerData data) {
        data.localOffset.slideTo(0, -3.9f, 0, 0.7f);
        data.globalOffset.slideTo(0, -3.9f, 0, 0.7f);

        data.centerRotation.setSmoothness(0.3F).orientZero();
        data.head.rotation.orientX((Float)data.headPitch.get()).rotateY((Float)data.headYaw.get());
        data.body.rotation.orientY(0.0F).setSmoothness(0.5F);
        data.leftLeg.rotation.orientX(-90.0F).rotateZ(-10.0F).rotateY(-15.0F);
        data.rightLeg.rotation.orientX(-90.0F).rotateZ(10.0F).rotateY(15.0F);
        data.leftForeLeg.rotation.orientX(10.0F);
        data.rightForeLeg.rotation.orientX(10.0F);
        data.leftArm.rotation.orientX(0.0F).rotateZ(-10.0F);
        data.leftForeArm.rotation.orientX(-10.0F);
        data.rightArm.rotation.orientX(0.0F).rotateZ(10.0F);
        data.rightForeArm.rotation.orientX(-10.0F);
        data.renderRotation.orientZero();
        data.renderLeftItemRotation.orientZero();
        data.renderRightItemRotation.orientZero();
    }
    @Optional.Method(modid = "mobends")
    public static void applySleepPose(PlayerData data) {
        float smooth = 0.7f;

        // 1. 整体旋转：向后躺下（绕 X 轴 -90 度，使背部着地）
        //    如果效果相反（向前趴），改为 90f
        data.centerRotation.setSmoothness(smooth).orientX(-90f);

        // 2. 整体下移，使身体接触地面（数值可能需要微调）
        data.localOffset.slideTo(0, -10.3f, 0, smooth);
        data.globalOffset.slideTo(0, -10.3f, 0, smooth);

        data.renderRotation.setSmoothness(smooth).orientZero();

        // 3. 躯干本身无需额外旋转
        data.body.rotation.setSmoothness(smooth).orientZero();

        // 4. 四肢复位为自然伸直状态（平躺时腿伸直，手臂自然放在身体两侧）
        data.leftLeg.rotation.setSmoothness(smooth).orientZero();
        data.rightLeg.rotation.setSmoothness(smooth).orientZero();
        data.leftForeLeg.rotation.setSmoothness(smooth).orientZero();
        data.rightForeLeg.rotation.setSmoothness(smooth).orientZero();

        data.leftArm.rotation.setSmoothness(smooth).orientZero();
        data.rightArm.rotation.setSmoothness(smooth).orientZero();
        data.leftForeArm.rotation.setSmoothness(smooth).orientZero();
        data.rightForeArm.rotation.setSmoothness(smooth).orientZero();

        // 5. 头部：可以稍微侧转，模拟睡觉姿势（可选）
        float headYaw = (Float) data.headYaw.get();
        data.head.rotation.setSmoothness(1f)
                .orientX(0f)
                .rotateY(headYaw + 30f); // 头部侧转30度，像侧睡
        // 如果希望头部平躺，可以注释掉 rotateY

        // 6. 物品旋转重置
        data.renderRightItemRotation.setSmoothness(smooth).orientZero();
        data.renderLeftItemRotation.setSmoothness(smooth).orientZero();
    }

    @Optional.Method(modid = "mobends")
    public static void applyCurlUpPose(PlayerData data) {
        float smooth = 0.7f;

        // 1. 下沉（可能需根据实际调整）
        data.localOffset.slideTo(0, -4.3f, 0, smooth);
        data.globalOffset.slideTo(0, -4.3f, 0, smooth);
        data.renderRotation.setSmoothness(smooth).orientZero();

        // 2. 身体前倾 30°
        data.body.rotation.setSmoothness(smooth).orientX(30f);
        data.centerRotation.orientZero();

        // 3. 大腿向前上抬（膝盖向胸口），小腿向前折叠（脚底朝后？）
        //    大腿：负X 抬起到胸前；小腿：正X 向前弯
        data.leftLeg.rotation.setSmoothness(smooth).orientX(-120f);
        data.rightLeg.rotation.setSmoothness(smooth).orientX(-120f);
        data.leftForeLeg.rotation.setSmoothness(smooth).orientX(90f);
        data.rightForeLeg.rotation.setSmoothness(smooth).orientX(90f);

        // 4. 手臂（保持你满意的版本）
        data.rightArm.rotation.setSmoothness(smooth)
                .orientX(-100f)
                .orientY(0f)
                .orientZ(-20f);
        data.rightForeArm.rotation.setSmoothness(smooth).orientX(-60f);
        data.leftArm.rotation.setSmoothness(smooth)
                .orientX(-100f)
                .orientY(0f)
                .orientZ(20f);
        data.leftForeArm.rotation.setSmoothness(smooth).orientX(-60f);

        // 5. 头部低头
        float headPitch = (Float) data.headPitch.get();
        float headYaw = (Float) data.headYaw.get();
        data.head.rotation.setSmoothness(1f)
                .orientX(headPitch + 60f)
                .rotateY(headYaw);

        // 6. 物品归零
        data.renderRightItemRotation.setSmoothness(smooth).orientZero();
        data.renderLeftItemRotation.setSmoothness(smooth).orientZero();
    }
}
