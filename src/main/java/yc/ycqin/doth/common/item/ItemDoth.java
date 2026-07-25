package yc.ycqin.doth.common.item;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.awt.*;
import java.net.URI;
import java.util.List;

public class ItemDoth extends Item {

    public ItemDoth() {
        this.setRegistryName("doth");
        this.setUnlocalizedName("doth"+"."+"doth");
        this.setCreativeTab(ItemReg.DOTH_TABLE);
        this.setMaxStackSize(1);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
            NBTTagCompound tag = entity.getEntityData();
            if (tag.hasKey("alter_void")){
                tag.removeTag("alter_void");
                if (!player.world.isRemote) player.sendMessage(new TextComponentString(TextFormatting.YELLOW+"该生物将"+TextFormatting.RED+"会"+TextFormatting.YELLOW+"受祭坛影响"));
            } else {
                tag.setBoolean("alter_void", true);
                if (!player.world.isRemote) player.sendMessage(new TextComponentString(TextFormatting.YELLOW+"该生物将"+TextFormatting.RED+"不会"+TextFormatting.YELLOW+"受祭坛影响"));
            }
        return true;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (world.isRemote){
            new Thread(() -> {
                try {
                    String url = "https://www.bilibili.com/video/BV1eXEC6hE7a/?share_source=copy_web&vd_source=add91e457982dcd9947c532155d3c343"; // 替换成你要打开的网址
                    // 1. 检查当前平台是否支持 Desktop API
                    if (Desktop.isDesktopSupported()) {
                        Desktop desktop = Desktop.getDesktop();
                        // 2. 检查是否支持“浏览”这个动作
                        if (desktop.isSupported(Desktop.Action.BROWSE)) {
                            try {
                                // 3. 执行打开操作
                                desktop.browse(new URI(url));
                                System.out.println("成功在默认浏览器中打开网页！");
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            System.err.println("当前系统不支持 BROWSE 操作。");
                        }
                    } else {
                        System.err.println("当前平台不支持 Desktop 功能。");
                    }
                } catch (Exception e) {
                    // 记录日志
                }
            }).start();
        }
        return super.onItemRightClick(world, player, hand);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(I18n.format("item.doth.doth.tooltip"));
    }

}
