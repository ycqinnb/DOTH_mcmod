package yc.ycqin.doth.paletree.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import yc.ycqin.doth.common.item.ItemReg;
import yc.ycqin.doth.paletree.PaleTreeRegistry;

/**
 * 苍白树叶：淡蓝白色树冠，微微发光；永不枯萎（关了树叶衰变）
 */
public class BlockPaleLeaves extends BlockLeaves {

    public BlockPaleLeaves() {
        setRegistryName("pale_leaves");
        setUnlocalizedName("doth.pale_leaves");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(0.2F);
        // 发光仅渲染特效，不做真光源
        setDefaultState(this.blockState.getBaseState()
                .withProperty(CHECK_DECAY, false)
                .withProperty(DECAYABLE, false));
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState();
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return 0;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, CHECK_DECAY, DECAYABLE);
    }

    @Override
    public BlockPlanks.EnumType getWoodType(int meta) {
        return BlockPlanks.EnumType.OAK;
    }

    @Override
    protected ItemStack getSilkTouchDrop(IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
        return NonNullList.withSize(1, new ItemStack(this));
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return Items.AIR;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : RANDOM;
        int chance = 20 - fortune * 2;
        if (chance < 2) {
            chance = 2;
        }
        if (rand.nextInt(chance) == 0) {
            drops.add(new ItemStack(PaleTreeRegistry.PALE_SAPLING));
        }
    }

    @Override
    public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public BlockRenderLayer getBlockLayer() {
        // 用 CUTOUT（无 mip），避免带 alpha 的树叶贴图在 mip 下产生马赛克/闪烁
        return BlockRenderLayer.CUTOUT;
    }
}
