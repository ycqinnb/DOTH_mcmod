package yc.ycqin.doth.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.client.render.block.IBlockCosmicRenderer;
import yc.ycqin.doth.common.item.ItemReg;
import yc.ycqin.doth.event.ClientEvent;

import javax.annotation.Nullable;

/**
 * 本源的注视 —— 极稀疏的大型红色星辰，缓缓自转。
 */
public class BlockGazeOfOrigin extends Block implements ITileEntityProvider, IBlockCosmicRenderer {

    public BlockGazeOfOrigin() {
        super(Material.IRON);
        setRegistryName("gaze_of_origin");
        setUnlocalizedName("doth.gaze_of_origin");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(5.0F);
        setResistance(2000.0F);
        setLightLevel(0.4F);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCosmic();
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return true; }
    @Override
    public boolean isFullCube(IBlockState state) { return true; }

    // ---- IBlockCosmicRenderer ----

    @Override
    @SideOnly(Side.CLIENT)
    public TextureAtlasSprite getMaskTexture(IBlockState state) {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(
                new ResourceLocation(DOTHMod.MODID, "blocks/white_smooth").toString()
        );
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getMaskOpacity(IBlockState state) {
        return 1.0F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public TextureAtlasSprite getStarTexture(IBlockState state) {
        return ClientEvent.RED_STAR;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarDensity(IBlockState state) {
        return 0.15f; // 15%概率 → 约40颗/面
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarSize(IBlockState state) {
        return 3.0f; // 适中大小
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getColorShift(IBlockState state) {
        return 0.0f;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getAutoRotate(IBlockState state) {
        return 0.25f;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarSharpness(IBlockState state) {
        return 1.0f;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarThreshold(IBlockState state) {
        return 0.0f; // 不用阈值了，靠槽位稀疏化
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getStarSlotCount(IBlockState state) {
        return 1; // 10个星图槽位中只1个用red_star，其余9个空白
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarGlow(IBlockState state) {
        return 1.0f; // 光晕模式：保留完整红色渐变
    }
}
