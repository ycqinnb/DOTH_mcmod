package yc.ycqin.doth.mixins;
import com.dhanantry.scapeandrunparasites.client.model.entity.infected.ModelInfHuman;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelInfHuman.class)
@SideOnly(Side.CLIENT)
public class MixinModelInfHuman {
    @Inject(method = "func_78087_a", at = @At("HEAD"), cancellable = true,remap = false)
    private void onSetRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                     float netHeadYaw, float headPitch, float scaleFactor,
                                     Entity entityIn, CallbackInfo ci) {
        if (!(entityIn instanceof EntityParasiteBase)) {
            // 对非寄生虫实体，只设置头部简单旋转并取消原方法
            ModelInfHuman self = (ModelInfHuman)(Object)this;
            self.head.rotateAngleY = netHeadYaw * 0.017453292F;
            self.head.rotateAngleX = headPitch * 0.017453292F;
            ci.cancel();
        }
    }
}