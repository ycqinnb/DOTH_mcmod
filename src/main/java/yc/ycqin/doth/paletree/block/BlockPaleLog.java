package yc.ycqin.doth.paletree.block;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import yc.ycqin.doth.common.item.ItemReg;

/**
 * 苍白原木：贴合雪国环境的淡蓝白色树皮，树体自发光（亮度15）
 */
public class BlockPaleLog extends BlockRotatedPillar {

    public BlockPaleLog() {
        super(Material.WOOD);
        setRegistryName("pale_log");
        setUnlocalizedName("doth.pale_log");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(2.0F);
        setResistance(10.0F);
        // 发光不做成真光源（避免光照重算卡顿），视觉由光柱/光晕/粒子渲染特效承担
        setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.Y));
        setHarvestLevel("axe", 0);
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess world, BlockPos pos) {
        return MapColor.SNOW;
    }

    @Override
    public boolean canSustainLeaves(IBlockState state, IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isWood(IBlockAccess world, BlockPos pos) {
        return true;
    }
}
