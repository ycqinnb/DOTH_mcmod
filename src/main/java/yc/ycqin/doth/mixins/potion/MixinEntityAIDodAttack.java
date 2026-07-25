package yc.ycqin.doth.mixins.potion;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIDodAttack;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.potion.PotionDisorder;

@Mixin(value = EntityAIDodAttack.class,remap = false)
public abstract class MixinEntityAIDodAttack {

    @Shadow(remap = false)
    private EntityPDispatcher parent;

    /**
     * 在 AI 更新开始时检查失调效果，如果有则取消整个更新，禁用所有召唤、存储、支援行为
     */
    @Inject(method = "func_75246_d", at = @At("HEAD"), cancellable = true, remap = false)
    private void onUpdateAI(CallbackInfo ci) {
        if (parent != null && parent.isPotionActive(PotionDisorder.DISORDER)) {
            ci.cancel();
        }
    }
}