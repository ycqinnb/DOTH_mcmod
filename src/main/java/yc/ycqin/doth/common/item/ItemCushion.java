package yc.ycqin.doth.common.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yc.ycqin.doth.common.entity.EntityCushion;

import java.util.List;

/**
 * 坐垫物品 —— 右键方块顶面放置坐垫实体
 */
public class ItemCushion extends Item {

    private final EnumDyeColor color;

    public ItemCushion(EnumDyeColor color) {
        this.color = color;
        setRegistryName("cushion_" + color.getUnlocalizedName());
        setUnlocalizedName("doth.cushion_" + color.getUnlocalizedName());
        setCreativeTab(ItemReg.DOTH_TABLE);
    }

    public EnumDyeColor getColor() {
        return color;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos,
                                       EnumHand hand, EnumFacing facing,
                                       float hitX, float hitY, float hitZ) {
        // 只能放在方块顶面
        if (facing != EnumFacing.UP) {
            return EnumActionResult.FAIL;
        }

        // 放置位置：X/Z居中，Y按精确点击位置（支持半砖等非整数高度）
        double px = pos.getX() + 0.5D;
        double pz = pos.getZ() + 0.5D;
        double py = pos.getY() + hitY;

        if (world.isRemote) {
            return EnumActionResult.SUCCESS;
        }

        // 检查是否已存在坐垫
        AxisAlignedBB checkBox = new AxisAlignedBB(
                px - 0.5D, py, pz - 0.5D,
                px + 0.5D, py + 0.25D, pz + 0.5D
        );
        List<EntityCushion> existing = world.getEntitiesWithinAABB(EntityCushion.class, checkBox);
        if (!existing.isEmpty()) {
            return EnumActionResult.FAIL;
        }

        // 检查支撑
        AxisAlignedBB anchorBox = new AxisAlignedBB(
                px - 0.5D, py - 0.015625D, pz - 0.5D,
                px + 0.5D, py, pz + 0.5D
        );
        if (!EntityCushion.hasSupportAt(world, anchorBox)) {
            return EnumActionResult.FAIL;
        }

        // 生成坐垫实体
        EntityCushion cushion = new EntityCushion(world);
        cushion.setPosition(px, py, pz);
        cushion.setColor(color);
        world.spawnEntity(cushion);

        // 消耗物品
        ItemStack stack = player.getHeldItem(hand);
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }

        return EnumActionResult.SUCCESS;
    }


}
