package yc.ycqin.doth.mixins;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteSpreading;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.block.BlockReg;

import java.util.Random;

@Mixin(BlockParasiteSpreading.class)
public abstract class MixinBlockParasiteSpreading {

    @Inject(
            method = "SpreadBiome",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void onSpreadBiome(World worldIn, BlockPos pos, int age, int type, CallbackInfo ci) {
        if (worldIn.getBlockState(pos).getBlock() == BlockReg.ALTAR_CONTROLLER) ci.cancel();
    }

    @Inject(
            method = "spreadBiomeBlockStain",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void onSpreadBiomeBlockStain(World worldIn, BlockPos pos, Random rand, CallbackInfo ci){
        if (worldIn.getBlockState(pos).getBlock() == BlockReg.ALTAR_CONTROLLER) ci.cancel();
    }
}
