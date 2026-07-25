package yc.ycqin.doth.mixins;

import com.dhanantry.scapeandrunparasites.util.convert.BeckonBlockInfestation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.block.BlockReg;

import java.util.Random;

@Mixin(BeckonBlockInfestation.class)
public class MixinBeckonBlockInfestation {

    @Inject(
            method = "beckonInfestation",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void onBeckonInfestation(World worldIn, BlockPos pos, Random rand, int stage, boolean fromVenkrol, CallbackInfo ci) {
        if (worldIn.getBlockState(pos).getBlock() == BlockReg.ALTAR_CONTROLLER) ci.cancel();
    }
}
