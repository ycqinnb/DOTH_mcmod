package yc.ycqin.doth.common.item;

import com.hbm.items.ModItems; // 导入 HBM 模组的物品类
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.util.ColorfulTextHelper;

import javax.annotation.Nullable;
import java.util.List;

import static com.dhanantry.scapeandrunparasites.init.SRPPotions.COTH_E;


public class ItemACOH extends Item {

    public ItemACOH() {
        this.setRegistryName("acoh");
        this.setUnlocalizedName("doth" + "." + "acoh");
        this.setCreativeTab(ItemReg.DOTH_TABLE);
        this.setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (!world.isRemote) {
            // 检查玩家是否拥有「寄巢之患」效果
            if (player.isPotionActive(COTH_E)) {
                // 移除效果
                player.removePotionEffect(COTH_E);

                // 播放音效（使用 HBM 注射器音效，或保留原版）
                world.playSound(null, player.posX, player.posY, player.posZ,
                        SoundEvents.ENTITY_PLAYER_BURP, // 可替换为 HBMSoundHandler.syringeUse
                        SoundCategory.PLAYERS, 1.0F, 1.0F);

                // 消耗当前物品（因为最大堆叠为1，执行后 stack 为空）
                stack.shrink(1);

                // 直接返回 HBM 的空针筒，替换手持物品
                // 注意：这里 new ItemStack(ModItems.syringe_empty) 创建一个新的空针筒
                return ActionResult.newResult(EnumActionResult.SUCCESS, new ItemStack(ModItems.syringe_metal_empty));
            } else {
                // 没有效果，不消耗，不做任何事
                return ActionResult.newResult(EnumActionResult.PASS, stack);
            }
        }

        // 客户端直接返回 PASS
        return ActionResult.newResult(EnumActionResult.PASS, stack);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.GREEN + "清除「寄巢之患」效果");
        tooltip.add(TextFormatting.GRAY + "右键使用，消耗后返还空针筒");
    }
}