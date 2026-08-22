package yc.ycqin.doth.mixins.hbm;

import com.hbm.tileentity.TileEntityTickingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 节流 HBM 机器每 tick 向周围玩家发送 NBTPacket 的频率。
 * 原来每台机器每 tick (20次/秒) 发一次包，
 * 节流后每台机器至少间隔 5 tick (4次/秒)，降低 80% 带宽占用。
 */
@Mixin(value = TileEntityTickingBase.class, remap = false)
public class MixinTileEntityTickingBase {

    @Unique
    private long doth$lastNetworkTick = Long.MIN_VALUE;

    @Inject(method = "networkPack", at = @At("HEAD"), cancellable = true, remap = false)
    private void throttlePackets(NBTTagCompound nbt, int range, CallbackInfo ci) {
        TileEntity self = (TileEntity) (Object) this;
        World world = self.getWorld();
        if (world == null || world.isRemote) return;
        long currentTick = world.getTotalWorldTime();
        if (currentTick - doth$lastNetworkTick < 5) {
            ci.cancel();
            return;
        }
        doth$lastNetworkTick = currentTick;
    }
}
