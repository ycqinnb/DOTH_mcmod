package yc.ycqin.doth.paletree.block;

import net.minecraft.block.BlockBush;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import yc.ycqin.doth.common.item.ItemReg;
import yc.ycqin.doth.paletree.world.TreeGrowthHandler;

/**
 * 苍白树苗：可种在雪块/雪层/冰/泥土上，用【雪球】右键催熟成巨树
 */
public class BlockPaleSapling extends BlockBush {

    protected static final AxisAlignedBB SAPLING_AABB = new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.8D, 0.9D);

    public BlockPaleSapling() {
        super(Material.PLANTS, MapColor.SNOW);
        setRegistryName("pale_sapling");
        setUnlocalizedName("doth.pale_sapling");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(0.0F);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SAPLING_AABB;
    }

    @Override
    public boolean canSustainBush(IBlockState state) {
        net.minecraft.block.Block b = state.getBlock();
        return b == Blocks.SNOW || b == Blocks.SNOW_LAYER || b == Blocks.ICE || b == Blocks.PACKED_ICE
                || b == Blocks.GRASS || b == Blocks.DIRT || b == Blocks.MYCELIUM || b == Blocks.GRASS_PATH
                || super.canSustainBush(state);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                    EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty() && hand == EnumHand.MAIN_HAND) {
            held = player.getHeldItem(EnumHand.OFF_HAND); // 副手雪球也能催熟
        }
        if (!held.isEmpty() && held.getItem() == Items.SNOWBALL) {
            if (!world.isRemote) {
                if (TreeGrowthHandler.tryGrow(world, pos) && !player.isCreative()) {
                    held.shrink(1);
                }
            }
            return true;
        }
        return false;
    }
}
