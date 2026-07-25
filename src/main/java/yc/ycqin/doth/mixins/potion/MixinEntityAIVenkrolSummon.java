package yc.ycqin.doth.mixins.potion;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.potion.PotionDisorder;


@Mixin(value = EntityAIVenkrolSummon.class,remap = false)
public abstract class MixinEntityAIVenkrolSummon {

    @Shadow(remap = false)
    private EntityPStationaryArchitect parentEntity;

    @Shadow(remap = false)
    private int attackTimer;

    @Shadow(remap = false)
    private int limit;

    @Shadow(remap = false)
    private int sLimit;

    @Shadow(remap = false)
    private boolean locked;

    @Inject(method = "func_75246_d", at = @At("HEAD"), cancellable = true, remap = false)
    private void onUpdateAI(CallbackInfo ci) {
        if (parentEntity.isPotionActive(PotionDisorder.DISORDER)) {
            // 如果处于失调状态，直接取消 AI 的所有行为，但不取消 AI 本身（避免后续恢复问题）
            // 这里将 attackTimer 设为负值，阻止召唤逻辑
            if (attackTimer > 0) {
                attackTimer = -1; // 重置召唤进度
            }
            // 跳过本次更新（不执行原方法中的任何召唤判断）
            ci.cancel();
        }
    }
}