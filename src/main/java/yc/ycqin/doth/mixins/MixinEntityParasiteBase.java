package yc.ycqin.doth.mixins;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yc.ycqin.doth.common.block.BlockReg;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;

import java.util.Random;

@Mixin(EntityParasiteBase.class)
public abstract class MixinEntityParasiteBase {

    @Inject(
            method = "func_70686_a",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void onCanAttackClass(Class<? extends EntityLivingBase> cls, CallbackInfoReturnable<Boolean> cir) {
        if (cls != EntityPlayer.class && cls != EntityPlayerMP.class) {
            String name = null;

            try {
                name = EntityList.getKey(cls).toString();
            } catch (Exception var4) {
                cir.setReturnValue(true);
            }

            if (name == null) {
                cir.setReturnValue(true);
            } else if (name.contains("srparasites") || name.contains("doth")) {
                cir.setReturnValue(false);
            } else {
                cir.setReturnValue(!SRPConfig.mobAttackingFull || !ParasiteEventEntity.checkName(name, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite));
            }
        } else {
            cir.setReturnValue(true);
        }
    }

}
