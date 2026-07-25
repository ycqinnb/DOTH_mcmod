package yc.ycqin.doth.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.client.render.block.IBlockCosmicRenderer;
import yc.ycqin.doth.common.item.ItemReg;

import javax.annotation.Nullable;

/**
 * 示范方块：带宇宙星云渲染。
 * 方块本身用 JSON 模型正常渲染，TESR 在此基础上叠加 cosmic shader。
 *
 * 如果想给你的方块加 cosmic 效果，只需：
 * 1. extends Block implements ITileEntityProvider, IBlockCosmicRenderer
 * 2. createNewTileEntity() 返回 new TileEntityCosmic()
 * 3. 注册 TileEntity + TESR（参考本类注释）
 */
public class BlockCosmicSample extends Block implements ITileEntityProvider, IBlockCosmicRenderer {

    public BlockCosmicSample() {
        super(Material.IRON);
        setRegistryName("cosmic_sample_block");
        setUnlocalizedName("doth.cosmic_sample_block");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(5.0F);
        setResistance(2000.0F);
        setLightLevel(0.5F);
    }

    // ---- TileEntity ----
    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCosmic();
    }

    // 方块模型正常渲染（不透明方块用 MODEL）
    @Override
    public boolean isOpaqueCube(IBlockState state) { return true; }
    @Override
    public boolean isFullCube(IBlockState state) { return true; }

    // ---- IBlockCosmicRenderer ----
    @Override
    @SideOnly(Side.CLIENT)
    public TextureAtlasSprite getMaskTexture(IBlockState state) {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(
                new ResourceLocation(DOTHMod.MODID, "items/blue_creeper_sword_mask").toString()
        );
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getMaskOpacity(IBlockState state) {
        return 1.0F;
    }
}
