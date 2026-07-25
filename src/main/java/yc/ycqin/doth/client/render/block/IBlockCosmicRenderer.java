package yc.ycqin.doth.client.render.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.event.ClientEvent;

/**
 * 实现此接口的方块将自动获得宇宙（cosmic）着色器覆盖层
 * 与 {@code ICosmicRenderItem} 对应，用于方块端
 */
public interface IBlockCosmicRenderer {

    @SideOnly(Side.CLIENT)
    TextureAtlasSprite getMaskTexture(IBlockState state);

    @SideOnly(Side.CLIENT)
    float getMaskOpacity(IBlockState state);

    /**
     * 返回星星纹理（cosmic shader 中的星图）。
     * 默认使用 blue_creeper.png，子类可覆盖以使用不同星图。
     */
    @SideOnly(Side.CLIENT)
    default TextureAtlasSprite getStarTexture(IBlockState state) {
        return ClientEvent.NEBULA;
    }

    /** 星星密度 0.0-1.0，默认 1.0，越低越稀疏 */
    @SideOnly(Side.CLIENT)
    default float getStarDensity(IBlockState state) { return 1.0f; }

    /** 星星大小倍率 >=1.0，默认 1.0 */
    @SideOnly(Side.CLIENT)
    default float getStarSize(IBlockState state) { return 1.0f; }

    /** 五彩斑斓强度 0.0-1.0，默认 0.0（无变色） */
    @SideOnly(Side.CLIENT)
    default float getColorShift(IBlockState state) { return 0.0f; }

    /** 自转速度 0.0-1.0，默认 0.0（跟随视角），>0 时自动旋转 */
    @SideOnly(Side.CLIENT)
    default float getAutoRotate(IBlockState state) { return 0.0f; }

    /** 纹理锐度 >=1.0，默认 1.0（线性）。值越大，只显示纹理亮部，适合带渐变光晕的星图 */
    @SideOnly(Side.CLIENT)
    default float getStarSharpness(IBlockState state) { return 1.0f; }

    /** 亮度阈值 0.0-1.0，默认 0.0。低于此值的红色通道直接裁为0，适合有大面积暗部光晕的纹理 */
    @SideOnly(Side.CLIENT)
    default float getStarThreshold(IBlockState state) { return 0.0f; }

    /** 星图槽位数 1-10，默认10。值越小星星越稀疏。无尽贪婪用10张不同图，我们用空白填充剩余槽位 */
    @SideOnly(Side.CLIENT)
    default int getStarSlotCount(IBlockState state) { return 10; }

    /** 渐变光晕模式 0=星场(亮度控透明度) 1=光晕(保留完整渐变)，默认0 */
    @SideOnly(Side.CLIENT)
    default float getStarGlow(IBlockState state) { return 0.0f; }
}
