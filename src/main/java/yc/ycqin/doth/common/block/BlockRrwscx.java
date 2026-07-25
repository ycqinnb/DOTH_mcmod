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
 * Rrwscx 方块 —— 六个面全部渲染宇宙星云效果。
 * 与 BlueCreeper 方块相同的星空渲染，但使用 rrwscx.png 作为星图。
 */
public class BlockRrwscx extends Block implements ITileEntityProvider, IBlockCosmicRenderer {

    public BlockRrwscx() {
        super(Material.IRON);
        setRegistryName("rrwscx_block");
        setUnlocalizedName("doth.rrwscx_block");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(5.0F);
        setResistance(2000.0F);
        setLightLevel(0.6F);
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
        return ClientEvent.RRWSCX_STAR;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarDensity(IBlockState state) {
        return 0.3f; // 星星更稀疏
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarSize(IBlockState state) {
        return 2.5f; // 每颗星星更大
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getColorShift(IBlockState state) {
        return 0.85f; // 强烈五彩斑斓
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getAutoRotate(IBlockState state) {
        return 1.0f; // 360° 自动旋转
    }
}
