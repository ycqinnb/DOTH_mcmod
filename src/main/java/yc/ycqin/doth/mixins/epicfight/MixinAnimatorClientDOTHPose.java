package yc.ycqin.doth.mixins.epicfight;

import java.util.Map;

import maninthehouse.epicfight.animation.Animator;
import maninthehouse.epicfight.animation.Joint;
import maninthehouse.epicfight.animation.LivingMotion;
import maninthehouse.epicfight.animation.types.StaticAnimation;
import maninthehouse.epicfight.capabilities.entity.LivingData;
import maninthehouse.epicfight.client.animation.AnimatorClient;
import maninthehouse.epicfight.client.model.ClientModels;
import maninthehouse.epicfight.model.Armature;
import maninthehouse.epicfight.utils.math.Vec3f;
import maninthehouse.epicfight.utils.math.VisibleMatrix4f;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.Optional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.MoBend.CapabilityPose;
import yc.ycqin.doth.common.MoBend.PoseType;

@Mixin(value = AnimatorClient.class, remap = false)
public abstract class MixinAnimatorClientDOTHPose extends Animator {

    @Accessor("livingAnimations") abstract Map<LivingMotion, StaticAnimation> getLivingAnimations();

    @Optional.Method(modid = "epicfight")
    @Inject(method = "setPoseToModel", at = @At("HEAD"))
    private void injectDOTHPose(float pt, CallbackInfo ci) {
        if (entitydata == null) return;
        EntityLivingBase e = entitydata.getOriginalEntity();
        if (!(e instanceof EntityPlayer) || e.world == null) return;
        CapabilityPose.IPoseCapability c = e.getCapability(CapabilityPose.POSE_CAP, null);
        if (c == null) return;
        PoseType p = PoseType.fromId(c.getPoseId());
        if (p == PoseType.NONE) return;
        Armature a = entitydata.getEntityModel(ClientModels.LOGICAL_CLIENT).getArmature();
        long wt = e.world.getTotalWorldTime();
        switch (p) {
            case Sleep:  sleep(a); break;
            case KNEEL:  kneel(a); break;
            case BOW:    bow(a); break;
            case EAT:    eat(a, wt); break;
            case Sit:    sit(a); break;
            case CurlUp: curl(a); break;
        }
    }

    // ====== setR: 覆盖关节旋转+可选Y偏移(和睡觉一样的模式) ======
    private static void setR(Armature a, int id, float dx, float dy, float dz, float yOff) {
        Joint j = a.findJointById(id); if (j == null) return;
        VisibleMatrix4f cur = j.getAnimatedTransform();
        VisibleMatrix4f rot = new VisibleMatrix4f();
        if (dx != 0) rot.rotateDegree(dx, new Vec3f(1,0,0));
        if (dy != 0) rot.rotateDegree(dy, new Vec3f(0,1,0));
        if (dz != 0) rot.rotateDegree(dz, new Vec3f(0,0,1));
        rot.m30 = cur.m30; rot.m31 = cur.m31 + yOff; rot.m32 = cur.m32; rot.m33 = cur.m33;
        j.setAnimatedTransform(rot);
    }
    private static void sR(Armature a, int id, float dx, float dy, float dz) { setR(a,id,dx,dy,dz,0); }
    private static void sX(Armature a, int id, float d) { setR(a,id,d,0,0,0); }
    private static void addR(Armature a, int id, float dx, float dy, float dz) {
        Joint j = a.findJointById(id); if (j == null) return;
        VisibleMatrix4f rot = new VisibleMatrix4f();
        if (dx != 0) rot.rotateDegree(dx, new Vec3f(1,0,0));
        if (dy != 0) rot.rotateDegree(dy, new Vec3f(0,1,0));
        if (dz != 0) rot.rotateDegree(dz, new Vec3f(0,0,1));
        VisibleMatrix4f.mul(j.getAnimatedTransform(), rot, j.getAnimatedTransform());
    }
    private static void aX(Armature a, int id, float d) { addR(a,id,d,0,0); }
    private static void aY(Armature a, int id, float d) { addR(a,id,0,d,0); }

    private static final int ROOT=0, TORSO=7, CHEST=8, HEAD=9;
    private static final int R_THIGH=1, R_SHIN=2, L_THIGH=4, L_SHIN=5;
    private static final int R_SHOULDER=10, R_ARM=11, R_HAND=12;
    private static final int L_SHOULDER=15, L_ARM=16, L_HAND=17;

    // ====== 姿势：完全模仿睡觉的做法 ======
    private static void sleep(Armature a) {
        Joint r = a.findJointById(ROOT);
        if (r != null) {
            VisibleMatrix4f cur = r.getAnimatedTransform();
            VisibleMatrix4f rot = new VisibleMatrix4f();
            rot.rotateDegree(90f, new Vec3f(1,0,0));
            rot.m30=cur.m30; rot.m31=cur.m31-0.76f; rot.m32=cur.m32; rot.m33=cur.m33;
            r.setAnimatedTransform(rot);
        }
        aY(a, HEAD, -30f);
    }

    private static void kneel(Armature a) {
        // 直接搬 MoBends 下跪参数（X轴取反）
        // localOffset(0,-3.2,0) → Y≈-0.24 (与睡觉-10.3→-0.76同比)
        setR(a, ROOT, 0, 0, 0, -0.24f);
        setR(a, TORSO, -25f, 0, 0, 0);
        setR(a, R_SHOULDER, -25f, 0, 0, 0);
        setR(a, L_SHOULDER, -25f, 0, 0, 0);
        sR(a, CHEST, 0, 0, 0);
        // 腿
        sX(a, R_THIGH, -26.1f);   sX(a, R_SHIN, -64.46f);
        sX(a, L_THIGH, 70.79f);   sX(a, L_SHIN, -76.17f);
        // 手臂自然
        sR(a, R_ARM, 0, 0, 0); sR(a, R_HAND, 0, 0, 0);
        sR(a, L_ARM, 0, 0, 0); sR(a, L_HAND, 0, 0, 0);
        aX(a, HEAD, -39.1f);
    }

    private static void bow(Armature a) {
        // 直接搬 MoBends 参数：body X=23.79, rightArm(2.02,-15.95,-33.44), rightForeArm X=-51.78, head X=44.42
        // 之前测试确认 EpicFight X 轴与 MoBends 反方向，故取反
        setR(a, TORSO, -23.79f, 0, 0, 0);
        setR(a, R_SHOULDER, -23.79f, 0, 0, 0);
        sR(a, CHEST, 0, 0, 0);
        sR(a, R_ARM, -2.02f, 15.95f, 33.44f);
        sX(a, R_HAND, 51.78f);
        sR(a, L_ARM, 0, 0, 0);
        sX(a, L_HAND, 0);
        aX(a, HEAD, -44.42f);
    }

    private static void eat(Armature a, long wt) {
        float t=(float)((wt*0.12)%(Math.PI*2)),ls=Math.max(0,(float)Math.sin(t)),rs=Math.max(0,(float)Math.sin(t+Math.PI));
        sR(a,L_ARM,ls*45f,0,-ls*60f); sX(a,L_HAND,ls*75f);
        sR(a,R_ARM,rs*45f,0,rs*60f); sX(a,R_HAND,rs*75f);
        setR(a,TORSO,-15f-(float)Math.sin(t)*2f,0,0,0);
        sX(a,L_THIGH,-5f); sX(a,R_THIGH,-5f);
        sX(a,L_SHIN,-10f); sX(a,R_SHIN,-10f);
        aX(a,HEAD,-20f-Math.abs((float)Math.sin(t))*8f);
    }

    private static void sit(Armature a) {
        setR(a, ROOT, 0, 0, 0, -0.5f);
        sR(a,L_THIGH,90f,15f,10f); sR(a,R_THIGH,90f,-15f,-10f);
        sX(a,L_SHIN,-10f); sX(a,R_SHIN,-10f);
        sR(a,L_ARM,0,0,10f); sX(a,L_HAND,10f);
        sR(a,R_ARM,0,0,-10f); sX(a,R_HAND,10f);
    }

    private static void curl(Armature a) {
        setR(a, ROOT, 0, 0, 0, -0.45f);
        setR(a, TORSO, -30f, 0, 0, 0);
        sR(a, CHEST, 0, 0, 0);
        sX(a,L_THIGH,120f); sX(a,R_THIGH,120f);
        sX(a,L_SHIN,-90f); sX(a,R_SHIN,-90f);
        sR(a,R_ARM,0,0,80f); sX(a,R_HAND,60f);
        sR(a,L_ARM,0,0,-80f); sX(a,L_HAND,60f);
        aX(a,HEAD,-60f);
    }
}
