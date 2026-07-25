package yc.ycqin.doth.mixins.mobend;

import me.ichun.mods.morph.client.model.ModelMorph;
import net.minecraft.client.model.ModelRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = ModelMorph.class,remap = false)
public abstract class MixinModelMorph {

    /**
     * @author ycqin
     * @reason 修复崩溃
     */
    @SideOnly(Side.CLIENT)
    @Overwrite
    public void matchRotation(ModelRenderer clone, ModelRenderer ori, int depth) {
        if (depth > 20) return; // 与原逻辑保持一致

        // 复制位置和旋转角度
        clone.setRotationPoint(ori.rotationPointX, ori.rotationPointY, ori.rotationPointZ);
        clone.rotateAngleX = ori.rotateAngleX;
        clone.rotateAngleY = ori.rotateAngleY;
        clone.rotateAngleZ = ori.rotateAngleZ;

        // 安全处理子节点
        if (ori.childModels != null && clone.childModels != null) {
            int size = Math.min(ori.childModels.size(), clone.childModels.size());
            for (int i = 0; i < size; i++) {
                ModelRenderer cloneChild = clone.childModels.get(i);
                ModelRenderer child = ori.childModels.get(i);
                if (cloneChild != null && child != null) {
                    matchRotation(cloneChild, child, depth + 1);
                }
            }
        }
    }
}
