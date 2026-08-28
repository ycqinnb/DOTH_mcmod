package yc.ycqin.doth.paletree.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import yc.ycqin.doth.common.item.ItemReg;
import yc.ycqin.doth.paletree.tile.TilePaleCore;

/**
 * 苍白树心：生长时自动放在树冠正顶，承载冲天光柱渲染与光点粒子特效
 */
public class BlockPaleCore extends Block {

    public BlockPaleCore() {
        super(Material.ROCK, MapColor.SNOW);
        setRegistryName("pale_core");
        setUnlocalizedName("doth.pale_core");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(3.0F);
        setResistance(2000.0F);
        // 发光仅渲染特效，不做真光源
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TilePaleCore();
    }
}
