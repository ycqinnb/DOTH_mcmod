package yc.ycqin.doth.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 坐垫模型 —— 对标 26.3 的 CushionModel
 * 16×4×16 像素盒子（匹配纹理 UV 分区），渲染时 scale 到 14/16 × 2/16
 */
@SideOnly(Side.CLIENT)
public class ModelCushion extends ModelBase {
    private final ModelRenderer box;

    public ModelCushion() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.box = new ModelRenderer(this, 0, 0);
        // 与 26.3 一致：CubeDeformation(-0.005) 微缩防止 z-fighting
        this.box.addBox(-8.0F, -2.0F, -8.0F, 16, 4, 16, -0.005F);
    }

    public void render(float scale) {
        this.box.render(scale);
    }
}
