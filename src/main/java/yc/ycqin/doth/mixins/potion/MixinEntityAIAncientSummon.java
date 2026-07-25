package yc.ycqin.doth.mixins.potion;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIAncientSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.potion.PotionDisorder;

@Mixin(value = EntityAIAncientSummon.class,remap = false)
public abstract class MixinEntityAIAncientSummon {

    @Shadow(remap = false)
    private EntityParasiteBase parentEntity;

    /**
     * 在 AI 更新开始时检查失调效果，如果有则取消整个更新，禁用召唤
     */
    @Inject(method = "func_75246_d", at = @At("HEAD"), cancellable = true, remap = false)
    private void onUpdateAI(CallbackInfo ci) {
        if (parentEntity != null && parentEntity.isPotionActive(PotionDisorder.DISORDER)) {
            ci.cancel();
        }
    }
}
