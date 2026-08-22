package yc.ycqin.doth.mixins.hbm;

import com.hbm.main.ModEventHandler;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 节流 HBM 每 ~5 秒对所有玩家广播的 SurveyPacket。
 * 改为每 30 秒发一次（RBMK 柱高度变化极慢，30 秒完全可接受）。
 */
@Mixin(value = ModEventHandler.class, remap = false)
public class MixinModEventHandler {

    @Unique
    private static long doth$lastSurveyTick = Long.MIN_VALUE;

    @Inject(method = "worldTick", at = @At(
        value = "INVOKE",
        target = "Lnet/minecraftforge/fml/common/network/simpleimpl/SimpleNetworkWrapper;sendToAll(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;)V"
    ), cancellable = true, remap = false)
    private void throttleSurveyPacket(TickEvent.WorldTickEvent event, CallbackInfo ci) {
        if (event.world == null || event.world.isRemote) return;
        long currentTick = event.world.getTotalWorldTime();
        if (currentTick - doth$lastSurveyTick < 600) { // 30 秒
            ci.cancel();
            return;
        }
        doth$lastSurveyTick = currentTick;
    }
}
