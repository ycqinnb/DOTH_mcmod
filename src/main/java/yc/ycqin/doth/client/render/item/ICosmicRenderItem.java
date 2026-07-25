package yc.ycqin.doth.client.render.item;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/**
 * 实现此接口的物品将自动应用宇宙（cosmic）着色器覆盖层
 */
public interface ICosmicRenderItem {

    @SideOnly(Side.CLIENT)
    TextureAtlasSprite getMaskTexture(ItemStack stack, @Nullable EntityLivingBase player);

    @SideOnly(Side.CLIENT)
    float getMaskOpacity(ItemStack stack, @Nullable EntityLivingBase player);
}
