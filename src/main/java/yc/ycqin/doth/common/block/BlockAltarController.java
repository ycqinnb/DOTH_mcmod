package yc.ycqin.doth.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import yc.ycqin.doth.common.entity.tileEntity.TileEntityAltarController;
import yc.ycqin.doth.common.item.ItemReg;

import javax.annotation.Nullable;

public class BlockAltarController extends Block implements ITileEntityProvider {
    public BlockAltarController() {
        super(Material.IRON);
        setRegistryName("altar_controller");
        setUnlocalizedName("doth.altar_controller");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(5.0F);
        setResistance(2000.0F);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override
    public boolean isFullCube(IBlockState state) { return false; }
    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.INVISIBLE; } // 方块自身不渲染，全靠TESR

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int i) {
        return new TileEntityAltarController();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityAltarController) {
            IFluidHandler handler = ((TileEntityAltarController) te).getTank();
            if (FluidUtil.interactWithFluidHandler(player, hand, handler)) {
                return true;
            }
            ItemStack held = player.getHeldItem(hand);
            IItemHandler itemhandler = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (itemhandler != null) {
                if (held.isEmpty()) {
                    // 空手右键：取出物品
                    ItemStack extracted = itemhandler.extractItem(0, 1, false);
                    if (!extracted.isEmpty()) {
                        if (!player.inventory.addItemStackToInventory(extracted)) {
                            player.dropItem(extracted, false);
                        }
                        return true;
                    }
                } else {
                    // 手持物品：放入物品，前提是槽位为空
                    if (itemhandler.getStackInSlot(0).isEmpty()) {
                        ItemStack remaining = itemhandler.insertItem(0, held.copy(), false);
                        if (remaining.getCount() < held.getCount()) {
                            held.shrink(held.getCount() - remaining.getCount());
                            return true;
                        }
                    } else {
                        player.sendMessage(new TextComponentString("祭坛已有物品，请先取出"));
                        return true;
                    }
                }
            }
        }
        return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
    }
}
