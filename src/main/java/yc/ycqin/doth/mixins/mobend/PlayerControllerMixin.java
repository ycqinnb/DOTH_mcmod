package yc.ycqin.doth.mixins.mobend;

import goblinbob.mobends.standard.animation.controller.PlayerController;
import goblinbob.mobends.standard.data.PlayerData;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.Optional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yc.ycqin.doth.common.MoBend.CapabilityPose;
import yc.ycqin.doth.common.MoBend.PoseAnimator;
import yc.ycqin.doth.common.MoBend.PoseType;

import java.util.Collection;

@Mixin(value = PlayerController.class, remap = false)
public class PlayerControllerMixin {

    @Optional.Method(modid = "mobends")
    @Inject(method = "perform", at = @At("RETURN"))
    private void injectKneel(PlayerData data, CallbackInfoReturnable<Collection<String>> cir) {
        // 如果 EpicFight 也装了，优先用 EpicFight 的姿势系统
        if (net.minecraftforge.fml.common.Loader.isModLoaded("epicfight")) return;
        Entity entity = data.getEntity();
        if (entity == null) return;
        CapabilityPose.IPoseCapability cap = entity.getCapability(CapabilityPose.POSE_CAP, null);
        if (cap == null) return;
        int id = cap.getPoseId();
        PoseType pose = PoseType.fromId(id);
        switch (pose) {
            case KNEEL:
                PoseAnimator.applyKneelPose(data);
                break;
            case BOW:
                PoseAnimator.applyBowPose(data);
                break;
            case EAT:
                PoseAnimator.applyEatPose(data);
                break;
            case Sit:
                PoseAnimator.applySitPose(data);
                break;
            case Sleep:
                PoseAnimator.applySleepPose(data);
                break;
            case CurlUp:
                PoseAnimator.applyCurlUpPose(data);
            default:
                break;
        }
    }
}
