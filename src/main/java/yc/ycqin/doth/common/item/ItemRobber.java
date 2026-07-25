package yc.ycqin.doth.common.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class ItemRobber extends Item {

    public ItemRobber() {
        this.setRegistryName("robber");
        this.setUnlocalizedName("doth.robber");
        this.setCreativeTab(ItemReg.DOTH_TABLE);
        this.setMaxStackSize(1);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        // 仅在服务端执行逻辑（客户端直接返回 false，避免误操作）
        if (player.world.isRemote) {
            return false;
        }

        // 检查目标主手是否有物品
        ItemStack targetStack = target.getHeldItemMainhand();
        if (targetStack.isEmpty()) {
            return false; // 无可抢物品，不消耗
        }

        // 复制目标物品（深拷贝）
        ItemStack stolen = targetStack.copy();

        // 清空目标主手
        target.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);

        // 消耗玩家手中的抢夺物品（最大堆叠为1，shrink后为空）
        stack.shrink(1);
        // 将抢来的物品放入玩家正在使用的那只手（主手或副手）
        player.setHeldItem(hand, stolen);

        // 播放挥手动效（服务端调用会自动广播给所有客户端）
        player.swingArm(hand);

        return true; // 成功，消耗物品并触发后续事件
    }
}
