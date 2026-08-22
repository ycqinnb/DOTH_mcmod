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
            ItemStack held = player.getHeldItem(hand);

            // 手持「寄群日记」物品右键祭坛 → 打开配方编辑器（原版容器 GUI）
            if (held.getItem() == ItemReg.ITEM_DOTH) {
                player.openGui(yc.ycqin.doth.DOTHMod.MODID,
                        yc.ycqin.doth.proxy.CommonProxy.GUI_ALTAR_EDITOR,
                        world, pos.getX(), pos.getY(), pos.getZ());
                return true;
            }

            IFluidHandler handler = ((TileEntityAltarController) te).getTank();
            if (FluidUtil.interactWithFluidHandler(player, hand, handler)) {
                return true;
            }
            IItemHandler itemhandler = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (itemhandler != null) {
                if (held.isEmpty()) {
                    // 潜行 + 空手右键：从最后一个非空槽位整组取出
                    if (player.isSneaking()) {
                        int slot = lastNonEmptySlot(itemhandler);
                        if (slot >= 0) {
                            ItemStack extracted = itemhandler.extractItem(slot, itemhandler.getSlotLimit(slot), false);
                            if (!extracted.isEmpty()) {
                                if (!player.inventory.addItemStackToInventory(extracted)) {
                                    player.dropItem(extracted, false);
                                }
                                return true;
                            }
                        }
                        return true;
                    }
                    // 空手右键：检测材料能否合成，能则开始转换（服务端执行）
                    if (!world.isRemote) {
                        ((TileEntityAltarController) te).tryStartTransform(player);
                    }
                    return true;
                } else {
                    // 手持物品：放入（同类型槽优先，其次第一个空格，最多 6 种物品）
                    int slot = findInsertSlot(itemhandler, held);
                    if (slot < 0) {
                        player.sendMessage(new TextComponentString("祭坛已满（最多 6 种物品），请先取出"));
                        return true;
                    }
                    ItemStack remaining = itemhandler.insertItem(slot, held.copy(), false);
                    if (remaining.getCount() < held.getCount()) {
                        held.shrink(held.getCount() - remaining.getCount());
                        return true;
                    }
                    player.sendMessage(new TextComponentString("无法放入"));
                }
            }
        }
        return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
    }

    /** 找到可放入的槽位：同类型且未满的槽优先，其次第一个空格 */
    private static int findInsertSlot(IItemHandler handler, ItemStack stack) {
        int empty = -1;
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack in = handler.getStackInSlot(i);
            if (in.isEmpty()) {
                if (empty < 0) empty = i;
                continue;
            }
            if (in.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(in, stack) && in.getCount() < handler.getSlotLimit(i)) {
                return i; // 同类型且有空间
            }
        }
        return empty;
    }

    /** 最后一个非空槽位（从后往前找，模拟“后放先取”） */
    private static int lastNonEmptySlot(IItemHandler handler) {
        for (int i = handler.getSlots() - 1; i >= 0; i--) {
            if (!handler.getStackInSlot(i).isEmpty()) return i;
        }
        return -1;
    }
}
