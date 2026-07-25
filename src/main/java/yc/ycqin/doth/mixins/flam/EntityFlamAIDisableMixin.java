package yc.ycqin.doth.mixins.flam;

import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam;
import net.minecraft.entity.ai.EntityAIBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yc.ycqin.doth.common.Iplayer.IPlayerFlam;

@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam$AIMoveRandom",
        "com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam$AIChargeAttack"
})
public abstract class EntityFlamAIDisableMixin extends EntityAIBase {

    @Final
    @Shadow(remap = false)
    private EntityFlam this$0;

    @Inject(method = "func_75250_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void onShouldExecute(CallbackInfoReturnable<Boolean> cir) {
        // 如果是由玩家发射的，则禁用 AI
        if (((IPlayerFlam) this.this$0).getPlayerFather() != null) {
            cir.setReturnValue(false);
        }
    }
}